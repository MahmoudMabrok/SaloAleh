/**
 * Deno Deploy cron — triggers the SaloAleh "Populate Round Leaderboard"
 * GitHub Actions workflow every 30 minutes, plus the Cairo-time jobs below.
 *
 * Why this exists:
 *   scripts/populate-leaderboard.js relies on the firebase-admin SDK, which
 *   does not run reliably on Deno Deploy (its RTDB client breaks in the
 *   isolate runtime). So the heavy work stays in GitHub Actions on Node, and
 *   this Deno Cron job acts purely as a scheduler: it fires one HTTP request
 *   to the GitHub REST API to dispatch the workflow. GitHub's own `schedule:`
 *   cron is best-effort and frequently delayed; Deno Cron fires on time.
 *
 * Cairo time / DST:
 *   Deno.cron is UTC-only and Egypt switches between UTC+2 and UTC+3. Each
 *   Cairo-time job (see the schedule section below) is registered at both candidate UTC hours
 *   and only dispatches when the real Africa/Cairo clock matches, so the jobs
 *   keep their Cairo times across DST changes with no manual edit.
 *
 * Deploy:
 *   Automatic via CI: .github/workflows/deno-scheduler-deploy.yml runs
 *   deno check + deno test, then `deno deploy --prod` (the new-platform CLI
 *   built into the Deno runtime) on every push to main that changes
 *   deno-scheduler/main.ts, with manual dispatch. Target comes from repo settings:
 *   secret DENO_DEPLOY_TOKEN (access token from console.deno.com) and
 *   variable DENO_DEPLOY_PROJECT (app name or *.deno.net URL), currently the
 *   app ready-clownfish-28 in org mahmoudmabrok. The app needs env var
 *   GITHUB_TOKEN — a fine-grained PAT with the repository's "Actions"
 *   permission set to Read and write (or a classic PAT with the `workflow`
 *   scope); env vars persist across deploys.
 *   COMMUNITY_API_ORIGIN — production community-api base URL (e.g. saloaleh.deno.net).
 *   COMMUNITY_CRON_SECRET — same bearer as community-api uses for cron POSTs.
 *   Note: the repo's other Deno Deploy app "saloaleh" serves the community
 *   API (community-api/main.ts, deployed by community-api-deploy.yml) — it
 *   never deploys the scheduler, so the app above is the scheduler's only
 *   production home.
 *   Deno Deploy auto-detects the Deno.cron job and lists it under the
 *   project's "Cron" tab after the first production deploy.
 *
 * Single file:
 *   Everything lives in this one file so it can be pasted into Deno Deploy as-is
 *   (no local imports). The schedule helpers are exported for schedule_test.ts.
 *   Deno.cron must stay at module top level, unconditionally: Deno Deploy
 *   discovers crons by evaluating top-level code and ignores ones registered
 *   inside conditionals (docs.deno.com/deploy/reference/cron). The test file
 *   stubs Deno.cron/Deno.serve before importing this module instead.
 *
 * Local test:
 *   GITHUB_TOKEN=... deno task dev   (then GET http://localhost:8000/health)
 *   deno test deno-scheduler/        (schedule unit tests)
 */

// ---------------------------------------------------------------------------
// Cairo-local schedule
//
// Deno.cron only speaks UTC, but Egypt observes DST (UTC+3 in summer, UTC+2 in
// winter). So every Cairo-time job is registered at BOTH candidate UTC hours
// (cairoHour-3 and cairoHour-2) and the handler only dispatches when the actual
// Africa/Cairo wall clock matches. Exactly one of the two firings passes, all
// year round, with no manual edit at the DST switch.
// ---------------------------------------------------------------------------

export const CAIRO_TZ = "Africa/Cairo";

/** Friday round close, Cairo local time. Keep in sync with ROUND_BOUNDARY_HOUR (app) and scripts. */
export const ROUND_CLOSE_HOUR_CAIRO = 17;

const WEEKDAYS: Record<string, number> = { Sun: 0, Mon: 1, Tue: 2, Wed: 3, Thu: 4, Fri: 5, Sat: 6 };
export const FRIDAY = 5;

export interface CairoClock {
  weekday: number; // 0 = Sunday … 5 = Friday … 6 = Saturday
  hour: number; // 0–23
  minute: number;
}

export function cairoClock(date: Date = new Date()): CairoClock {
  const parts: Record<string, string> = {};
  for (
    const p of new Intl.DateTimeFormat("en-US", {
      timeZone: CAIRO_TZ,
      weekday: "short",
      hour: "2-digit",
      minute: "2-digit",
      hourCycle: "h23",
    }).formatToParts(date)
  ) {
    parts[p.type] = p.value;
  }
  return {
    weekday: WEEKDAYS[parts.weekday],
    hour: Number(parts.hour) % 24,
    minute: Number(parts.minute),
  };
}

export interface CairoSlot {
  /** Deno.cron expression in UTC, covering both possible UTC offsets. */
  cron: string;
  /** Cairo local hours at which the job should really run. */
  cairoHours: number[];
  /** Cairo weekdays (0 = Sunday); omit for every day. */
  weekdays?: number[];
  /** Human-readable description for /health. */
  description: string;
}

/** True when `date` (Cairo wall clock) is inside one of the slot's intended hours/days. */
export function isDueInCairo(slot: CairoSlot, date: Date = new Date()): boolean {
  const c = cairoClock(date);
  if (slot.weekdays && !slot.weekdays.includes(c.weekday)) return false;
  return slot.cairoHours.includes(c.hour);
}

/** UTC hours that can map to the given Cairo hours (UTC+2 or UTC+3). */
export function utcCandidateHours(cairoHours: number[]): number[] {
  const set = new Set<number>();
  for (const h of cairoHours) {
    set.add((h - 2 + 24) % 24);
    set.add((h - 3 + 24) % 24);
  }
  return [...set].sort((a, b) => a - b);
}

function slot(
  minute: number,
  cairoHours: number[],
  description: string,
  weekdays?: number[],
): CairoSlot {
  // Do not put the weekday in the cron expression. Deno.cron uses Quartz
  // numbering (Sunday = 1 … Saturday = 7), so JS/POSIX Friday (5) is Thursday
  // and the job never runs on Friday (denoland/deno#21555). Day names are not
  // used either: the daily jobs that actually fire on Deno Deploy are the ones
  // registered with `*`. isDueInCairo is the weekday gate, and it reads the
  // Africa/Cairo clock (Intl, Sunday = 0).
  return {
    cron: `${minute} ${utcCandidateHours(cairoHours).join(",")} * * *`,
    cairoHours,
    weekdays,
    description,
  };
}

export const SLOTS = {
  // Friday 17:00 Cairo — as soon as the round closes, seed the new round via
  // populate-leaderboard (empty board + metadata) instead of waiting for aggregate.
  "seed-round": slot(
    0,
    [ROUND_CLOSE_HOUR_CAIRO],
    "Friday 17:00 Cairo (round close — seed new-round leaderboard scaffolding)",
    [FRIDAY],
  ),
  // Friday 17:10 Cairo — 10 min after the 17:00 Cairo round close.
  aggregate: slot(10, [ROUND_CLOSE_HOUR_CAIRO], "Friday 17:10 Cairo (10 min after the 17:00 round close)", [FRIDAY]),
  // Daily close 23:45 Cairo — dispatches update-stats.yml, whose first step now
  // also generates the أهل الذكر snapshot (before generate-stats deletes the
  // per-challenge day nodes).
  "update-stats": slot(45, [23], "daily 23:45 Cairo"),
  // Retention notifications.
  "notify-morning": slot(0, [9], "daily 09:00 Cairo"),
  "notify-evening": slot(0, [19], "daily 19:00 Cairo"),
  // Friday every 2h until the round close; the 17:00 run sends the round-end recap.
  "notify-friday": slot(
    0,
    [9, 11, 13, 15, ROUND_CLOSE_HOUR_CAIRO],
    "Friday 09,11,13,15,17 Cairo (every 2h until the 17:00 round close)",
    [FRIDAY],
  ),
  // Daily 20:00 Cairo — batched FCM for Rajab khatma completions (community-api).
  "rajab-khatma-announce": slot(0, [20], "daily 20:00 Cairo (Rajab khatma celebration broadcast)"),
} satisfies Record<string, CairoSlot>;

// ---------------------------------------------------------------------------
// Dispatcher, crons and /health
// ---------------------------------------------------------------------------

const OWNER = "MahmoudMabrok";
const REPO = "SaloAleh";
const REF = "main";

const cronStatus: Record<string, { lastRunAt: string | null; lastResult: string | null }> = {
  leaderboard: { lastRunAt: null, lastResult: null },
  "seed-round": { lastRunAt: null, lastResult: null },
  aggregate: { lastRunAt: null, lastResult: null },
  "update-stats": { lastRunAt: null, lastResult: null },
  "notify-morning": { lastRunAt: null, lastResult: null },
  "notify-evening": { lastRunAt: null, lastResult: null },
  "notify-friday": { lastRunAt: null, lastResult: null },
  "rajab-khatma-announce": { lastRunAt: null, lastResult: null },
};

async function dispatchWorkflow(workflowFile: string, key: string): Promise<void> {
  const token = Deno.env.get("GITHUB_TOKEN");
  if (!token) throw new Error("GITHUB_TOKEN env var is not set");

  const url =
    `https://api.github.com/repos/${OWNER}/${REPO}/actions/workflows/${workflowFile}/dispatches`;

  const res = await fetch(url, {
    method: "POST",
    headers: {
      Accept: "application/vnd.github+json",
      Authorization: `Bearer ${token}`,
      "X-GitHub-Api-Version": "2022-11-28",
      "User-Agent": `${OWNER}-${REPO}-deno-cron`,
    },
    body: JSON.stringify({ ref: REF }),
  });

  cronStatus[key].lastRunAt = new Date().toISOString();

  if (res.status !== 204) {
    cronStatus[key].lastResult = `FAILED ${res.status} ${res.statusText}: ${await res.text()}`;
    throw new Error(cronStatus[key].lastResult!);
  }

  cronStatus[key].lastResult = "OK";
  console.log(`[${cronStatus[key].lastRunAt}] Dispatched ${workflowFile} on ${REF}`);
}

async function postRajabKhatmaAnnounce(key: string): Promise<void> {
  const origin = Deno.env.get("COMMUNITY_API_ORIGIN")?.replace(/\/$/, "");
  const secret = Deno.env.get("COMMUNITY_CRON_SECRET");
  if (!origin) throw new Error("COMMUNITY_API_ORIGIN env var is not set");
  if (!secret) throw new Error("COMMUNITY_CRON_SECRET env var is not set");

  const res = await fetch(`${origin}/rajab/khatma/announce`, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${secret}`,
      "Content-Type": "application/json",
    },
    body: "{}",
  });

  cronStatus[key].lastRunAt = new Date().toISOString();
  const text = await res.text();
  if (!res.ok) {
    cronStatus[key].lastResult = `FAILED ${res.status} ${res.statusText}: ${text}`;
    throw new Error(cronStatus[key].lastResult!);
  }
  cronStatus[key].lastResult = `OK ${text}`;
  console.log(`[${cronStatus[key].lastRunAt}] POST /rajab/khatma/announce → ${res.status}`);
}

// Dispatches only on the firing whose Africa/Cairo wall clock matches the slot.
async function dispatchIfDueInCairo(slot: CairoSlot, workflowFile: string, key: string): Promise<void> {
  const now = new Date();
  if (!isDueInCairo(slot, now)) {
    const c = cairoClock(now);
    console.log(`[${now.toISOString()}] ${key}: Cairo ${c.hour}:${String(c.minute).padStart(2, "0")} not in ${slot.cairoHours} — skip`);
    return;
  }
  await dispatchWorkflow(workflowFile, key);
}

const BACKOFF = { backoffSchedule: [1_000, 5_000, 30_000] };

Deno.cron(
  "trigger-leaderboard-populate",
  "*/30 * * * *",
  BACKOFF,
  () => dispatchWorkflow("leaderboard-populate.yml", "leaderboard"),
);

// Friday 17:00 Cairo — seed the new round's leaderboard scaffolding immediately.
Deno.cron(
  "seed-round-close",
  SLOTS["seed-round"].cron,
  BACKOFF,
  () => dispatchIfDueInCairo(SLOTS["seed-round"], "leaderboard-populate.yml", "seed-round"),
);

// Friday 17:10 Cairo — close the round (17:00 Cairo) and aggregate totals.
Deno.cron(
  "trigger-aggregate-all-time",
  SLOTS.aggregate.cron,
  BACKOFF,
  () => dispatchIfDueInCairo(SLOTS.aggregate, "aggregate-all-time.yml", "aggregate"),
);

// Daily close 23:45 Cairo.
Deno.cron(
  "update-stats",
  SLOTS["update-stats"].cron,
  BACKOFF,
  () => dispatchIfDueInCairo(SLOTS["update-stats"], "update-stats.yml", "update-stats"),
);

// Retention notifications — 09:00 and 19:00 Cairo daily.
Deno.cron(
  "notify-morning",
  SLOTS["notify-morning"].cron,
  BACKOFF,
  () => dispatchIfDueInCairo(SLOTS["notify-morning"], "notify-users.yml", "notify-morning"),
);
Deno.cron(
  "notify-evening",
  SLOTS["notify-evening"].cron,
  BACKOFF,
  () => dispatchIfDueInCairo(SLOTS["notify-evening"], "notify-users.yml", "notify-evening"),
);

// Retention notifications — Friday every 2h until the 17:00 Cairo round close.
// One cron instead of the previous five (Deno Deploy cron quota).
Deno.cron(
  "notify-friday",
  SLOTS["notify-friday"].cron,
  BACKOFF,
  () => dispatchIfDueInCairo(SLOTS["notify-friday"], "notify-users.yml", "notify-friday"),
);

Deno.cron(
  "rajab-khatma-announce",
  SLOTS["rajab-khatma-announce"].cron,
  BACKOFF,
  async () => {
    const slot = SLOTS["rajab-khatma-announce"];
    const now = new Date();
    if (!isDueInCairo(slot, now)) {
      const c = cairoClock(now);
      console.log(`[${now.toISOString()}] rajab-khatma-announce: Cairo ${c.hour}:${String(c.minute).padStart(2, "0")} not in ${slot.cairoHours} — skip`);
      return;
    }
    await postRajabKhatmaAnnounce("rajab-khatma-announce");
  },
);

Deno.serve(async (req) => {
  const { pathname } = new URL(req.url);

  if (pathname === "/" || pathname === "/health") {
    const entry = (key: keyof typeof SLOTS, workflow: string) => ({
      schedule: `${SLOTS[key].cron} (UTC, both DST offsets) — ${SLOTS[key].description}`,
      workflow,
      ...cronStatus[key],
    });
    return Response.json({
      service: "saloaleh-scheduler",
      timezone: "Africa/Cairo (DST-aware)",
      cairoNow: cairoClock(),
      crons: {
        leaderboard: {
          schedule: "*/30 * * * * (UTC)",
          workflow: "leaderboard-populate.yml",
          ...cronStatus.leaderboard,
        },
        "seed-round": entry("seed-round", "leaderboard-populate.yml"),
        aggregate: entry("aggregate", "aggregate-all-time.yml"),
        "update-stats": entry("update-stats", "update-stats.yml"),
        "notify-morning": entry("notify-morning", "notify-users.yml"),
        "notify-evening": entry("notify-evening", "notify-users.yml"),
        "notify-friday": entry("notify-friday", "notify-users.yml"),
        "rajab-khatma-announce": {
          schedule: `${SLOTS["rajab-khatma-announce"].cron} (UTC, both DST offsets) — ${SLOTS["rajab-khatma-announce"].description}`,
          endpoint: "POST {COMMUNITY_API_ORIGIN}/rajab/khatma/announce",
          ...cronStatus["rajab-khatma-announce"],
        },
      },
    });
  }

  return new Response("Not found", { status: 404 });
});

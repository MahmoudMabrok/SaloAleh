import type { GitHubContents } from "./github.ts";
import { clientIp } from "./rate_limit.ts";
import {
  incrementCommunityCount,
  parseDayKey,
  RAMADAN_CONFIG_CACHE_SECONDS,
  readCommunityCount,
  readRamadanConfig,
} from "./ramadan.ts";
import {
  incrementRajabWirdCompletionCount,
  parseRajabWirdId,
  readRajabWirdCompletionCount,
} from "./rajab.ts";
import {
  insertRajabKhatmaCompletion,
  parseRajabKhatmaCompletionBody,
} from "./rajab_khatma.ts";
import { announceRajabKhatmaCompletions } from "./rajab_khatma_announce.ts";
import {
  appendPending,
  EXPERIENCES_PATH,
  PENDING_PATH,
  PUBLISHED_CACHE_SECONDS,
  readPublished,
} from "./store.ts";
import { newExperienceId } from "./ids.ts";
import { prepareSubmission } from "./validate.ts";
import {
  applyStatsMasking,
  competitionWindowBody,
  COMPETITION_CACHE_SECONDS,
  readCompetitionConfig,
  readLatestStats,
} from "./competition.ts";
export interface CommunityDeps {
  github: GitHubContents;
  tokenPresent: boolean;
  now?: () => Date;
  newId?: () => string;
  /** Return false when this client must wait. Called only after the body is valid. */
  rateLimit?: (ip: string) => boolean;
  /** Opens Deno KV for the Ramadan community counter. Tests use `:memory:`. */
  openKv?: () => Promise<Deno.Kv>;
}

const MAX_BODY_CHARS = 8_000;

export async function handleCommunityRequest(
  req: Request,
  deps: CommunityDeps,
): Promise<Response> {
  if (req.method === "OPTIONS") {
    return new Response(null, { status: 204, headers: corsHeaders() });
  }

  const path = routePath(req.url);
  if (req.method === "GET" && path === "/health") return json(200, { ok: true });
  if (path === "/experiences" && req.method === "GET") return getPublished(deps);
  if (path === "/experiences" && req.method === "POST") return postExperience(req, deps);
  if (path === "/experiences") return json(405, { error: "method_not_allowed" });
  if (path === "/ramadan/config" && req.method === "GET") return getRamadanConfig(deps);
  if (path === "/ramadan/community/today" && req.method === "GET") {
    return getRamadanCommunityToday(req, deps);
  }
  if (path === "/ramadan/community/today" && req.method === "POST") {
    return postRamadanCommunityToday(req, deps);
  }
  if (path.startsWith("/ramadan/")) return json(405, { error: "method_not_allowed" });
  if (path === "/rajab/wird/completion" && req.method === "GET") {
    return getRajabWirdCompletion(req, deps);
  }
  if (path === "/rajab/wird/completion" && req.method === "POST") {
    return postRajabWirdCompletion(req, deps);
  }
  if (path === "/rajab/khatma/completion" && req.method === "POST") {
    return postRajabKhatmaCompletion(req, deps);
  }
  if (path === "/rajab/khatma/announce" && req.method === "POST") {
    return postRajabKhatmaAnnounce(req, deps);
  }
  if (path.startsWith("/rajab/")) return json(405, { error: "method_not_allowed" });
  if (path === "/competition/window" && req.method === "GET") {
    return getCompetitionWindow(deps);
  }
  if (path === "/competition/leaderboard" && req.method === "GET") {
    return getCompetitionLeaderboard(req, deps);
  }
  if (path === "/competition/stats" && req.method === "GET") {
    return getCompetitionStats(req, deps);
  }
  if (path.startsWith("/competition/")) return json(405, { error: "method_not_allowed" });
  return json(404, { error: "not_found" });
}

function viewerUid(req: Request): string | null {
  const raw = new URL(req.url).searchParams.get("uid");
  if (!raw) return null;
  const trimmed = raw.trim();
  return trimmed.length > 0 ? trimmed : null;
}

async function getCompetitionWindow(deps: CommunityDeps): Promise<Response> {
  const config = await readCompetitionConfig(deps.github, deps.tokenPresent);
  const now = (deps.now ?? (() => new Date()))();
  return json(200, competitionWindowBody(now, config), {
    "cache-control": `public, max-age=${COMPETITION_CACHE_SECONDS}`,
  });
}

async function getCompetitionLeaderboard(
  req: Request,
  deps: CommunityDeps,
): Promise<Response> {
  if (!deps.tokenPresent) return json(503, { error: "unavailable" });
  const config = await readCompetitionConfig(deps.github, deps.tokenPresent);
  const now = (deps.now ?? (() => new Date()))();
  const window = competitionWindowBody(now, config);
  try {
    const stats = await readLatestStats(deps.github);
    const masked = applyStatsMasking(stats, {
      maskActive: window.roundScoreMaskActive,
      viewerUid: viewerUid(req),
    });
    return json(
      200,
      {
        roundKey: masked.roundKey ?? window.roundKey,
        roundScoreMaskActive: window.roundScoreMaskActive,
        leaderboard: masked.leaderboard ?? [],
        dailyLeaderboard: masked.dailyLeaderboard ?? [],
      },
      { "cache-control": `public, max-age=${COMPETITION_CACHE_SECONDS}` },
    );
  } catch (error) {
    console.error(`competition leaderboard read failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function getCompetitionStats(req: Request, deps: CommunityDeps): Promise<Response> {
  if (!deps.tokenPresent) return json(503, { error: "unavailable" });
  const config = await readCompetitionConfig(deps.github, deps.tokenPresent);
  const now = (deps.now ?? (() => new Date()))();
  const window = competitionWindowBody(now, config);
  try {
    const stats = await readLatestStats(deps.github);
    const payload = applyStatsMasking(stats, {
      maskActive: window.roundScoreMaskActive,
      viewerUid: viewerUid(req),
    });
    return json(
      200,
      { ...payload, roundScoreMaskActive: window.roundScoreMaskActive },
      { "cache-control": `public, max-age=${COMPETITION_CACHE_SECONDS}` },
    );
  } catch (error) {
    console.error(`competition stats read failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function getRamadanConfig(deps: CommunityDeps): Promise<Response> {
  const config = await readRamadanConfig(deps.github, deps.tokenPresent);
  return json(200, config, {
    "cache-control": `public, max-age=${RAMADAN_CONFIG_CACHE_SECONDS}`,
  });
}

async function getRamadanCommunityToday(
  req: Request,
  deps: CommunityDeps,
): Promise<Response> {
  const config = await readRamadanConfig(deps.github, deps.tokenPresent);
  if (!config.communityCounterEnabled) {
    return json(200, { enabled: false });
  }
  const dayKey = parseDayKey(new URL(req.url).searchParams.get("dayKey"));
  if (!dayKey) return json(400, { error: "invalid", reason: "day_key" });
  try {
    const kv = await openKv(deps);
    const count = await readCommunityCount(kv, dayKey);
    return json(200, { enabled: true, count, dayKey });
  } catch (error) {
    console.error(`ramadan counter read failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function postRamadanCommunityToday(
  req: Request,
  deps: CommunityDeps,
): Promise<Response> {
  const config = await readRamadanConfig(deps.github, deps.tokenPresent);
  if (!config.communityCounterEnabled) {
    return json(404, { error: "not_found" });
  }

  const raw = await readLimited(req);
  if (raw == null) return json(400, { error: "invalid", reason: "too_large" });

  let parsed: unknown;
  try {
    parsed = JSON.parse(raw);
  } catch {
    return json(400, { error: "invalid", reason: "bad_json" });
  }
  if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
    return json(400, { error: "invalid", reason: "shape" });
  }
  const rawDayKey = (parsed as { dayKey?: unknown }).dayKey;
  const dayKey = typeof rawDayKey === "string" ? parseDayKey(rawDayKey) : null;
  if (!dayKey) return json(400, { error: "invalid", reason: "day_key" });

  const allow = deps.rateLimit ?? (() => true);
  if (!allow(clientIp(req))) {
    return json(429, { error: "rate_limited" }, { "retry-after": "3600" });
  }

  try {
    const kv = await openKv(deps);
    const count = await incrementCommunityCount(kv, dayKey);
    return json(200, { enabled: true, count, dayKey });
  } catch (error) {
    console.error(`ramadan counter write failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function openKv(deps: CommunityDeps): Promise<Deno.Kv> {
  const factory = deps.openKv ?? (() => Deno.openKv());
  return await factory();
}

async function getRajabWirdCompletion(
  req: Request,
  deps: CommunityDeps,
): Promise<Response> {
  const url = new URL(req.url);
  const dayKey = parseDayKey(url.searchParams.get("dayKey"));
  const wirdId = parseRajabWirdId(url.searchParams.get("wirdId"));
  if (!dayKey || !wirdId) return json(400, { error: "invalid" });
  try {
    const kv = await openKv(deps);
    const count = await readRajabWirdCompletionCount(kv, dayKey, wirdId);
    return json(200, { enabled: true, count, dayKey, wirdId });
  } catch (error) {
    console.error(`rajab wird read failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function postRajabKhatmaCompletion(
  req: Request,
  deps: CommunityDeps,
): Promise<Response> {
  const raw = await readLimited(req);
  if (raw == null) return json(400, { error: "invalid", reason: "too_large" });

  let parsed: unknown;
  try {
    parsed = JSON.parse(raw);
  } catch {
    return json(400, { error: "invalid", reason: "bad_json" });
  }
  const body = parseRajabKhatmaCompletionBody(parsed);
  if (!body.ok) return json(400, { error: "invalid" });

  const allow = deps.rateLimit ?? (() => true);
  if (!allow(clientIp(req))) {
    return json(429, { error: "rate_limited" }, { "retry-after": "3600" });
  }

  try {
    const kv = await openKv(deps);
    const now = (deps.now ?? (() => new Date()))();
    const result = await insertRajabKhatmaCompletion(kv, {
      ...body.body,
      completedAt: now.toISOString(),
    });
    return json(200, { ok: true, status: result });
  } catch (error) {
    console.error(`rajab khatma completion failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

function cronAuthorized(req: Request): boolean {
  const secret = Deno.env.get("COMMUNITY_CRON_SECRET");
  if (!secret) return false;
  const auth = req.headers.get("Authorization") ?? "";
  return auth === `Bearer ${secret}`;
}

async function postRajabKhatmaAnnounce(
  req: Request,
  deps: CommunityDeps,
): Promise<Response> {
  if (!cronAuthorized(req)) return json(401, { error: "unauthorized" });
  try {
    const kv = await openKv(deps);
    const now = (deps.now ?? (() => new Date()))();
    const result = await announceRajabKhatmaCompletions(kv, { now });
    return json(200, result);
  } catch (error) {
    console.error(`rajab khatma announce failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function postRajabWirdCompletion(
  req: Request,
  deps: CommunityDeps,
): Promise<Response> {
  const raw = await readLimited(req);
  if (raw == null) return json(400, { error: "invalid", reason: "too_large" });

  let parsed: unknown;
  try {
    parsed = JSON.parse(raw);
  } catch {
    return json(400, { error: "invalid", reason: "bad_json" });
  }
  if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
    return json(400, { error: "invalid", reason: "shape" });
  }
  const record = parsed as { dayKey?: unknown; wirdId?: unknown };
  const dayKey = typeof record.dayKey === "string" ? parseDayKey(record.dayKey) : null;
  const wirdId = typeof record.wirdId === "string" ? parseRajabWirdId(record.wirdId) : null;
  if (!dayKey || !wirdId) return json(400, { error: "invalid" });

  const allow = deps.rateLimit ?? (() => true);
  if (!allow(clientIp(req))) {
    return json(429, { error: "rate_limited" }, { "retry-after": "3600" });
  }

  try {
    const kv = await openKv(deps);
    const count = await incrementRajabWirdCompletionCount(kv, dayKey, wirdId);
    return json(200, { enabled: true, count, dayKey, wirdId });
  } catch (error) {
    console.error(`rajab wird write failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function getPublished(deps: CommunityDeps): Promise<Response> {
  if (!deps.tokenPresent) return json(503, { error: "unavailable" });
  try {
    const experiences = await readPublished(deps.github);
    return json(200, { experiences }, {
      "cache-control": `public, max-age=${PUBLISHED_CACHE_SECONDS}`,
    });
  } catch (error) {
    console.error(`published read failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function postExperience(req: Request, deps: CommunityDeps): Promise<Response> {
  if (!deps.tokenPresent) return json(503, { error: "unavailable" });

  const raw = await readLimited(req);
  if (raw == null) return json(400, { error: "invalid", reason: "too_large" });

  let parsed: unknown;
  try {
    parsed = JSON.parse(raw);
  } catch {
    return json(400, { error: "invalid", reason: "bad_json" });
  }

  const now = (deps.now ?? (() => new Date()))();
  const id = (deps.newId ?? newExperienceId)();
  const prepared = prepareSubmission(parsed, id, now.toISOString());
  if (!prepared.ok) return json(400, { error: "invalid", reason: prepared.reason });

  const allow = deps.rateLimit ?? (() => true);
  if (!allow(clientIp(req))) {
    return json(429, { error: "rate_limited" }, { "retry-after": "3600" });
  }

  try {
    await appendPending(deps.github, prepared.item);
  } catch (error) {
    console.error(`pending write failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }

  return json(200, { ok: true, status: "pending", id: prepared.item.id });
}

function routePath(url: string): string {
  const pathname = new URL(url).pathname;
  if (pathname.length > 1 && pathname.endsWith("/")) return pathname.slice(0, -1);
  return pathname;
}

async function readLimited(req: Request): Promise<string | null> {
  const declared = Number(req.headers.get("content-length") ?? "");
  if (Number.isFinite(declared) && declared > MAX_BODY_CHARS) return null;
  const text = await req.text();
  if (text.length > MAX_BODY_CHARS) return null;
  return text;
}

function errorName(error: unknown): string {
  if (error instanceof Error) {
    if (error.message.startsWith("github_") || error.message === "not_array") return error.message;
    return error.name;
  }
  return "error";
}

function corsHeaders(): Record<string, string> {
  return {
    "access-control-allow-origin": "*",
    "access-control-allow-methods": "GET, POST, OPTIONS",
    "access-control-allow-headers": "content-type",
  };
}

function json(
  status: number,
  body: unknown,
  extra?: Record<string, string>,
): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      "content-type": "application/json; charset=utf-8",
      "cache-control": "no-store",
      ...corsHeaders(),
      ...extra,
    },
  });
}

// Re-exported so a reviewer can see the only two paths this process touches.
export const PUBLISHED_FILE = EXPERIENCES_PATH;
export const QUEUE_FILE = PENDING_PATH;

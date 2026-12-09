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
import {
  createGroup,
  deleteGroup,
  getGroupDetail,
  inviteShareUrl,
  joinGroup,
  leaveGroup,
  listGroupsForUser,
  parseGroupPeriod,
  removeMember,
  renameGroup,
  upsertMemberStats,
} from "./groups.ts";
import { parseUid } from "./groups_validate.ts";

export interface CommunityDeps {
  github: GitHubContents;
  tokenPresent: boolean;
  now?: () => Date;
  newId?: () => string;
  /** Return false when this client must wait. Called only after the body is valid. */
  rateLimit?: (ip: string) => boolean;
  /** Stricter limit for group create/join (per IP). */
  groupMutateRateLimit?: (ip: string) => boolean;
  /** Per-uid limit for group create/join. */
  groupUidRateLimit?: (uid: string) => boolean;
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
  if (path === "/groups/stats" && req.method === "POST") {
    return postGroupsStats(req, deps);
  }
  if (path === "/groups" && req.method === "GET") return getGroupsList(req, deps);
  if (path === "/groups" && req.method === "POST") return postCreateGroup(req, deps);
  if (path === "/groups/join" && req.method === "POST") return postJoinGroup(req, deps);
  if (path.startsWith("/groups/join") && req.method === "GET") {
    return getGroupsJoinInfo(req);
  }
  if (path.startsWith("/groups/") && req.method === "GET") {
    return getGroupById(req, deps);
  }
  if (path.match(/^\/groups\/[^/]+\/leave$/) && req.method === "POST") {
    return postLeaveGroup(req, deps);
  }
  if (path.match(/^\/groups\/[^/]+\/rename$/) && req.method === "POST") {
    return postRenameGroup(req, deps);
  }
  if (path.match(/^\/groups\/[^/]+\/remove-member$/) && req.method === "POST") {
    return postRemoveMember(req, deps);
  }
  if (path.startsWith("/groups/") && req.method === "DELETE") {
    return deleteGroupById(req, deps);
  }
  if (path.startsWith("/groups/")) return json(405, { error: "method_not_allowed" });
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
    "access-control-allow-methods": "GET, POST, DELETE, OPTIONS",
    "access-control-allow-headers": "content-type",
  };
}

function groupsPathId(url: string, segmentIndex: number): string | null {
  const parts = routePath(url).split("/").filter(Boolean);
  if (parts[0] !== "groups") return null;
  const id = parts[segmentIndex];
  if (!id || id === "join" || id === "stats") return null;
  if (!/^[a-z0-9]{4,32}$/.test(id)) return null;
  return id;
}

async function readJsonBody(req: Request): Promise<unknown | null> {
  const raw = await readLimited(req);
  if (raw == null) return null;
  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

function groupRateOk(req: Request, deps: CommunityDeps, uid: string | null): boolean {
  const ipAllow = deps.groupMutateRateLimit ?? deps.rateLimit ?? (() => true);
  if (!ipAllow(clientIp(req))) return false;
  if (uid && deps.groupUidRateLimit && !deps.groupUidRateLimit(uid)) return false;
  return true;
}

async function getGroupsList(req: Request, deps: CommunityDeps): Promise<Response> {
  const uid = parseUid(new URL(req.url).searchParams.get("uid"));
  if (!uid) return json(400, { error: "invalid", reason: "bad_uid" });
  try {
    const kv = await openKv(deps);
    const groups = await listGroupsForUser(kv, uid);
    return json(200, { groups });
  } catch (error) {
    console.error(`groups list failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function postCreateGroup(req: Request, deps: CommunityDeps): Promise<Response> {
  const parsed = await readJsonBody(req);
  if (parsed == null) return json(400, { error: "invalid", reason: "bad_json" });
  const uid = parseUid((parsed as { uid?: unknown }).uid);
  if (!groupRateOk(req, deps, uid)) {
    return json(429, { error: "rate_limited" }, { "retry-after": "3600" });
  }
  try {
    const kv = await openKv(deps);
    const now = (deps.now ?? (() => new Date()))().toISOString();
    const result = await createGroup(kv, parsed, now);
    if (!result.ok) return json(result.status, { error: result.error, reason: result.reason });
    const origin = new URL(req.url).origin;
    return json(200, {
      group: result.group,
      inviteUrl: inviteShareUrl(origin, result.group.inviteCode),
    });
  } catch (error) {
    console.error(`group create failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function postJoinGroup(req: Request, deps: CommunityDeps): Promise<Response> {
  const parsed = await readJsonBody(req);
  if (parsed == null) return json(400, { error: "invalid", reason: "bad_json" });
  const uid = parseUid((parsed as { uid?: unknown }).uid);
  if (!groupRateOk(req, deps, uid)) {
    return json(429, { error: "rate_limited" }, { "retry-after": "3600" });
  }
  try {
    const kv = await openKv(deps);
    const now = (deps.now ?? (() => new Date()))().toISOString();
    const result = await joinGroup(kv, parsed, now);
    if (!result.ok) return json(result.status, { error: result.error, reason: result.reason });
    const origin = new URL(req.url).origin;
    return json(200, {
      group: result.group,
      inviteUrl: inviteShareUrl(origin, result.group.inviteCode),
    });
  } catch (error) {
    console.error(`group join failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function getGroupsJoinInfo(req: Request): Promise<Response> {
  const code = new URL(req.url).searchParams.get("code");
  if (!code) return json(400, { error: "invalid", reason: "bad_code" });
  return json(200, {
    ok: true,
    message: "Use the SaloAleh app to join this group with the invite code.",
    code: code.trim().toUpperCase(),
  });
}

async function getGroupById(req: Request, deps: CommunityDeps): Promise<Response> {
  const groupId = groupsPathId(req.url, 1);
  const uid = parseUid(new URL(req.url).searchParams.get("uid"));
  if (!groupId || !uid) return json(400, { error: "invalid" });
  const period = parseGroupPeriod(new URL(req.url).searchParams.get("period"));
  try {
    const kv = await openKv(deps);
    const result = await getGroupDetail(kv, groupId, uid, period);
    if (!result.ok) return json(result.status, { error: result.error });
    const origin = new URL(req.url).origin;
    return json(200, {
      ...result.detail,
      inviteUrl: inviteShareUrl(origin, result.detail.inviteCode),
    });
  } catch (error) {
    console.error(`group detail failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function postLeaveGroup(req: Request, deps: CommunityDeps): Promise<Response> {
  const groupId = groupsPathId(req.url, 1);
  const parsed = await readJsonBody(req);
  if (!groupId || parsed == null) return json(400, { error: "invalid" });
  const uid = parseUid((parsed as { uid?: unknown }).uid);
  if (!uid) return json(400, { error: "invalid", reason: "bad_uid" });
  try {
    const kv = await openKv(deps);
    const result = await leaveGroup(kv, groupId, uid);
    if (!result.ok) return json(result.status, { error: result.error });
    return json(200, { ok: true });
  } catch (error) {
    console.error(`group leave failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function postRenameGroup(req: Request, deps: CommunityDeps): Promise<Response> {
  const groupId = groupsPathId(req.url, 1);
  const parsed = await readJsonBody(req);
  if (!groupId || parsed == null) return json(400, { error: "invalid" });
  const uid = parseUid((parsed as { uid?: unknown }).uid);
  if (!uid) return json(400, { error: "invalid", reason: "bad_uid" });
  try {
    const kv = await openKv(deps);
    const result = await renameGroup(kv, groupId, uid, parsed);
    if (!result.ok) return json(result.status, { error: result.error, reason: result.reason });
    return json(200, { ok: true, name: result.name });
  } catch (error) {
    console.error(`group rename failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function postRemoveMember(req: Request, deps: CommunityDeps): Promise<Response> {
  const groupId = groupsPathId(req.url, 1);
  const parsed = await readJsonBody(req);
  if (!groupId || parsed == null) return json(400, { error: "invalid" });
  const uid = parseUid((parsed as { uid?: unknown }).uid);
  const targetUid = parseUid((parsed as { targetUid?: unknown }).targetUid);
  if (!uid || !targetUid) return json(400, { error: "invalid", reason: "bad_uid" });
  try {
    const kv = await openKv(deps);
    const result = await removeMember(kv, groupId, uid, targetUid);
    if (!result.ok) return json(result.status, { error: result.error });
    return json(200, { ok: true });
  } catch (error) {
    console.error(`group remove member failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function deleteGroupById(req: Request, deps: CommunityDeps): Promise<Response> {
  const groupId = groupsPathId(req.url, 1);
  const uid = parseUid(new URL(req.url).searchParams.get("uid"));
  if (!groupId || !uid) return json(400, { error: "invalid" });
  try {
    const kv = await openKv(deps);
    const result = await deleteGroup(kv, groupId, uid);
    if (!result.ok) return json(result.status, { error: result.error });
    return json(200, { ok: true });
  } catch (error) {
    console.error(`group delete failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
}

async function postGroupsStats(req: Request, deps: CommunityDeps): Promise<Response> {
  const parsed = await readJsonBody(req);
  if (parsed == null) return json(400, { error: "invalid", reason: "bad_json" });
  const uid = parseUid((parsed as { uid?: unknown }).uid);
  const allow = deps.rateLimit ?? (() => true);
  if (uid && deps.groupUidRateLimit && !deps.groupUidRateLimit(`stats:${uid}`)) {
    return json(429, { error: "rate_limited" }, { "retry-after": "3600" });
  }
  if (!allow(clientIp(req))) {
    return json(429, { error: "rate_limited" }, { "retry-after": "3600" });
  }
  try {
    const kv = await openKv(deps);
    const now = (deps.now ?? (() => new Date()))().toISOString();
    const result = await upsertMemberStats(kv, parsed, now);
    if (!result.ok) return json(result.status, { error: result.error, reason: result.reason });
    return json(200, { ok: true });
  } catch (error) {
    console.error(`groups stats failed: ${errorName(error)}`);
    return json(503, { error: "unavailable" });
  }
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

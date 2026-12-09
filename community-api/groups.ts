import { parseDayKey } from "./ramadan.ts";
import {
  GROUP_DISPLAY_NAME_MAX,
  MAX_GROUPS_PER_USER,
  MAX_MEMBERS_PER_GROUP,
  newGroupId,
  newInviteCode,
  parseDisplayName,
  parseGroupName,
  parseInviteCode,
  parseNonNegativeInt,
  parseRoundKey,
  parseStatsDayKey,
  parseUid,
} from "./groups_validate.ts";

const STATS_TODAY_MAX = 30_000;
const STATS_WEEK_MAX = 200_000;
const STATS_ALLTIME_MAX = 50_000_000;

export interface GroupMeta {
  id: string;
  name: string;
  ownerUid: string;
  inviteCode: string;
  createdAt: string;
}

export interface GroupMember {
  uid: string;
  displayName: string;
  joinedAt: string;
  isOwner: boolean;
}

export interface MemberStats {
  uid: string;
  displayName: string;
  todayCount: number;
  weekCount: number;
  allTimeCount: number;
  dayKey: string;
  roundKey: string;
  updatedAt: string;
}

export type GroupPeriod = "today" | "week" | "alltime";

export interface GroupSummary {
  id: string;
  name: string;
  inviteCode: string;
  memberCount: number;
  isOwner: boolean;
  totals: { today: number; week: number; allTime: number };
}

export interface GroupDetail extends GroupSummary {
  members: Array<{
    uid: string;
    displayName: string;
    isOwner: boolean;
    todayCount: number;
    weekCount: number;
    allTimeCount: number;
    rank: number;
  }>;
  viewerUid: string;
  period: GroupPeriod;
}

function metaKey(groupId: string): string[] {
  return ["groups", "meta", groupId];
}

function codeKey(code: string): string[] {
  return ["groups", "code", code];
}

function memberKey(groupId: string, uid: string): string[] {
  return ["groups", "member", groupId, uid];
}

function userGroupKey(uid: string, groupId: string): string[] {
  return ["groups", "user", uid, groupId];
}

function statsKey(uid: string): string[] {
  return ["groups", "stats", uid];
}

function memberKeysPrefix(groupId: string): Deno.KvListSelector {
  return { prefix: ["groups", "member", groupId] as const };
}

function userGroupsPrefix(uid: string): Deno.KvListSelector {
  return { prefix: ["groups", "user", uid] as const };
}

async function readMeta(kv: Deno.Kv, groupId: string): Promise<GroupMeta | null> {
  const entry = await kv.get<GroupMeta>(metaKey(groupId));
  if (!entry.value || typeof entry.value !== "object") return null;
  return entry.value;
}

async function resolveCode(kv: Deno.Kv, code: string): Promise<string | null> {
  const entry = await kv.get<string>(codeKey(code));
  if (typeof entry.value !== "string" || entry.value.length === 0) return null;
  return entry.value;
}

async function listMemberUids(kv: Deno.Kv, groupId: string): Promise<string[]> {
  const uids: string[] = [];
  const iter = kv.list<string>(memberKeysPrefix(groupId));
  for await (const entry of iter) {
    if (entry.key.length === 4 && typeof entry.key[3] === "string") {
      uids.push(entry.key[3]);
    }
  }
  return uids;
}

async function countUserGroups(kv: Deno.Kv, uid: string): Promise<number> {
  let count = 0;
  const iter = kv.list({ prefix: ["groups", "user", uid] as const });
  for await (const _ of iter) count++;
  return count;
}

async function readStats(kv: Deno.Kv, uid: string): Promise<MemberStats | null> {
  const entry = await kv.get<MemberStats>(statsKey(uid));
  if (!entry.value || typeof entry.value !== "object") return null;
  return entry.value;
}

function scoreForPeriod(stats: MemberStats | null, period: GroupPeriod): number {
  if (!stats) return 0;
  if (period === "today") return stats.todayCount;
  if (period === "week") return stats.weekCount;
  return stats.allTimeCount;
}

function mergeStats(
  existing: MemberStats | null,
  incoming: {
    uid: string;
    displayName: string;
    todayCount: number;
    weekCount: number;
    allTimeCount: number;
    dayKey: string;
    roundKey: string;
    updatedAt: string;
  },
): MemberStats {
  if (!existing) return { ...incoming };
  let today = incoming.todayCount;
  let week = incoming.weekCount;
  let allTime = incoming.allTimeCount;
  if (existing.dayKey === incoming.dayKey) {
    today = Math.max(existing.todayCount, incoming.todayCount);
  }
  if (existing.roundKey === incoming.roundKey) {
    week = Math.max(existing.weekCount, incoming.weekCount);
  }
  allTime = Math.max(existing.allTimeCount, incoming.allTimeCount);
  return {
    uid: incoming.uid,
    displayName: incoming.displayName.slice(0, GROUP_DISPLAY_NAME_MAX),
    todayCount: today,
    weekCount: week,
    allTimeCount: allTime,
    dayKey: incoming.dayKey,
    roundKey: incoming.roundKey,
    updatedAt: incoming.updatedAt,
  };
}

async function buildSummary(
  kv: Deno.Kv,
  meta: GroupMeta,
  viewerUid: string,
): Promise<GroupSummary> {
  const uids = await listMemberUids(kv, meta.id);
  let today = 0;
  let week = 0;
  let allTime = 0;
  for (const uid of uids) {
    const stats = await readStats(kv, uid);
    today += scoreForPeriod(stats, "today");
    week += scoreForPeriod(stats, "week");
    allTime += scoreForPeriod(stats, "alltime");
  }
  return {
    id: meta.id,
    name: meta.name,
    inviteCode: meta.inviteCode,
    memberCount: uids.length,
    isOwner: meta.ownerUid === viewerUid,
    totals: { today, week, allTime },
  };
}

export async function listGroupsForUser(
  kv: Deno.Kv,
  viewerUid: string,
): Promise<GroupSummary[]> {
  const summaries: GroupSummary[] = [];
  const iter = kv.list({ prefix: ["groups", "user", viewerUid] as const });
  for await (const entry of iter) {
    const groupId = entry.key[3];
    if (typeof groupId !== "string") continue;
    const meta = await readMeta(kv, groupId);
    if (!meta) continue;
    summaries.push(await buildSummary(kv, meta, viewerUid));
  }
  summaries.sort((a, b) => a.name.localeCompare(b.name, "ar") || a.id.localeCompare(b.id));
  return summaries;
}

export async function createGroup(
  kv: Deno.Kv,
  input: unknown,
  nowIso: string,
  ids?: { groupId?: () => string; inviteCode?: () => string },
): Promise<
  | { ok: true; group: GroupSummary }
  | { ok: false; status: number; error: string; reason?: string }
> {
  if (!input || typeof input !== "object" || Array.isArray(input)) {
    return { ok: false, status: 400, error: "invalid", reason: "bad_json" };
  }
  const record = input as Record<string, unknown>;
  const uid = parseUid(record.uid);
  if (!uid) return { ok: false, status: 400, error: "invalid", reason: "bad_uid" };
  const nameParsed = parseGroupName(record.name);
  if (!nameParsed.ok) {
    return { ok: false, status: 400, error: "invalid", reason: nameParsed.reason };
  }
  const displayName = parseDisplayName(record.displayName);

  if (await countUserGroups(kv, uid) >= MAX_GROUPS_PER_USER) {
    return { ok: false, status: 409, error: "group_limit" };
  }

  for (let attempt = 0; attempt < 8; attempt++) {
    const groupId = (ids?.groupId ?? newGroupId)();
    let inviteCode = (ids?.inviteCode ?? newInviteCode)();
    if (parseInviteCode(inviteCode) == null) continue;
    const existingCode = await resolveCode(kv, inviteCode);
    if (existingCode) continue;

    const meta: GroupMeta = {
      id: groupId,
      name: nameParsed.name,
      ownerUid: uid,
      inviteCode,
      createdAt: nowIso,
    };
    const member: GroupMember = {
      uid,
      displayName,
      joinedAt: nowIso,
      isOwner: true,
    };

    const atomic = kv.atomic()
      .check({ key: codeKey(inviteCode), versionstamp: null })
      .check({ key: metaKey(groupId), versionstamp: null })
      .set(codeKey(inviteCode), groupId)
      .set(metaKey(groupId), meta)
      .set(memberKey(groupId, uid), member)
      .set(userGroupKey(uid, groupId), nowIso);

    const res = await atomic.commit();
    if (!res.ok) continue;

    return { ok: true, group: await buildSummary(kv, meta, uid) };
  }
  return { ok: false, status: 503, error: "unavailable" };
}

export async function joinGroup(
  kv: Deno.Kv,
  input: unknown,
  nowIso: string,
): Promise<
  | { ok: true; group: GroupSummary }
  | { ok: false; status: number; error: string; reason?: string }
> {
  if (!input || typeof input !== "object" || Array.isArray(input)) {
    return { ok: false, status: 400, error: "invalid", reason: "bad_json" };
  }
  const record = input as Record<string, unknown>;
  const uid = parseUid(record.uid);
  if (!uid) return { ok: false, status: 400, error: "invalid", reason: "bad_uid" };
  const code = parseInviteCode(record.code);
  if (!code) return { ok: false, status: 400, error: "invalid", reason: "bad_code" };
  const displayName = parseDisplayName(record.displayName);

  const groupId = await resolveCode(kv, code);
  if (!groupId) return { ok: false, status: 404, error: "not_found" };

  const meta = await readMeta(kv, groupId);
  if (!meta) return { ok: false, status: 404, error: "not_found" };

  const existingMember = await kv.get(memberKey(groupId, uid));
  if (existingMember.value) {
    return { ok: true, group: await buildSummary(kv, meta, uid) };
  }

  if (await countUserGroups(kv, uid) >= MAX_GROUPS_PER_USER) {
    return { ok: false, status: 409, error: "group_limit" };
  }

  const memberCount = (await listMemberUids(kv, groupId)).length;
  if (memberCount >= MAX_MEMBERS_PER_GROUP) {
    return { ok: false, status: 409, error: "member_limit" };
  }

  const member: GroupMember = {
    uid,
    displayName,
    joinedAt: nowIso,
    isOwner: false,
  };

  await kv.atomic()
    .set(memberKey(groupId, uid), member)
    .set(userGroupKey(uid, groupId), nowIso)
    .commit();

  return { ok: true, group: await buildSummary(kv, meta, uid) };
}

export async function getGroupDetail(
  kv: Deno.Kv,
  groupId: string,
  viewerUid: string,
  period: GroupPeriod,
): Promise<
  | { ok: true; detail: GroupDetail }
  | { ok: false; status: number; error: string }
> {
  const meta = await readMeta(kv, groupId);
  if (!meta) return { ok: false, status: 404, error: "not_found" };

  const memberEntry = await kv.get<GroupMember>(memberKey(groupId, viewerUid));
  if (!memberEntry.value) return { ok: false, status: 403, error: "forbidden" };

  const uids = await listMemberUids(kv, groupId);
  const rows: GroupDetail["members"] = [];
  for (const uid of uids) {
    const m = await kv.get<GroupMember>(memberKey(groupId, uid));
    const stats = await readStats(kv, uid);
    const member = m.value;
    rows.push({
      uid,
      displayName: member?.displayName ?? stats?.displayName ?? uid.slice(-6),
      isOwner: meta.ownerUid === uid,
      todayCount: stats?.todayCount ?? 0,
      weekCount: stats?.weekCount ?? 0,
      allTimeCount: stats?.allTimeCount ?? 0,
      rank: 0,
    });
  }
  const scoreKey = period === "today"
    ? "todayCount"
    : period === "week"
    ? "weekCount"
    : "allTimeCount";
  rows.sort((a, b) => b[scoreKey] - a[scoreKey] || a.displayName.localeCompare(b.displayName, "ar"));
  rows.forEach((row, index) => {
    row.rank = index + 1;
  });

  const summary = await buildSummary(kv, meta, viewerUid);
  return {
    ok: true,
    detail: {
      ...summary,
      members: rows,
      viewerUid,
      period,
    },
  };
}

export async function leaveGroup(
  kv: Deno.Kv,
  groupId: string,
  uid: string,
): Promise<{ ok: true } | { ok: false; status: number; error: string }> {
  const meta = await readMeta(kv, groupId);
  if (!meta) return { ok: false, status: 404, error: "not_found" };
  if (meta.ownerUid === uid) {
    return { ok: false, status: 409, error: "owner_must_delete" };
  }
  await kv.atomic()
    .delete(memberKey(groupId, uid))
    .delete(userGroupKey(uid, groupId))
    .commit();
  return { ok: true };
}

export async function renameGroup(
  kv: Deno.Kv,
  groupId: string,
  ownerUid: string,
  input: unknown,
): Promise<
  | { ok: true; name: string }
  | { ok: false; status: number; error: string; reason?: string }
> {
  const meta = await readMeta(kv, groupId);
  if (!meta) return { ok: false, status: 404, error: "not_found" };
  if (meta.ownerUid !== ownerUid) return { ok: false, status: 403, error: "forbidden" };
  if (!input || typeof input !== "object" || Array.isArray(input)) {
    return { ok: false, status: 400, error: "invalid", reason: "bad_json" };
  }
  const nameParsed = parseGroupName((input as Record<string, unknown>).name);
  if (!nameParsed.ok) {
    return { ok: false, status: 400, error: "invalid", reason: nameParsed.reason };
  }
  const updated: GroupMeta = { ...meta, name: nameParsed.name };
  await kv.set(metaKey(groupId), updated);
  return { ok: true, name: nameParsed.name };
}

export async function removeMember(
  kv: Deno.Kv,
  groupId: string,
  ownerUid: string,
  targetUid: string,
): Promise<{ ok: true } | { ok: false; status: number; error: string }> {
  const meta = await readMeta(kv, groupId);
  if (!meta) return { ok: false, status: 404, error: "not_found" };
  if (meta.ownerUid !== ownerUid) return { ok: false, status: 403, error: "forbidden" };
  if (targetUid === ownerUid) return { ok: false, status: 400, error: "invalid" };
  if (!parseUid(targetUid)) return { ok: false, status: 400, error: "invalid" };
  await kv.atomic()
    .delete(memberKey(groupId, targetUid))
    .delete(userGroupKey(targetUid, groupId))
    .commit();
  return { ok: true };
}

export async function deleteGroup(
  kv: Deno.Kv,
  groupId: string,
  ownerUid: string,
): Promise<{ ok: true } | { ok: false; status: number; error: string }> {
  const meta = await readMeta(kv, groupId);
  if (!meta) return { ok: false, status: 404, error: "not_found" };
  if (meta.ownerUid !== ownerUid) return { ok: false, status: 403, error: "forbidden" };

  const uids = await listMemberUids(kv, groupId);
  let atomic = kv.atomic()
    .delete(metaKey(groupId))
    .delete(codeKey(meta.inviteCode));
  for (const uid of uids) {
    atomic = atomic.delete(memberKey(groupId, uid)).delete(userGroupKey(uid, groupId));
  }
  await atomic.commit();
  return { ok: true };
}

export async function upsertMemberStats(
  kv: Deno.Kv,
  input: unknown,
  nowIso: string,
): Promise<{ ok: true } | { ok: false; status: number; error: string; reason?: string }> {
  if (!input || typeof input !== "object" || Array.isArray(input)) {
    return { ok: false, status: 400, error: "invalid", reason: "bad_json" };
  }
  const record = input as Record<string, unknown>;
  const uid = parseUid(record.uid);
  if (!uid) return { ok: false, status: 400, error: "invalid", reason: "bad_uid" };
  const dayKey = parseStatsDayKey(record.dayKey) ?? parseDayKey(
    typeof record.dayKey === "string" ? record.dayKey : null,
  );
  const roundKey = parseRoundKey(record.roundKey);
  if (!dayKey) return { ok: false, status: 400, error: "invalid", reason: "bad_day_key" };
  if (!roundKey) return { ok: false, status: 400, error: "invalid", reason: "bad_round_key" };

  const todayCount = parseNonNegativeInt(record.todayCount, STATS_TODAY_MAX);
  const weekCount = parseNonNegativeInt(record.weekCount, STATS_WEEK_MAX);
  const allTimeCount = parseNonNegativeInt(record.allTimeCount, STATS_ALLTIME_MAX);
  if (todayCount == null || weekCount == null || allTimeCount == null) {
    return { ok: false, status: 400, error: "invalid", reason: "bad_counts" };
  }

  const displayName = parseDisplayName(record.displayName);
  const existing = await readStats(kv, uid);
  const merged = mergeStats(existing, {
    uid,
    displayName,
    todayCount,
    weekCount,
    allTimeCount,
    dayKey,
    roundKey,
    updatedAt: nowIso,
  });
  await kv.set(statsKey(uid), merged);

  // Refresh stored display names on memberships when nickname changes.
  const groupsIter = kv.list({ prefix: ["groups", "user", uid] as const });
  for await (const entry of groupsIter) {
    const groupId = entry.key[3];
    if (typeof groupId !== "string") continue;
    const memberEntry = await kv.get<GroupMember>(memberKey(groupId, uid));
    if (!memberEntry.value) continue;
    if (memberEntry.value.displayName === merged.displayName) continue;
    await kv.set(memberKey(groupId, uid), {
      ...memberEntry.value,
      displayName: merged.displayName,
    });
  }

  return { ok: true };
}

export function parseGroupPeriod(raw: string | null): GroupPeriod {
  if (raw === "week" || raw === "alltime") return raw;
  return "today";
}

export function inviteShareUrl(origin: string, code: string): string {
  const base = origin.replace(/\/+$/, "");
  return `${base}/groups/join?code=${encodeURIComponent(code)}`;
}
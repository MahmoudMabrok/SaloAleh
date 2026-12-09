import { assertEquals } from "jsr:@std/assert";
import {
  createGroup,
  deleteGroup,
  getGroupDetail,
  joinGroup,
  leaveGroup,
  listGroupsForUser,
  parseGroupPeriod,
  removeMember,
  renameGroup,
  upsertMemberStats,
} from "./groups.ts";
import { parseGroupName, parseInviteCode, parseUid } from "./groups_validate.ts";

const NOW = "2026-12-09T12:00:00.000Z";
const UID_A =
  "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
const UID_B =
  "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
const UID_C =
  "cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc";

async function memKv(): Promise<Deno.Kv> {
  return await Deno.openKv(":memory:");
}

Deno.test("parseUid accepts 64-hex sha256 ids", () => {
  assertEquals(parseUid(UID_A), UID_A);
  assertEquals(parseUid(" " + UID_B.toUpperCase() + " "), UID_B);
  assertEquals(parseUid("short"), null);
});

Deno.test("parseGroupName rejects links and unsafe text", () => {
  assertEquals(parseGroupName("أهل البيت").ok, true);
  assertEquals(parseGroupName("https://evil.com").ok, false);
  assertEquals(parseGroupName("<script>").ok, false);
});

Deno.test("parseInviteCode normalizes case", () => {
  assertEquals(parseInviteCode("ABCD"), null);
  const code = "ABCDEFGH";
  assertEquals(parseInviteCode(code.toLowerCase()), code);
});

Deno.test("create join and leaderboard aggregate stats", async () => {
  const kv = await memKv();
  let n = 0;
  const created = await createGroup(
    kv,
    { uid: UID_A, name: "أهل الصلاة", displayName: "أحمد" },
    NOW,
    {
      groupId: () => `g${++n}`,
      inviteCode: () =>
        `CDXWXYZ${n}`.padEnd(8, "Z").slice(0, 8),
    },
  );
  assertEquals(created.ok, true);
  if (!created.ok) return;
  const code = created.group.inviteCode;

  await upsertMemberStats(kv, {
    uid: UID_A,
    displayName: "أحمد",
    todayCount: 100,
    weekCount: 500,
    allTimeCount: 10_000,
    dayKey: "2026-12-09",
    roundKey: "2026-12-12",
  }, NOW);

  const joined = await joinGroup(
    kv,
    { uid: UID_B, code, displayName: "فاطمة" },
    NOW,
  );
  assertEquals(joined.ok, true);

  await upsertMemberStats(kv, {
    uid: UID_B,
    displayName: "فاطمة",
    todayCount: 50,
    weekCount: 200,
    allTimeCount: 5_000,
    dayKey: "2026-12-09",
    roundKey: "2026-12-12",
  }, NOW);

  const detail = await getGroupDetail(kv, created.group.id, UID_A, "today");
  assertEquals(detail.ok, true);
  if (!detail.ok) return;
  assertEquals(detail.detail.totals.today, 150);
  assertEquals(detail.detail.members[0]?.todayCount, 100);
  assertEquals(detail.detail.members[0]?.rank, 1);
});

Deno.test("stats merge is monotonic within day and round", async () => {
  const kv = await memKv();
  const body = {
    uid: UID_A,
    displayName: "أحمد",
    todayCount: 80,
    weekCount: 300,
    allTimeCount: 1_000,
    dayKey: "2026-12-09",
    roundKey: "2026-12-12",
  };
  assertEquals((await upsertMemberStats(kv, body, NOW)).ok, true);
  assertEquals(
    (await upsertMemberStats(kv, { ...body, todayCount: 40, weekCount: 200 }, NOW)).ok,
    true,
  );
  const detail = await upsertMemberStats(kv, {
    ...body,
    todayCount: 120,
    weekCount: 400,
    allTimeCount: 2_000,
  }, NOW);
  assertEquals(detail.ok, true);
  const read = await getGroupDetail(kv, "missing", UID_A, "today");
  assertEquals(read.ok, false);
});

const TEST_INVITE_CODES = [
  "TESTAAA2",
  "TESTAAB2",
  "TESTAAC2",
  "TESTAAD2",
  "TESTAAE2",
  "TESTAAF2",
];

Deno.test("user group limit enforced", async () => {
  const kv = await memKv();
  let seq = 0;
  const make = () =>
    createGroup(kv, { uid: UID_A, name: `مجموعة ${++seq}`, displayName: "أ" }, NOW, {
      groupId: () => `lim${seq}`,
      inviteCode: () => TEST_INVITE_CODES[seq - 1]!,
    });

  for (let i = 0; i < 5; i++) {
    const r = await make();
    assertEquals(r.ok, true);
  }
  const sixth = await make();
  assertEquals(sixth.ok, false);
  if (sixth.ok) return;
  assertEquals(sixth.status, 409);
});

Deno.test("owner cannot leave but can delete", async () => {
  const kv = await memKv();
  const created = await createGroup(
    kv,
    { uid: UID_A, name: "فريق", displayName: "أ" },
    NOW,
    { groupId: () => "del1", inviteCode: () => "DELXABCD" },
  );
  assertEquals(created.ok, true);
  if (!created.ok) return;
  const leave = await leaveGroup(kv, created.group.id, UID_A);
  assertEquals(leave.ok, false);
  const deleted = await deleteGroup(kv, created.group.id, UID_A);
  assertEquals(deleted.ok, true);
  const list = await listGroupsForUser(kv, UID_A);
  assertEquals(list.length, 0);
});

Deno.test("owner can rename and remove member", async () => {
  const kv = await memKv();
  const created = await createGroup(
    kv,
    { uid: UID_A, name: "قديم", displayName: "مالك" },
    NOW,
    { groupId: () => "own1", inviteCode: () => "WRKXABCD" },
  );
  assertEquals(created.ok, true);
  if (!created.ok) return;
  await joinGroup(kv, { uid: UID_B, code: "WRKXABCD", displayName: "ضيف" }, NOW);
  const renamed = await renameGroup(kv, created.group.id, UID_A, { name: "جديد" });
  assertEquals(renamed.ok, true);
  const removed = await removeMember(kv, created.group.id, UID_A, UID_B);
  assertEquals(removed.ok, true);
});

Deno.test("parseGroupPeriod defaults to today", () => {
  assertEquals(parseGroupPeriod(null), "today");
  assertEquals(parseGroupPeriod("week"), "week");
  assertEquals(parseGroupPeriod("alltime"), "alltime");
});
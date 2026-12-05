import {
  isRoundScoreMaskActive,
  nextRoundEndUtc,
  roundMaskStartsUtc,
} from "./competition_window_shared.ts";

function assert(cond: boolean, msg: string) {
  if (!cond) throw new Error(msg);
}

Deno.test("winter Friday mask boundaries (04:59 off, 05:00 on, 16:59 on, 17:00 off)", () => {
  const roundEnd = nextRoundEndUtc(new Date("2026-11-06T10:00:00Z"));
  assert(
    roundEnd.toISOString() === "2026-11-06T15:00:00.000Z",
    `round end ${roundEnd.toISOString()}`,
  );
  assert(
    !isRoundScoreMaskActive(new Date("2026-11-06T02:59:00Z")),
    "04:59 Cairo should not mask",
  );
  assert(
    isRoundScoreMaskActive(new Date("2026-11-06T03:00:00Z")),
    "05:00 Cairo should mask",
  );
  assert(
    isRoundScoreMaskActive(new Date("2026-11-06T14:59:00Z")),
    "16:59 Cairo should mask",
  );
  assert(
    !isRoundScoreMaskActive(new Date("2026-11-06T15:00:00Z")),
    "17:00 Cairo should not mask",
  );
});

Deno.test("summer Friday mask boundaries with DST", () => {
  assert(
    isRoundScoreMaskActive(new Date("2026-07-03T02:00:00Z")),
    "05:00 Cairo summer",
  );
  assert(
    !isRoundScoreMaskActive(new Date("2026-07-03T14:00:00Z")),
    "17:00 Cairo summer",
  );
});

Deno.test("mask starts 12h before round end", () => {
  const end = new Date("2026-11-06T15:00:00Z");
  const start = roundMaskStartsUtc(end);
  assert(
    start.toISOString() === "2026-11-06T03:00:00.000Z",
    `mask start ${start.toISOString()}`,
  );
});

Deno.test("remote flag off", () => {
  assert(
    !isRoundScoreMaskActive(new Date("2026-11-06T10:00:00Z"), false),
    "disabled",
  );
});
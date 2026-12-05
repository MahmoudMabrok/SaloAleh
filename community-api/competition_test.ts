import { applyStatsMasking, maskLeaderboardRows } from "./competition.ts";

Deno.test("maskLeaderboardRows hides other users only", () => {
  const rows = maskLeaderboardRows(
    [
      { uid: "a", score: 100, rank: 1 },
      { uid: "b", score: 50, rank: 2 },
    ],
    { maskActive: true, viewerUid: "b" },
  );
  if (rows[0].score !== null || rows[0].scoreMasked !== true) {
    throw new Error("other user score should be null");
  }
  if (rows[1].score !== 50 || rows[1].scoreMasked !== false) {
    throw new Error("viewer score stays visible");
  }
});

Deno.test("applyStatsMasking clears topScore when active", () => {
  const out = applyStatsMasking(
    { topScore: 999, leaderboard: [{ uid: "x", score: 1 }] },
    { maskActive: true, viewerUid: null },
  );
  if (out.topScore !== null) throw new Error("topScore should be null");
  if ((out.leaderboard as { score: unknown }[])[0].score !== null) {
    throw new Error("leaderboard score masked");
  }
});
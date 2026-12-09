// Firebase reads for weekly competition-hero context (admin scripts only).
const { addDaysToDateKey } = require('./leaderboard-utils');
const { extractRoundPlayers } = require('./round-results-utils');
const {
  indexPlayerScoresByUid,
  priorAchievementRoundsByUid,
} = require('./competition-heroes-utils');

const ACHIEVEMENTS_CHUNK = 40;

async function fetchAchievementsBeforeRound(db, playerUids, closedRound) {
  const achievementValByUid = {};
  for (let i = 0; i < playerUids.length; i += ACHIEVEMENTS_CHUNK) {
    const chunk = playerUids.slice(i, i + ACHIEVEMENTS_CHUNK);
    const snaps = await Promise.all(
      chunk.map((uid) => db.ref(`mohamed_lovers/users/${uid}/achievements`).get()),
    );
    chunk.forEach((uid, j) => {
      achievementValByUid[uid] = snaps[j].exists() ? snaps[j].val() : {};
    });
  }
  return priorAchievementRoundsByUid(achievementValByUid, closedRound);
}

async function loadWeeklyHeroesContext(db, closedRound, playerUids) {
  const prevRound = addDaysToDateKey(closedRound, -7);
  const prevSnap = await db.ref(`mohamed_lovers/${prevRound}/players`).get();
  const { players: prevPlayers } = extractRoundPlayers(prevSnap.exists() ? prevSnap.val() : null);
  const previousRoundScoresByUid = indexPlayerScoresByUid(prevPlayers);
  const priorAchievementRoundsByUidMap = await fetchAchievementsBeforeRound(db, playerUids, closedRound);
  return { previousRoundScoresByUid, priorAchievementRoundsByUid: priorAchievementRoundsByUidMap };
}

const SCORE_HISTORY_CHUNK = 50;

async function fetchPreviousDayScores(db, playerUids, dateKey) {
  const scores = {};
  for (let i = 0; i < playerUids.length; i += SCORE_HISTORY_CHUNK) {
    const chunk = playerUids.slice(i, i + SCORE_HISTORY_CHUNK);
    const snaps = await Promise.all(
      chunk.map((uid) => db.ref(`mohamed_lovers/users/${uid}/scoreHistory/${dateKey}`).get()),
    );
    chunk.forEach((uid, j) => {
      const val = snaps[j].val();
      if (typeof val === 'number' && val >= 0) scores[uid] = val;
    });
  }
  return scores;
}

module.exports = {
  loadWeeklyHeroesContext,
  fetchPreviousDayScores,
};
const { computeTodayScore } = require('./leaderboard-utils');

const GROUPS_ROOT = 'groups';
const MOHAMED_LOVERS_ROOT = 'mohamed_lovers';

/**
 * Pure: build RTDB updates for groups/{id}/stats from pre-fetched player + user totals.
 *
 * @param {object} group - { id, members: { [uid]: true } }
 * @param {object} playersByUid - uid -> { totalCount, todayCount, yesterdayTotalScore, nickname }
 * @param {object} allTimeByUid - uid -> number (closed rounds total on user node)
 */
function buildGroupStatsPatch(group, playersByUid, allTimeByUid) {
  const memberUids = Object.keys(group.members || {}).filter(uid => group.members[uid] === true);
  const statsPath = `${GROUPS_ROOT}/${group.id}/stats`;
  const membersNode = {};
  let totalToday = 0;
  let totalWeek = 0;
  let totalAllTime = 0;

  for (const uid of memberUids) {
    const player = playersByUid[uid] || {};
    const total = typeof player.totalCount === 'number' ? player.totalCount : 0;
    const today = computeTodayScore({
      total,
      today: player.todayCount,
      yesterday: player.yesterdayTotalScore,
    });
    const week = total;
    const closed = typeof allTimeByUid[uid] === 'number' ? allTimeByUid[uid] : 0;
    const allTime = closed + week;
    const nickname = typeof player.nickname === 'string' ? player.nickname : '';

    membersNode[uid] = {
      todayCount: today,
      weekCount: week,
      allTimeCount: allTime,
    };
    if (nickname) membersNode[uid].displayName = nickname;

    totalToday += today;
    totalWeek += week;
    totalAllTime += allTime;
  }

  return {
    [`${statsPath}/updatedAt`]: Date.now(),
    [`${statsPath}/totals/today`]: totalToday,
    [`${statsPath}/totals/week`]: totalWeek,
    [`${statsPath}/totals/allTime`]: totalAllTime,
    [`${statsPath}/members`]: membersNode,
  };
}

/**
 * Reads all groups and current-round players, writes groups/{id}/stats (admin).
 */
async function populateFriendGroupStats(db, roundKey) {
  const groupsSnap = await db.ref(GROUPS_ROOT).get();
  if (!groupsSnap.exists()) {
    console.log('[groups] No groups node — skipping stats.');
    return { groupCount: 0 };
  }

  const playersSnap = await db.ref(`${MOHAMED_LOVERS_ROOT}/${roundKey}/players`).get();
  const playersByUid = {};
  if (playersSnap.exists()) {
    playersSnap.forEach(child => {
      const data = child.val();
      if (data && typeof data.uid === 'string') {
        playersByUid[data.uid] = data;
      }
    });
  }

  const groups = [];
  groupsSnap.forEach(child => {
    const val = child.val();
    if (val && typeof val === 'object' && val.members) {
      groups.push({ id: child.key, members: val.members });
    }
  });

  if (groups.length === 0) {
    console.log('[groups] No groups with members — skipping stats.');
    return { groupCount: 0 };
  }

  const allUids = new Set();
  for (const g of groups) {
    Object.keys(g.members || {}).forEach(uid => allUids.add(uid));
  }

  const allTimeByUid = {};
  await Promise.all([...allUids].map(async uid => {
    const snap = await db.ref(`${MOHAMED_LOVERS_ROOT}/users/${uid}/allTimeTotal`).get();
    const n = snap.val();
    if (typeof n === 'number' && n >= 0) allTimeByUid[uid] = n;
  }));

  const updates = {};
  for (const group of groups) {
    Object.assign(updates, buildGroupStatsPatch(group, playersByUid, allTimeByUid));
  }

  await db.ref().update(updates);
  console.log(`[groups] Updated stats for ${groups.length} group(s).`);
  return { groupCount: groups.length };
}

module.exports = {
  buildGroupStatsPatch,
  populateFriendGroupStats,
  GROUPS_ROOT,
};
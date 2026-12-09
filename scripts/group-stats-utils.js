const { computeTodayScore } = require('./leaderboard-utils');

const GROUPS_ROOT = 'groups';
const MOHAMED_LOVERS_ROOT = 'mohamed_lovers';
const GROUPS_LEADERBOARD_CURRENT = 'groupsLeaderboard/current';
const GROUP_ROUNDS_ROOT = 'groupRounds';
const LEADERBOARD_TOP_N = 50;
const CHAMPION_TOP_N = 3;

/**
 * Pure: build RTDB updates for groups/{id}/stats from pre-fetched player + user totals.
 *
 * @param {object} group - { id, members: { [uid]: true } }
 * @param {object} playersByUid - uid -> { totalCount, todayCount, yesterdayTotalScore, nickname }
 * @param {object} allTimeByUid - uid -> number (closed rounds total on user node)
 * @param {number} [weekRank] - optional global rank among all groups this round
 */
function buildGroupStatsPatch(group, playersByUid, allTimeByUid, weekRank) {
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

  const patch = {
    [`${statsPath}/updatedAt`]: Date.now(),
    [`${statsPath}/totals/today`]: totalToday,
    [`${statsPath}/totals/week`]: totalWeek,
    [`${statsPath}/totals/allTime`]: totalAllTime,
    [`${statsPath}/members`]: membersNode,
  };
  if (typeof weekRank === 'number' && weekRank > 0) {
    patch[`${statsPath}/rank`] = weekRank;
  }
  return patch;
}

function parseGroupsFromSnap(groupsSnap) {
  const groups = [];
  if (!groupsSnap || !groupsSnap.exists()) return groups;
  groupsSnap.forEach(child => {
    const val = child.val();
    if (!val || typeof val !== 'object' || !val.members) return;
    const memberUids = Object.keys(val.members).filter(uid => val.members[uid] === true);
    if (memberUids.length === 0) return;
    groups.push({
      id: child.key,
      name: typeof val.name === 'string' ? val.name.trim() : '',
      members: val.members,
      memberCount: memberUids.length,
    });
  });
  return groups;
}

function weekTotalFromPatch(groupId, patch) {
  return patch[`${GROUPS_ROOT}/${groupId}/stats/totals/week`] ?? 0;
}

/**
 * Pure: rank groups by weekly (round) total. Tie-break: name (ar), then groupId.
 * Returns full ranking plus a top-N slice for the public leaderboard node.
 */
function rankGroupsByWeekTotal(groups, weekTotalByGroupId, limit = LEADERBOARD_TOP_N) {
  const rows = groups.map(g => ({
    groupId: g.id,
    name: g.name || '',
    memberCount: g.memberCount,
    total: typeof weekTotalByGroupId[g.id] === 'number' ? weekTotalByGroupId[g.id] : 0,
  }));
  rows.sort(
    (a, b) => b.total - a.total
      || a.name.localeCompare(b.name, 'ar')
      || String(a.groupId).localeCompare(String(b.groupId)),
  );
  const ranked = rows.map((r, i) => ({ ...r, rank: i + 1 }));
  const rankByGroupId = Object.fromEntries(ranked.map(r => [r.groupId, r.rank]));
  return { ranked, entries: ranked.slice(0, limit), rankByGroupId };
}

/**
 * Pure: build the weekly champion record written to groupRounds/{roundId}.
 */
function buildWeeklyGroupRoundRecord(ranked, roundId) {
  const winner = ranked[0];
  if (!winner || winner.total <= 0) return null;
  return {
    winnerGroupId: winner.groupId,
    winnerName: winner.name,
    total: winner.total,
    memberCount: winner.memberCount,
    top3: ranked.slice(0, CHAMPION_TOP_N).map(e => ({
      groupId: e.groupId,
      name: e.name,
      total: e.total,
      memberCount: e.memberCount,
      rank: e.rank,
    })),
    roundId,
    recordedAt: Date.now(),
  };
}

async function fetchPlayersForRound(db, roundKey) {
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
  return playersByUid;
}

async function fetchAllTimeByUid(db, uids) {
  const allTimeByUid = {};
  await Promise.all([...uids].map(async uid => {
    const snap = await db.ref(`${MOHAMED_LOVERS_ROOT}/users/${uid}/allTimeTotal`).get();
    const n = snap.val();
    if (typeof n === 'number' && n >= 0) allTimeByUid[uid] = n;
  }));
  return allTimeByUid;
}

async function loadGroupsScoringContext(db, roundKey) {
  const groupsSnap = await db.ref(GROUPS_ROOT).get();
  const groups = parseGroupsFromSnap(groupsSnap);
  const playersByUid = await fetchPlayersForRound(db, roundKey);
  const allUids = new Set();
  for (const g of groups) {
    Object.keys(g.members || {}).forEach(uid => allUids.add(uid));
  }
  const allTimeByUid = await fetchAllTimeByUid(db, allUids);
  return { groups, playersByUid, allTimeByUid };
}

function computeGroupWeekTotals(groups, playersByUid, allTimeByUid) {
  const weekTotalByGroupId = {};
  for (const group of groups) {
    const patch = buildGroupStatsPatch(group, playersByUid, allTimeByUid);
    weekTotalByGroupId[group.id] = weekTotalFromPatch(group.id, patch);
  }
  return weekTotalByGroupId;
}

/**
 * Reads all groups and current-round players, writes groups/{id}/stats + groupsLeaderboard/current.
 */
async function populateFriendGroupStats(db, roundKey) {
  const { groups, playersByUid, allTimeByUid } = await loadGroupsScoringContext(db, roundKey);
  if (groups.length === 0) {
    console.log('[groups] No groups with members — skipping stats.');
    return { groupCount: 0 };
  }

  const weekTotalByGroupId = computeGroupWeekTotals(groups, playersByUid, allTimeByUid);
  const { entries, rankByGroupId } = rankGroupsByWeekTotal(groups, weekTotalByGroupId);

  const updates = {};
  for (const group of groups) {
    Object.assign(
      updates,
      buildGroupStatsPatch(group, playersByUid, allTimeByUid, rankByGroupId[group.id]),
    );
  }
  updates[GROUPS_LEADERBOARD_CURRENT] = {
    roundId: roundKey,
    updatedAt: Date.now(),
    groupCount: groups.length,
    entries,
  };

  await db.ref().update(updates);
  console.log(`[groups] Updated stats + leaderboard for ${groups.length} group(s), round ${roundKey}.`);
  return { groupCount: groups.length, entries: entries.length };
}

/**
 * On round close: record weekly group champion (idempotent per roundId).
 * @param {import('firebase-admin')} admin - for ServerValue.increment
 */
async function awardWeeklyGroupChampion(db, admin, closedRoundKey) {
  const markerRef = db.ref(`${GROUP_ROUNDS_ROOT}/${closedRoundKey}`);
  const existing = await markerRef.get();
  if (existing.exists()) {
    const val = existing.val();
    if (val && typeof val.winnerGroupId === 'string') {
      console.log(`[groups] Champion for ${closedRoundKey} already recorded — skipping.`);
      return val;
    }
  }

  const { groups, playersByUid, allTimeByUid } = await loadGroupsScoringContext(db, closedRoundKey);
  if (groups.length === 0) {
    console.log('[groups] No groups — skipping weekly champion.');
    return null;
  }

  const weekTotalByGroupId = computeGroupWeekTotals(groups, playersByUid, allTimeByUid);
  const { ranked } = rankGroupsByWeekTotal(groups, weekTotalByGroupId, groups.length);
  const record = buildWeeklyGroupRoundRecord(ranked, closedRoundKey);
  if (!record) {
    console.log(`[groups] No positive group total for ${closedRoundKey} — skipping champion.`);
    return null;
  }

  const updates = {
    [`${GROUP_ROUNDS_ROOT}/${closedRoundKey}`]: record,
    [`${GROUP_ROUNDS_ROOT}/latest`]: {
      roundId: closedRoundKey,
      winnerGroupId: record.winnerGroupId,
      winnerName: record.winnerName,
      total: record.total,
      memberCount: record.memberCount,
    },
    [`${GROUPS_ROOT}/${record.winnerGroupId}/stats/championWins`]:
      admin.database.ServerValue.increment(1),
  };
  await db.ref().update(updates);
  console.log(
    `[groups] Weekly champion: ${record.winnerName} (${record.winnerGroupId}) total=${record.total}`,
  );
  return record;
}

module.exports = {
  buildGroupStatsPatch,
  parseGroupsFromSnap,
  rankGroupsByWeekTotal,
  buildWeeklyGroupRoundRecord,
  populateFriendGroupStats,
  awardWeeklyGroupChampion,
  GROUPS_ROOT,
  GROUPS_LEADERBOARD_CURRENT,
  LEADERBOARD_TOP_N,
};
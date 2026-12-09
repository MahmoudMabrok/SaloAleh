// Competition leagues: JSON artifacts under leagues/ (no Firebase). Pure helpers for node:test.
const fs = require('fs');
const path = require('path');
const { cairoIsoTimestamp, cleanName, cleanCountryCode } = require('./round-results-utils');

const TIERS = ['baraka', 'nur', 'fidda', 'dhahab', 'fadaa'];
const GROUP_SIZE = 30;
const PROMOTE_COUNT = 5;
const RELEGATE_COUNT = 5;
const SCHEMA_VERSION = 1;
const DEFAULT_LEAGUES_DIR = path.join(__dirname, '..', 'leagues');
const DIVISIONS_SUBDIR = 'divisions';

function tierIndex(tierId) {
  const i = TIERS.indexOf(tierId);
  return i < 0 ? 0 : i;
}

function tierPromoted(tierId) {
  return TIERS[Math.min(tierIndex(tierId) + 1, TIERS.length - 1)];
}

function tierRelegated(tierId) {
  return TIERS[Math.max(tierIndex(tierId) - 1, 0)];
}

function zoneForRank(rank, groupSize, promote = PROMOTE_COUNT, relegate = RELEGATE_COUNT) {
  if (rank <= promote) return 'promotion';
  if (rank > groupSize - relegate) return 'relegation';
  return 'safe';
}

function compareLeaguePlayers(a, b) {
  const scoreA = typeof a.score === 'number' ? a.score : 0;
  const scoreB = typeof b.score === 'number' ? b.score : 0;
  if (scoreB !== scoreA) return scoreB - scoreA;
  const ua = a.updatedAt || 0;
  const ub = b.updatedAt || 0;
  if (ua !== ub) return ua - ub;
  return String(a.uid).localeCompare(String(b.uid));
}

function playerToMember(player, rank, groupSize) {
  const flag = cleanCountryCode(player.countryCode);
  return {
    uid: player.uid,
    name: cleanName(player.nickname),
    ...(flag ? { flag } : {}),
    score: typeof player.score === 'number' ? player.score : 0,
    rank,
    zone: zoneForRank(rank, groupSize),
  };
}

function rankDivisionMembers(memberPlayers) {
  const sorted = memberPlayers.slice().sort(compareLeaguePlayers);
  const groupSize = sorted.length;
  return sorted.map((p, i) => playerToMember(p, i + 1, groupSize));
}

function computeTierNext({ tier, rank, score, groupSize = GROUP_SIZE }) {
  const safeTier = TIERS.includes(tier) ? tier : 'baraka';
  if (typeof score !== 'number' || score <= 0) {
    return tierRelegated(safeTier);
  }
  if (rank <= PROMOTE_COUNT) return tierPromoted(safeTier);
  if (rank > groupSize - RELEGATE_COUNT) return tierRelegated(safeTier);
  return safeTier;
}

function loadState(dir = DEFAULT_LEAGUES_DIR) {
  const file = path.join(dir, 'state.json');
  try {
    const parsed = JSON.parse(fs.readFileSync(file, 'utf8'));
    if (parsed && parsed.users && typeof parsed.users === 'object') return parsed;
  } catch (_) {
    // missing state — start fresh
  }
  return { schemaVersion: SCHEMA_VERSION, users: {} };
}

function saveState(state, dir = DEFAULT_LEAGUES_DIR) {
  fs.mkdirSync(dir, { recursive: true });
  const file = path.join(dir, 'state.json');
  const next = { schemaVersion: SCHEMA_VERSION, users: state.users || {} };
  fs.writeFileSync(file, JSON.stringify(next, null, 2) + '\n');
  return file;
}

function divisionKey(tier, index) {
  return `${tier}-${index}`;
}

function countByDivision(state, tier) {
  const counts = new Map();
  for (const row of Object.values(state.users || {})) {
    if (!row || row.tier !== tier || !row.divisionId) continue;
    counts.set(row.divisionId, (counts.get(row.divisionId) || 0) + 1);
  }
  return counts;
}

/** Mid-week join: least-filled division in tier, creating a new bucket when all are full. */
function pickDivisionForNewUser(state, tier) {
  const counts = countByDivision(state, tier);
  let bestId = null;
  let bestCount = Infinity;
  for (const [id, count] of counts.entries()) {
    if (count < GROUP_SIZE && count < bestCount) {
      bestCount = count;
      bestId = id;
    }
  }
  if (bestId) return bestId;
  const nextIndex = counts.size === 0
    ? 0
    : Math.max(...[...counts.keys()].map(k => parseInt(k.split('-').pop(), 10)).filter(n => !Number.isNaN(n))) + 1;
  return divisionKey(tier, nextIndex);
}

function ensurePlayersInState(state, players) {
  for (const p of players || []) {
    if (!p?.uid) continue;
    if (state.users[p.uid]) continue;
    const tier = 'baraka';
    const divisionId = pickDivisionForNewUser(state, tier);
    state.users[p.uid] = { tier, divisionId };
  }
}

function groupPlayersByDivision(state, players) {
  const byUid = new Map();
  for (const p of players || []) {
    if (p?.uid) byUid.set(p.uid, p);
  }
  const buckets = new Map();
  for (const [uid, row] of Object.entries(state.users || {})) {
    if (!row?.divisionId) continue;
    const player = byUid.get(uid) || {
      uid,
      score: 0,
      updatedAt: 0,
      nickname: '',
      countryCode: null,
    };
    const list = buckets.get(row.divisionId) || [];
    list.push(player);
    buckets.set(row.divisionId, list);
  }
  return buckets;
}

function assignUsersToDivisionsForTier(uids, tier) {
  const sorted = uids.slice().sort((a, b) => String(a).localeCompare(String(b)));
  const assignments = {};
  for (let i = 0; i < sorted.length; i += GROUP_SIZE) {
    const chunkIndex = Math.floor(i / GROUP_SIZE);
    const divisionId = divisionKey(tier, chunkIndex);
    for (const uid of sorted.slice(i, i + GROUP_SIZE)) {
      assignments[uid] = { tier, divisionId };
    }
  }
  return assignments;
}

function rebuildStateTiers(state, tierByUid, roundKey) {
  const byTier = new Map();
  for (const [uid, tier] of Object.entries(tierByUid)) {
    const t = TIERS.includes(tier) ? tier : 'baraka';
    const list = byTier.get(t) || [];
    list.push(uid);
    byTier.set(t, list);
  }
  const nextUsers = {};
  for (const tier of TIERS) {
    const uids = byTier.get(tier) || [];
    if (uids.length === 0) continue;
    const assigned = assignUsersToDivisionsForTier(uids, tier);
    Object.assign(nextUsers, assigned);
  }
  for (const uid of Object.keys(state.users || {})) {
    if (!tierByUid[uid] && state.users[uid]) {
      nextUsers[uid] = state.users[uid];
    }
  }
  state.users = nextUsers;
  state.lastRoundKey = roundKey;
}

function buildUserIndex(state) {
  const index = {};
  for (const [uid, row] of Object.entries(state.users || {})) {
    if (!row?.tier || !row?.divisionId) continue;
    index[uid] = { tier: row.tier, divisionId: row.divisionId };
  }
  return index;
}

function readClosedRoundFile(closedRound, dir = DEFAULT_LEAGUES_DIR) {
  try {
    const file = path.join(dir, `${closedRound}.json`);
    return JSON.parse(fs.readFileSync(file, 'utf8'));
  } catch (_) {
    return null;
  }
}

function writeDivisionFile({ roundId, tier, divisionId, members, dir = DEFAULT_LEAGUES_DIR }) {
  const folder = path.join(dir, DIVISIONS_SUBDIR, roundId);
  fs.mkdirSync(folder, { recursive: true });
  const payload = {
    roundId,
    tier,
    divisionId,
    groupSize: GROUP_SIZE,
    promoteCount: PROMOTE_COUNT,
    relegateCount: RELEGATE_COUNT,
    members,
  };
  const file = path.join(folder, `${divisionId}.json`);
  fs.writeFileSync(file, JSON.stringify(payload, null, 2) + '\n');
  return file;
}

function writeLatestIndex({
  roundId,
  closed,
  closedAt,
  userIndex,
  dir = DEFAULT_LEAGUES_DIR,
}) {
  const latestFile = path.join(dir, 'latest.json');
  let keep = true;
  try {
    const prev = JSON.parse(fs.readFileSync(latestFile, 'utf8'));
    if (prev?.roundId && String(roundId) < String(prev.roundId)) keep = false;
  } catch (_) {
    keep = true;
  }
  if (!keep) return null;

  const payload = {
    schemaVersion: SCHEMA_VERSION,
    roundId,
    updatedAt: cairoIsoTimestamp(),
    closed: !!closed,
    promoteCount: PROMOTE_COUNT,
    relegateCount: RELEGATE_COUNT,
    groupSize: GROUP_SIZE,
    userIndex,
    ...(closedAt ? { closedAt } : {}),
  };
  fs.mkdirSync(dir, { recursive: true });
  fs.writeFileSync(latestFile, JSON.stringify(payload, null, 2) + '\n');
  return latestFile;
}

function writeLiveStandings({ roundKey, players, dir = DEFAULT_LEAGUES_DIR }) {
  const state = loadState(dir);
  ensurePlayersInState(state, players);
  const buckets = groupPlayersByDivision(state, players);
  const written = [];
  const tiersSeen = new Set();

  for (const [divisionId, memberPlayers] of buckets.entries()) {
    const tier = divisionId.split('-')[0];
    if (!TIERS.includes(tier)) continue;
    tiersSeen.add(tier);
    const members = rankDivisionMembers(memberPlayers);
    written.push(writeDivisionFile({ roundId: roundKey, tier, divisionId, members, dir }));
  }

  saveState(state, dir);
  const latest = writeLatestIndex({
    roundId: roundKey,
    closed: false,
    userIndex: buildUserIndex(state),
    dir,
  });
  if (latest) written.push(latest);
  return written;
}

/**
 * Idempotent round close: ranks divisions, applies tier changes, opens the next round layout.
 * `players` = full list for the closed round (with uid + score).
 */
function buildPublicLeagueMovements(promotions, demotions, players) {
  const byUid = new Map((players || []).map(p => [p.uid, p]));
  const toPublic = row => {
    const p = byUid.get(row.uid) || {};
    const flag = cleanCountryCode(p.countryCode);
    const entry = {
      name: cleanName(p.nickname || p.name || ''),
      fromTier: row.fromTier,
      toTier: row.toTier,
    };
    if (flag) entry.flag = flag;
    return entry;
  };
  return {
    promoted: (promotions || []).map(toPublic),
    demoted: (demotions || []).map(toPublic),
  };
}

function processLeagueRoundClose({
  closedRound,
  newRoundKey,
  players,
  closedAt,
  dir = DEFAULT_LEAGUES_DIR,
}) {
  const existing = readClosedRoundFile(closedRound, dir);
  if (existing?.closed === true) {
    return { skipped: true, written: [] };
  }

  const state = loadState(dir);
  ensurePlayersInState(state, players);
  const buckets = groupPlayersByDivision(state, players);

  const promotions = [];
  const demotions = [];
  const tierNextByUid = {};

  for (const [divisionId, memberPlayers] of buckets.entries()) {
    const tier = divisionId.split('-')[0];
    const members = rankDivisionMembers(memberPlayers);
    for (const m of members) {
      const next = computeTierNext({
        tier,
        rank: m.rank,
        score: m.score,
        groupSize: members.length,
      });
      tierNextByUid[m.uid] = next;
      if (next !== tier) {
        const row = { uid: m.uid, fromTier: tier, toTier: next, rank: m.rank, divisionId };
        if (tierIndex(next) > tierIndex(tier)) promotions.push(row);
        else demotions.push(row);
      }
    }
    writeDivisionFile({
      roundId: closedRound,
      tier,
      divisionId,
      members,
      dir,
    });
  }

  rebuildStateTiers(state, tierNextByUid, newRoundKey);
  saveState(state, dir);

  const movements = buildPublicLeagueMovements(promotions, demotions, players);
  const closedPayload = {
    schemaVersion: SCHEMA_VERSION,
    roundId: closedRound,
    closed: true,
    closedAt: closedAt || cairoIsoTimestamp(),
    promoteCount: PROMOTE_COUNT,
    relegateCount: RELEGATE_COUNT,
    promotions,
    demotions,
    movements,
  };
  fs.mkdirSync(dir, { recursive: true });
  const closedFile = path.join(dir, `${closedRound}.json`);
  fs.writeFileSync(closedFile, JSON.stringify(closedPayload, null, 2) + '\n');

  const liveWritten = writeLiveStandings({ roundKey: newRoundKey, players: [], dir });

  return {
    skipped: false,
    written: [closedFile, ...liveWritten],
    promotions,
    demotions,
  };
}

module.exports = {
  TIERS,
  GROUP_SIZE,
  PROMOTE_COUNT,
  RELEGATE_COUNT,
  DEFAULT_LEAGUES_DIR,
  tierIndex,
  tierPromoted,
  tierRelegated,
  zoneForRank,
  compareLeaguePlayers,
  computeTierNext,
  rankDivisionMembers,
  loadState,
  saveState,
  ensurePlayersInState,
  pickDivisionForNewUser,
  writeLiveStandings,
  buildPublicLeagueMovements,
  processLeagueRoundClose,
};
const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('fs');
const os = require('os');
const path = require('path');
const {
  zoneForRank,
  movementCountsForDivisionSize,
  computeTierNext,
  rankDivisionMembers,
  singleDivisionId,
  mergeSingleDivisionPerTier,
  writeLiveStandings,
  buildPublicLeagueMovements,
  processLeagueRoundClose,
  leaguePublicName,
  loadState,
  tierForInitialSeedRank,
  buildInitialSeedTierByUid,
  applyInitialSeedIfNeeded,
  isLeagueStateUnseeded,
  saveState,
  INITIAL_SEED_TIERS_BY_BAND,
  INITIAL_SEED_REST_TIER,
} = require('./leagues-utils');

function player(uid, score, updatedAt = 0) {
  return { uid, score, updatedAt, nickname: `n-${uid}`, countryCode: 'EG' };
}

describe('leaguePublicName', () => {
  it('uses nickname when set', () => {
    assert.equal(leaguePublicName('abc', 'TESNIM'), 'TESNIM');
  });

  it('falls back to uid suffix when nickname blank', () => {
    const uid = '023ccb5cd07e0308bdbf6d28c6663e24d53e25bf8ba718bacf52f38e01025e0b';
    assert.equal(leaguePublicName(uid, ''), '025E0B');
  });
});

describe('zoneForRank', () => {
  it('marks top 5 promotion and bottom 5 relegation in a group of 30', () => {
    assert.equal(zoneForRank(1, 30), 'promotion');
    assert.equal(zoneForRank(5, 30), 'promotion');
    assert.equal(zoneForRank(6, 30), 'safe');
    assert.equal(zoneForRank(25, 30), 'safe');
    assert.equal(zoneForRank(26, 30), 'relegation');
    assert.equal(zoneForRank(30, 30), 'relegation');
  });

  it('scales promotion and relegation for small divisions (~1/6, min 1, max 5)', () => {
    assert.deepEqual(movementCountsForDivisionSize(30), { promote: 5, relegate: 5 });
    assert.deepEqual(movementCountsForDivisionSize(200), { promote: 5, relegate: 5 });
    assert.deepEqual(movementCountsForDivisionSize(12), { promote: 2, relegate: 2 });
    assert.deepEqual(movementCountsForDivisionSize(5), { promote: 1, relegate: 1 });
    assert.equal(zoneForRank(3, 12), 'safe');
    assert.equal(zoneForRank(11, 12), 'relegation');
    assert.equal(zoneForRank(5, 200), 'promotion');
    assert.equal(zoneForRank(196, 200), 'relegation');
    assert.equal(zoneForRank(100, 200), 'safe');
  });
});

describe('initial league seeding', () => {
  const [fadaa, dhahab, fidda, nur] = INITIAL_SEED_TIERS_BY_BAND;

  it('maps global ranks to all five tiers at 30/60/90/120 boundaries', () => {
    assert.equal(tierForInitialSeedRank(1), fadaa);
    assert.equal(tierForInitialSeedRank(30), fadaa);
    assert.equal(tierForInitialSeedRank(31), dhahab);
    assert.equal(tierForInitialSeedRank(60), dhahab);
    assert.equal(tierForInitialSeedRank(61), fidda);
    assert.equal(tierForInitialSeedRank(90), fidda);
    assert.equal(tierForInitialSeedRank(91), nur);
    assert.equal(tierForInitialSeedRank(120), nur);
    assert.equal(tierForInitialSeedRank(121), INITIAL_SEED_REST_TIER);
  });

  it('fills upper tiers first when fewer than 120 players (65 → 30+30+5)', () => {
    const players = Array.from({ length: 65 }, (_, i) => player(`u${String(i).padStart(2, '0')}`, 1000 - i, i));
    const tierByUid = buildInitialSeedTierByUid(players);
    assert.equal(Object.values(tierByUid).filter(t => t === fadaa).length, 30);
    assert.equal(Object.values(tierByUid).filter(t => t === dhahab).length, 30);
    assert.equal(Object.values(tierByUid).filter(t => t === fidda).length, 5);
    assert.equal(Object.values(tierByUid).filter(t => t === nur).length, 0);
    assert.equal(Object.values(tierByUid).filter(t => t === INITIAL_SEED_REST_TIER).length, 0);
  });

  it('distributes 168 players as 30 per upper band and 48 in بركة', () => {
    const players = Array.from({ length: 168 }, (_, i) => player(`u${i}`, 1000 - i, 0));
    const counts = Object.values(buildInitialSeedTierByUid(players)).reduce((acc, t) => {
      acc[t] = (acc[t] || 0) + 1;
      return acc;
    }, {});
    assert.equal(counts[fadaa], 30);
    assert.equal(counts[dhahab], 30);
    assert.equal(counts[fidda], 30);
    assert.equal(counts[nur], 30);
    assert.equal(counts[INITIAL_SEED_REST_TIER], 48);
  });

  it('breaks score ties by earlier updatedAt then uid', () => {
    const base = Array.from({ length: 29 }, (_, i) => player(`x${i}`, 100, 0));
    const tierByUid = buildInitialSeedTierByUid([
      ...base,
      player('late', 10, 5),
      player('early', 10, 1),
    ]);
    assert.equal(tierByUid.early, fadaa);
    assert.equal(tierByUid.late, dhahab);
  });

  it('does not seed on an empty closed round', () => {
    const state = { schemaVersion: 1, users: {} };
    const result = applyInitialSeedIfNeeded(state, [], '2026-12-04');
    assert.equal(result.seeded, false);
    assert.equal(isLeagueStateUnseeded(state), true);
  });

  it('seeds once into a single division per tier', () => {
    const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'leagues-seed-'));
    const state = { schemaVersion: 1, users: {} };
    const players = Array.from({ length: 35 }, (_, i) => player(`u${i}`, 100 - i, 0));
    const first = applyInitialSeedIfNeeded(state, players, '2026-12-04');
    assert.equal(first.seeded, true);
    saveState(state, dir);
    const again = applyInitialSeedIfNeeded(state, players, '2026-12-04');
    assert.equal(again.seeded, false);
    const reloaded = loadState(dir);
    assert.equal(reloaded.initialSeedRound, '2026-12-04');
    assert.equal(reloaded.users.u0.tier, fadaa);
    assert.equal(Object.values(reloaded.users).filter(r => r.tier === fadaa).length, 30);
    assert.equal(
      new Set(Object.values(reloaded.users).filter(r => r.tier === fadaa).map(r => r.divisionId)).size,
      1,
    );
    assert.equal(reloaded.users.u0.divisionId, singleDivisionId(fadaa));
  });
});

describe('computeTierNext', () => {
  it('promotes rank 5 and relegates rank 26', () => {
    assert.equal(computeTierNext({ tier: 'fidda', rank: 5, score: 100 }), 'dhahab');
    assert.equal(computeTierNext({ tier: 'fidda', rank: 26, score: 100 }), 'nur');
    assert.equal(computeTierNext({ tier: 'fidda', rank: 15, score: 100 }), 'fidda');
  });

  it('drops one tier on a zero-score week with no promotion', () => {
    assert.equal(computeTierNext({ tier: 'dhahab', rank: 1, score: 0 }), 'fidda');
    assert.equal(computeTierNext({ tier: 'baraka', rank: 30, score: 0 }), 'baraka');
  });

  it('floors and caps tier changes', () => {
    assert.equal(computeTierNext({ tier: 'fadaa', rank: 1, score: 50 }), 'fadaa');
    assert.equal(computeTierNext({ tier: 'baraka', rank: 30, score: 50 }), 'baraka');
  });
});

describe('rankDivisionMembers', () => {
  it('sorts score desc then updatedAt asc then uid', () => {
    const ranked = rankDivisionMembers([
      player('b', 10, 2),
      player('a', 10, 1),
      player('c', 20, 0),
    ]);
    assert.deepEqual(ranked.map(m => m.uid), ['c', 'a', 'b']);
    assert.equal(ranked[0].rank, 1);
    assert.equal(ranked[0].zone, 'promotion');
  });
});

describe('single division per tier', () => {
  it('places brand-new players in baraka-0', () => {
    const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'leagues-new-'));
    const players = [player('newbie', 1, 0), player('veteran', 500, 0)];
    const state = loadState(dir);
    state.users.veteran = { tier: 'dhahab', divisionId: 'dhahab-2' };
    saveState(state, dir);
    writeLiveStandings({ roundKey: '2026-12-05', players, dir });
    const reloaded = loadState(dir);
    assert.equal(reloaded.users.newbie.tier, 'baraka');
    assert.equal(reloaded.users.newbie.divisionId, singleDivisionId('baraka'));
    assert.equal(reloaded.users.veteran.tier, 'dhahab');
    assert.equal(reloaded.users.veteran.divisionId, singleDivisionId('dhahab'));
  });

  it('merges legacy multi-division tiers idempotently', () => {
    const state = {
      users: {
        a: { tier: 'fidda', divisionId: 'fidda-0' },
        b: { tier: 'fidda', divisionId: 'fidda-3' },
        c: { tier: 'nur', divisionId: 'nur-1' },
      },
    };
    assert.equal(mergeSingleDivisionPerTier(state), true);
    assert.equal(state.users.b.divisionId, 'fidda-0');
    assert.equal(state.users.c.divisionId, 'nur-0');
    assert.equal(mergeSingleDivisionPerTier(state), false);
  });
});

describe('buildPublicLeagueMovements', () => {
  it('strips uids and keeps name flag tiers', () => {
    const players = [
      { uid: 'a', nickname: 'Ali', countryCode: 'EG', score: 10 },
    ];
    const m = buildPublicLeagueMovements(
      [{ uid: 'a', fromTier: 'baraka', toTier: 'nur', rank: 1, divisionId: 'baraka-0' }],
      [],
      players,
    );
    assert.equal(m.promoted.length, 1);
    assert.equal(m.promoted[0].name, 'Ali');
    assert.equal(m.promoted[0].flag, 'EG');
    assert.equal(m.promoted[0].fromTier, 'baraka');
    assert.deepEqual(m.demoted, []);
  });
});

describe('writeLiveStandings + round close', () => {
  it('writes latest.json and division files idempotently on close', () => {
    const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'leagues-'));
    const uids = Array.from({ length: 35 }, (_, i) => `u${i}`);
    const players = uids.map((uid, i) => player(uid, 1000 - i, i));

    writeLiveStandings({ roundKey: '2026-12-05', players, dir });
    const latest = JSON.parse(fs.readFileSync(path.join(dir, 'latest.json'), 'utf8'));
    assert.equal(latest.roundId, '2026-12-05');
    assert.equal(latest.userIndex.u0.tier, 'baraka');

    const close = processLeagueRoundClose({
      closedRound: '2026-12-05',
      newRoundKey: '2026-12-12',
      players,
      closedAt: '2026-12-05T17:10:00+02:00',
      dir,
    });
    assert.equal(close.skipped, false);
    assert.ok(close.promotions.length >= 1);

    const again = processLeagueRoundClose({
      closedRound: '2026-12-05',
      newRoundKey: '2026-12-12',
      players,
      dir,
    });
    assert.equal(again.skipped, true);

    const state = loadState(dir);
    assert.ok(state.users.u0);
    const latest2 = JSON.parse(fs.readFileSync(path.join(dir, 'latest.json'), 'utf8'));
    assert.equal(latest2.roundId, '2026-12-12');
  });

  it('applies top 5 / bottom 5 in a large single division', () => {
    const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'leagues-large-'));
    const players = Array.from({ length: 200 }, (_, i) => player(`u${i}`, 1000 - i, i));
    writeLiveStandings({ roundKey: '2026-12-05', players, dir });
    const division = JSON.parse(
      fs.readFileSync(path.join(dir, 'divisions', '2026-12-05', `${singleDivisionId('baraka')}.json`), 'utf8'),
    );
    assert.equal(division.members.length, 200);
    assert.equal(division.promoteCount, 5);
    assert.equal(division.relegateCount, 5);
    const top = division.members.find(m => m.uid === 'u0');
    const bottom = division.members.find(m => m.uid === 'u199');
    assert.equal(top.zone, 'promotion');
    assert.equal(bottom.zone, 'relegation');
    const close = processLeagueRoundClose({
      closedRound: '2026-12-05',
      newRoundKey: '2026-12-12',
      players,
      closedAt: '2026-12-05T17:10:00+02:00',
      dir,
    });
    assert.equal(close.promotions.filter(p => p.uid === 'u0').length, 1);
    assert.equal(close.promotions.filter(p => p.uid === 'u4').length, 1);
    // Baraka floor: relegation zone does not emit a demotion row when already at lowest tier.
    assert.equal(close.demotions.filter(p => p.uid === 'u199').length, 0);
  });
});
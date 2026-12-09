const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('fs');
const os = require('os');
const path = require('path');
const {
  zoneForRank,
  computeTierNext,
  rankDivisionMembers,
  pickDivisionForNewUser,
  writeLiveStandings,
  buildPublicLeagueMovements,
  processLeagueRoundClose,
  loadState,
} = require('./leagues-utils');

function player(uid, score, updatedAt = 0) {
  return { uid, score, updatedAt, nickname: `n-${uid}`, countryCode: 'EG' };
}

describe('zoneForRank', () => {
  it('marks top 5 promotion and bottom 5 relegation in a group of 30', () => {
    assert.equal(zoneForRank(1, 30), 'promotion');
    assert.equal(zoneForRank(5, 30), 'promotion');
    assert.equal(zoneForRank(6, 30), 'safe');
    assert.equal(zoneForRank(25, 30), 'safe');
    assert.equal(zoneForRank(26, 30), 'relegation');
    assert.equal(zoneForRank(30, 30), 'relegation');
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

describe('pickDivisionForNewUser', () => {
  it('prefers the least-filled division under 30', () => {
    const state = {
      users: {
        u1: { tier: 'baraka', divisionId: 'baraka-0' },
        u2: { tier: 'baraka', divisionId: 'baraka-0' },
        u3: { tier: 'baraka', divisionId: 'baraka-1' },
      },
    };
    assert.equal(pickDivisionForNewUser(state, 'baraka'), 'baraka-1');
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
});
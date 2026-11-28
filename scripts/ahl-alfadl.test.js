const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const {
  aggregateReferrer,
  buildReferrerEntries,
  sortReferrers,
  buildSnapshot,
  validateSnapshot,
} = require('./ahl-alfadl-utils');
const { publicId } = require('./ahl-adhikr-utils');

describe('aggregateReferrer', () => {
  it('sums referred allTimeTotal and skips users with no referrals', () => {
    const users = {
      referrer: { referrals: { a: true, b: true } },
      a: { allTimeTotal: 100 },
      b: { allTimeTotal: 50 },
    };
    const entry = aggregateReferrer({
      uid: 'uid-referrerXXXX',
      referredUids: ['a', 'b'],
      users,
      players: { 'uid-referrerXXXX': { nickname: 'محمود', countryCode: 'eg' } },
    });
    assert.equal(entry.referralCount, 2);
    assert.equal(entry.salawatTotal, 150);
    assert.equal(entry.name, 'محمود');
    assert.equal(entry.countryCode, 'EG');
    assert.equal(entry.id, publicId('uid-referrerXXXX'));
  });

  it('returns null when there are no referred uids', () => {
    assert.equal(aggregateReferrer({ uid: 'x', referredUids: [], users: {}, players: null }), null);
  });

  it('treats missing allTimeTotal as zero (never invents numbers)', () => {
    const entry = aggregateReferrer({
      uid: 'abcdef012345',
      referredUids: ['a'],
      users: { a: {} },
      players: null,
    });
    assert.equal(entry.salawatTotal, 0);
    assert.equal(entry.referralCount, 1);
    assert.equal(entry.name, publicId('abcdef012345'));
  });
});

describe('sortReferrers', () => {
  it('orders by referralCount desc, then salawatTotal desc, then id', () => {
    const sorted = sortReferrers([
      { id: 'BBB', name: 'b', referralCount: 2, salawatTotal: 100, countryCode: '' },
      { id: 'AAA', name: 'a', referralCount: 3, salawatTotal: 10, countryCode: '' },
      { id: 'CCC', name: 'c', referralCount: 2, salawatTotal: 200, countryCode: '' },
      { id: 'DDD', name: 'd', referralCount: 2, salawatTotal: 100, countryCode: '' },
    ]);
    assert.deepEqual(sorted.map((e) => e.id), ['AAA', 'CCC', 'BBB', 'DDD']);
  });
});

describe('buildReferrerEntries + buildSnapshot', () => {
  it('aggregates from code→uid and users tree, sorted', () => {
    const codeToUid = {
      CODE1: 'uidAAAA000001',
      CODE2: 'uidBBBB000002',
      CODE3: 'uidCCCC000003', // no referrals → skipped
    };
    const users = {
      uidAAAA000001: { referrals: { r1: true, r2: true } },
      uidBBBB000002: { referrals: { r3: true } },
      uidCCCC000003: {},
      r1: { allTimeTotal: 1000 },
      r2: { allTimeTotal: 500 },
      r3: { allTimeTotal: 9000 },
    };
    const players = {
      uidAAAA000001: { nickname: 'أحمد', countryCode: 'EG' },
      uidBBBB000002: { nickname: '', countryCode: 'SA' },
    };
    const snap = buildSnapshot({
      dateStr: '2026-11-28',
      codeToUid,
      users,
      players,
    });
    assert.equal(snap.date, '2026-11-28');
    assert.equal(snap.referrers.length, 2);
    // AAA has 2 referrals; BBB has 1 — AAA first even with lower salawat.
    assert.equal(snap.referrers[0].id, publicId('uidAAAA000001'));
    assert.equal(snap.referrers[0].referralCount, 2);
    assert.equal(snap.referrers[0].salawatTotal, 1500);
    assert.equal(snap.referrers[0].name, 'أحمد');
    assert.equal(snap.referrers[0].countryCode, 'EG');
    assert.equal(snap.referrers[1].referralCount, 1);
    assert.equal(snap.referrers[1].salawatTotal, 9000);
    assert.doesNotThrow(() => validateSnapshot(snap));
  });

  it('dedupes when two codes map to the same uid', () => {
    const entries = buildReferrerEntries({
      codeToUid: { A: 'sameuidXXXXXX', B: 'sameuidXXXXXX' },
      users: {
        sameuidXXXXXX: { referrals: { x: true } },
        x: { allTimeTotal: 1 },
      },
    });
    assert.equal(entries.length, 1);
  });
});

describe('validateSnapshot', () => {
  it('rejects unsorted lists and forbidden keys', () => {
    assert.throws(() => validateSnapshot({
      generatedAt: '2026-11-28T12:00:00Z',
      date: '2026-11-28',
      source: 'firebase-rtdb',
      referrers: [
        { id: 'AAAAAA', name: 'a', referralCount: 1, salawatTotal: 1, countryCode: '' },
        { id: 'BBBBBB', name: 'b', referralCount: 2, salawatTotal: 1, countryCode: '' },
      ],
    }), /sorted/);

    assert.throws(() => validateSnapshot({
      generatedAt: '2026-11-28T12:00:00Z',
      date: '2026-11-28',
      source: 'firebase-rtdb',
      referrers: [
        { id: 'AAAAAA', name: 'a', referralCount: 1, salawatTotal: 1, countryCode: '', uid: 'secret' },
      ],
    }), /non-public|forbidden/);
  });

  it('accepts an empty referrers list', () => {
    const counts = validateSnapshot({
      generatedAt: '2026-11-28T12:00:00Z',
      date: '2026-11-28',
      source: 'firebase-rtdb',
      referrers: [],
    });
    assert.equal(counts.referrerCount, 0);
  });
});

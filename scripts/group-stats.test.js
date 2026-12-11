const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const {
  buildGroupStatsPatch,
  rankGroupsByWeekTotal,
  buildWeeklyGroupRoundRecord,
  parseGroupsFromSnap,
} = require('./group-stats-utils');

describe('buildGroupStatsPatch', () => {
  it('sums member today/week/all-time and writes totals', () => {
    const group = {
      id: 'abc123',
      members: { u1: true, u2: true },
    };
    const playersByUid = {
      u1: { totalCount: 100, todayCount: 40, yesterdayTotalScore: 70, nickname: 'أحمد' },
      u2: { totalCount: 50, todayCount: 10, yesterdayTotalScore: 45 },
    };
    const allTimeByUid = { u1: 1000, u2: 2000 };

    const patch = buildGroupStatsPatch(group, playersByUid, allTimeByUid, 2);

    assert.equal(patch['groups/abc123/stats/totals/today'], 50);
    assert.equal(patch['groups/abc123/stats/totals/week'], 150);
    assert.equal(patch['groups/abc123/stats/totals/allTime'], 1000 + 100 + 2000 + 50);
    assert.equal(patch['groups/abc123/stats/members'].u1.todayCount, 40);
    assert.equal(patch['groups/abc123/stats/members'].u1.weekCount, 100);
    assert.equal(patch['groups/abc123/stats/members'].u1.allTimeCount, 1100);
    assert.equal(patch['groups/abc123/stats/members'].u1.displayName, 'أحمد');
    assert.equal(patch['groups/abc123/stats/members'].u2.todayCount, 10);
    assert.equal(patch['groups/abc123/stats/rank'], 2);
    assert.ok(typeof patch['groups/abc123/stats/updatedAt'] === 'number');
  });

  it('uses yesterday diff when todayCount is missing', () => {
    const patch = buildGroupStatsPatch(
      { id: 'g', members: { x: true } },
      { x: { totalCount: 80, yesterdayTotalScore: 30 } },
      { x: 0 },
    );
    assert.equal(patch['groups/g/stats/members'].x.todayCount, 50);
    assert.equal(patch['groups/g/stats/members'].x.allTimeCount, 80);
  });
});

describe('leaderboard vs stats week total', () => {
  it('hub entry total matches stats totals.week from the same patch', () => {
    const group = { id: 'g1', name: 'المحبون', memberCount: 1, members: { u1: true } };
    const playersByUid = {
      u1: { totalCount: 4_845, todayCount: 335, yesterdayTotalScore: 4_510 },
    };
    const patch = buildGroupStatsPatch(group, playersByUid, { u1: 0 });
    const weekTotal = patch['groups/g1/stats/totals/week'];
    assert.equal(weekTotal, 4_845);
    const { entries } = rankGroupsByWeekTotal(
      [{ id: 'g1', name: 'المحبون', memberCount: 1 }],
      { g1: weekTotal },
    );
    assert.equal(entries[0].total, weekTotal);
    assert.notEqual(entries[0].total, patch['groups/g1/stats/totals/today']);
  });
});

describe('rankGroupsByWeekTotal', () => {
  const groups = [
    { id: 'a', name: 'ألف', memberCount: 3 },
    { id: 'b', name: 'باء', memberCount: 2 },
    { id: 'c', name: 'جيم', memberCount: 4 },
  ];

  it('orders by week total desc and assigns ranks', () => {
    const weekTotalByGroupId = { a: 500, b: 900, c: 900 };
    const { entries, rankByGroupId } = rankGroupsByWeekTotal(groups, weekTotalByGroupId, 50);
    assert.equal(rankByGroupId.b, 1);
    assert.equal(rankByGroupId.c, 2);
    assert.equal(rankByGroupId.a, 3);
    assert.equal(entries[0].groupId, 'b');
    assert.equal(entries[0].rank, 1);
    assert.equal(entries[1].groupId, 'c');
    assert.equal(entries[1].rank, 2);
  });

  it('limits leaderboard entries', () => {
    const many = Array.from({ length: 60 }, (_, i) => ({
      id: `g${i}`,
      name: `فريق ${i}`,
      memberCount: 1,
    }));
    const totals = Object.fromEntries(many.map((g, i) => [g.id, 1000 - i]));
    const { entries } = rankGroupsByWeekTotal(many, totals, 50);
    assert.equal(entries.length, 50);
    assert.equal(entries[0].rank, 1);
    assert.equal(entries[49].rank, 50);
  });
});

describe('buildWeeklyGroupRoundRecord', () => {
  it('returns null when no positive total', () => {
    const ranked = [{ groupId: 'x', name: 'فريق', memberCount: 1, total: 0, rank: 1 }];
    assert.equal(buildWeeklyGroupRoundRecord(ranked, '2026-12-05'), null);
  });

  it('builds winner and top3', () => {
    const ranked = [
      { groupId: 'w', name: 'الفائز', memberCount: 5, total: 1200, rank: 1 },
      { groupId: 's', name: 'ثاني', memberCount: 3, total: 800, rank: 2 },
      { groupId: 't', name: 'ثالث', memberCount: 2, total: 400, rank: 3 },
      { groupId: 'f', name: 'رابع', memberCount: 1, total: 100, rank: 4 },
    ];
    const record = buildWeeklyGroupRoundRecord(ranked, '2026-12-05');
    assert.equal(record.winnerGroupId, 'w');
    assert.equal(record.winnerName, 'الفائز');
    assert.equal(record.total, 1200);
    assert.equal(record.top3.length, 3);
    assert.equal(record.top3[0].rank, 1);
    assert.equal(record.roundId, '2026-12-05');
  });
});

describe('parseGroupsFromSnap', () => {
  it('skips groups without members', () => {
    const fakeSnap = {
      exists: () => true,
      forEach(cb) {
        cb({ key: 'g1', val: () => ({ name: 'فريق', members: { u1: true } }) });
        cb({ key: 'g2', val: () => ({ name: 'فارغ', members: {} }) });
      },
    };
    const groups = parseGroupsFromSnap(fakeSnap);
    assert.equal(groups.length, 1);
    assert.equal(groups[0].id, 'g1');
    assert.equal(groups[0].memberCount, 1);
  });
});
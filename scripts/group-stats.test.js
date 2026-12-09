const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const { buildGroupStatsPatch } = require('./group-stats-utils');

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

    const patch = buildGroupStatsPatch(group, playersByUid, allTimeByUid);

    assert.equal(patch['groups/abc123/stats/totals/today'], 50);
    assert.equal(patch['groups/abc123/stats/totals/week'], 150);
    assert.equal(patch['groups/abc123/stats/totals/allTime'], 1000 + 100 + 2000 + 50);
    assert.equal(patch['groups/abc123/stats/members'].u1.todayCount, 40);
    assert.equal(patch['groups/abc123/stats/members'].u1.weekCount, 100);
    assert.equal(patch['groups/abc123/stats/members'].u1.allTimeCount, 1100);
    assert.equal(patch['groups/abc123/stats/members'].u1.displayName, 'أحمد');
    assert.equal(patch['groups/abc123/stats/members'].u2.todayCount, 10);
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
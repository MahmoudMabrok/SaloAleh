'use strict';

const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const {
  hijriMonthKeyFromCairoDate,
  buildMonthlyStatsFromRows,
  hashUid,
} = require('./rajab-monthly-utils');

describe('rajab monthly stats', () => {
  it('maps cairo iso dates to hijri month keys', () => {
    const key = hijriMonthKeyFromCairoDate('2026-12-13');
    assert.ok(key);
    assert.match(key, /^\d{4}-\d{2}$/);
  });

  it('aggregates daily completions per uid hash without names', () => {
    const rawUid = '550e8400-e29b-41d4-a716-446655440000';
    const uid = hashUid(rawUid);
    const rows = [
      {
        type: 'khatmaWird',
        periodKey: '2026-12-13',
        uid,
        name: 'Tester',
        country: 'EG',
        at: 1,
      },
      {
        type: 'khatmaWird',
        periodKey: '2026-12-14',
        uid,
        name: 'Tester',
        country: 'EG',
        at: 2,
      },
    ];
    const monthly = buildMonthlyStatsFromRows(rows);
    assert.ok(monthly.size >= 1);
    const first = [...monthly.values()][0];
    assert.ok(first.users[uid]);
    assert.equal(first.users[uid].wirdCounts.khatmaWird, 2); // two distinct Cairo days
    assert.ok(!JSON.stringify(first).includes('Tester'));
  });
});
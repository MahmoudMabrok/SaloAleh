const assert = require('node:assert');
const test = require('node:test');
const {
  isRoundScoreMaskActive,
  nextRoundEndUtc,
} = require('./competition-window-utils');

test('Friday mask window boundaries (winter)', () => {
  const roundEnd = nextRoundEndUtc(new Date('2026-11-06T10:00:00Z'));
  assert.equal(roundEnd.toISOString(), '2026-11-06T15:00:00.000Z');
  assert.equal(isRoundScoreMaskActive(new Date('2026-11-06T02:59:00Z')), false);
  assert.equal(isRoundScoreMaskActive(new Date('2026-11-06T03:00:00Z')), true);
  assert.equal(isRoundScoreMaskActive(new Date('2026-11-06T14:59:00Z')), true);
  assert.equal(isRoundScoreMaskActive(new Date('2026-11-06T15:00:00Z')), false);
});

test('Friday mask window boundaries (summer DST)', () => {
  assert.equal(isRoundScoreMaskActive(new Date('2026-07-03T02:00:00Z')), true);
  assert.equal(isRoundScoreMaskActive(new Date('2026-07-03T14:00:00Z')), false);
});
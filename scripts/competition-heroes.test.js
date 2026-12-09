const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const {
  DAILY_PROGRESS_MIN_TODAY_SCORE,
  buildDailyCompetitionHeroes,
  buildRoundCompetitionHeroes,
} = require('./competition-heroes-utils');
const { ANONYMOUS_NAME } = require('./competition-heroes-utils');

function player(overrides) {
  return {
    uid: 'uid-a',
    totalCount: 0,
    todayCount: null,
    yesterdayTotalScore: 0,
    nickname: 'لاعب',
    countryCode: 'EG',
    scoreMasked: false,
    updatedAt: 0,
    ...overrides,
  };
}

describe('buildDailyCompetitionHeroes', () => {
  const dateKey = '2026-12-08';

  it('picks daily champion from dailyLeaderboard rank 1', () => {
    const heroes = buildDailyCompetitionHeroes({
      dateKey,
      dailyLeaderboard: {
        1: { uid: 'top', nickname: 'يونس', countryCode: 'EG', score: 5000, rank: 1 },
      },
      players: [],
      previousDayScoresByUid: {},
    });
    assert.equal(heroes.dayChampion.nickname, 'يونس');
    assert.equal(heroes.dayChampion.todayScore, 5000);
    assert.equal(heroes.dayChampion.labelAr, 'بطل اليوم');
  });

  it('respects scoreMasked on daily champion', () => {
    const heroes = buildDailyCompetitionHeroes({
      dateKey,
      dailyLeaderboard: {
        1: { uid: 'top', nickname: 'مخفي', countryCode: 'EG', score: 5000, scoreMasked: true },
      },
      players: [],
      previousDayScoresByUid: {},
    });
    assert.equal(heroes.dayChampion.scoreMasked, true);
    assert.equal(heroes.dayChampion.todayScore, undefined);
  });

  it('skips daily leaderboard when marked isFinal', () => {
    const heroes = buildDailyCompetitionHeroes({
      dateKey,
      dailyLeaderboard: { isFinal: true, 1: { uid: 'x', score: 99 } },
      players: [player({ uid: 'x', totalCount: 200, todayCount: 200 })],
      previousDayScoresByUid: { x: 50 },
    });
    assert.equal(heroes.dayChampion, undefined);
    assert.ok(heroes.biggestDailyProgress);
  });

  it('requires min today score for biggest daily progress', () => {
    const heroes = buildDailyCompetitionHeroes({
      dateKey,
      dailyLeaderboard: {},
      players: [player({ uid: 'low', totalCount: 50, todayCount: 50, yesterdayTotalScore: 0 })],
      previousDayScoresByUid: { low: 0 },
      minTodayScore: DAILY_PROGRESS_MIN_TODAY_SCORE,
    });
    assert.equal(heroes, null);
  });

  it('picks biggest progress vs previous day with tie-break by today score', () => {
    const heroes = buildDailyCompetitionHeroes({
      dateKey,
      dailyLeaderboard: {},
      players: [
        player({ uid: 'a', totalCount: 600, todayCount: 200, yesterdayTotalScore: 400, updatedAt: 1 }),
        player({ uid: 'b', totalCount: 650, todayCount: 250, yesterdayTotalScore: 400, updatedAt: 2 }),
      ],
      previousDayScoresByUid: { a: 100, b: 80 },
    });
    assert.equal(heroes.biggestDailyProgress.uid, 'b');
    assert.equal(heroes.biggestDailyProgress.progress, 170);
    assert.equal(heroes.biggestDailyProgress.previousDayScore, 80);
  });

  it('treats missing previous day as zero', () => {
    const heroes = buildDailyCompetitionHeroes({
      dateKey,
      dailyLeaderboard: {},
      players: [player({ uid: 'new', totalCount: 500, todayCount: 500 })],
      previousDayScoresByUid: {},
    });
    assert.equal(heroes.biggestDailyProgress.progress, 500);
  });

  it('ignores non-positive progress', () => {
    const heroes = buildDailyCompetitionHeroes({
      dateKey,
      dailyLeaderboard: { 1: { uid: 'top', nickname: 'x', score: 1000 } },
      players: [player({ uid: 'flat', totalCount: 200, todayCount: 200, yesterdayTotalScore: 200 })],
      previousDayScoresByUid: { flat: 200 },
    });
    assert.equal(heroes.biggestDailyProgress, undefined);
    assert.ok(heroes.dayChampion);
  });
});

describe('buildRoundCompetitionHeroes', () => {
  function roundPlayer(overrides) {
    return {
      uid: 'u1',
      score: 0,
      updatedAt: 0,
      nickname: 'n',
      countryCode: 'EG',
      scoreMasked: false,
      ...overrides,
    };
  }

  it('sets round champion to rank 1 without uid', () => {
    const heroes = buildRoundCompetitionHeroes({
      round: '2026-12-04',
      rankedPlayers: [
        roundPlayer({ uid: 'w', nickname: 'يونس', score: 94081 }),
        roundPlayer({ uid: 'l', nickname: 'other', score: 100 }),
      ],
      previousRoundScoresByUid: {},
      priorAchievementRoundsByUid: {},
    });
    assert.equal(heroes.roundChampion.name, 'يونس');
    assert.equal(heroes.roundChampion.roundTotal, 94081);
    assert.equal(heroes.roundChampion.uid, undefined);
  });

  it('picks biggest round progress only for returning players', () => {
    const heroes = buildRoundCompetitionHeroes({
      round: '2026-12-04',
      rankedPlayers: [
        roundPlayer({ uid: 'new', score: 50_000 }),
        roundPlayer({ uid: 'back', score: 10_000 }),
      ],
      previousRoundScoresByUid: { back: 2000 },
      priorAchievementRoundsByUid: { back: ['2026-11-27'] },
    });
    assert.equal(heroes.biggestRoundProgress.name, 'n');
    assert.equal(heroes.biggestRoundProgress.progress, 8000);
    assert.equal(heroes.newcomerHighlight.roundTotal, 50_000);
  });

  it('breaks progress ties by round total then updatedAt', () => {
    const heroes = buildRoundCompetitionHeroes({
      round: 'r',
      rankedPlayers: [
        roundPlayer({ uid: 'a', nickname: 'a', score: 500, updatedAt: 1 }),
        roundPlayer({ uid: 'b', nickname: 'b', score: 600, updatedAt: 2 }),
      ],
      previousRoundScoresByUid: { a: 100, b: 200 },
      priorAchievementRoundsByUid: { a: ['old'], b: ['old'] },
    });
    assert.equal(heroes.biggestRoundProgress.progress, 400);
    assert.equal(heroes.biggestRoundProgress.name, 'b');
  });

  it('omits newcomer when every player has prior achievements', () => {
    const heroes = buildRoundCompetitionHeroes({
      round: 'r',
      rankedPlayers: [roundPlayer({ uid: 'v', score: 100 })],
      previousRoundScoresByUid: { v: 50 },
      priorAchievementRoundsByUid: { v: ['2026-11-20'] },
    });
    assert.equal(heroes.newcomerHighlight, undefined);
  });

  it('uses anonymous name when nickname empty', () => {
    const heroes = buildRoundCompetitionHeroes({
      round: 'r',
      rankedPlayers: [roundPlayer({ uid: 'w', nickname: '', score: 10 })],
      previousRoundScoresByUid: {},
      priorAchievementRoundsByUid: {},
    });
    assert.equal(heroes.roundChampion.name, ANONYMOUS_NAME);
  });
});
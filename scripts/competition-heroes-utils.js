// Pure helpers for Mohamed Lovers competition "hero" highlights (daily + weekly).
// No firebase-admin — safe to unit-test with node:test.
const { computeTodayScore } = require('./leaderboard-utils');

const ANONYMOUS_NAME = 'مجهول';

function cleanName(nickname) {
  const name = typeof nickname === 'string' ? nickname.trim().slice(0, 20) : '';
  return name.length > 0 ? name : ANONYMOUS_NAME;
}

function cleanCountryCode(countryCode) {
  if (typeof countryCode !== 'string') return null;
  const code = countryCode.trim().toUpperCase();
  if (!/^[A-Z]{2,3}$/.test(code) || code === 'NA') return null;
  return code;
}

/** Minimum salawat today to qualify for «أكبر تقدّم اليوم» (noise filter). */
const DAILY_PROGRESS_MIN_TODAY_SCORE = 100;

const LABEL_DAY_CHAMPION = 'بطل اليوم';
const LABEL_BIGGEST_DAILY_PROGRESS = 'أكبر تقدّم اليوم';
const LABEL_ROUND_CHAMPION = 'بطل الأسبوع';
const LABEL_BIGGEST_ROUND_PROGRESS = 'أكبر تقدّم في الجولة';
const LABEL_NEWCOMER = 'وجه جديد';

function compareTieBreak(a, b, scoreKey = 'score') {
  const sa = a[scoreKey] || 0;
  const sb = b[scoreKey] || 0;
  if (sb !== sa) return sb - sa;
  const ua = a.updatedAt || 0;
  const ub = b.updatedAt || 0;
  if (ub !== ua) return ub - ua;
  return String(a.uid || '').localeCompare(String(b.uid || ''));
}

function dailyLeaderboardTopEntry(dailyLeaderboard) {
  if (!dailyLeaderboard || dailyLeaderboard.isFinal) return null;
  const entry = dailyLeaderboard['1'];
  if (!entry || !entry.uid) return null;
  return entry;
}

/**
 * Builds daily competition heroes for stats JSON.
 * `players`: { uid, totalCount, todayCount, yesterdayTotalScore, nickname, countryCode, scoreMasked, updatedAt }
 * `previousDayScoresByUid`: uid -> salawat on the previous Cairo day (scoreHistory); missing => 0.
 */
function buildDailyCompetitionHeroes({
  dateKey,
  dailyLeaderboard,
  players,
  previousDayScoresByUid = {},
  minTodayScore = DAILY_PROGRESS_MIN_TODAY_SCORE,
}) {
  const heroes = { date: dateKey };

  const top = dailyLeaderboardTopEntry(dailyLeaderboard);
  if (top) {
    heroes.dayChampion = {
      labelAr: LABEL_DAY_CHAMPION,
      uid: top.uid,
      nickname: typeof top.nickname === 'string' ? top.nickname.trim() : '',
      countryCode: typeof top.countryCode === 'string' ? top.countryCode : 'NA',
      todayScore: top.scoreMasked === true ? undefined : top.score || 0,
      ...(top.scoreMasked === true && { scoreMasked: true }),
    };
  }

  let bestProgress = null;
  for (const p of players || []) {
    if (!p || !p.uid) continue;
    const todayScore = computeTodayScore({
      total: p.totalCount,
      today: p.todayCount,
      yesterday: p.yesterdayTotalScore,
    });
    if (todayScore < minTodayScore) continue;
    const prev = typeof previousDayScoresByUid[p.uid] === 'number' ? previousDayScoresByUid[p.uid] : 0;
    const progress = todayScore - prev;
    if (progress <= 0) continue;
    const candidate = {
      uid: p.uid,
      nickname: typeof p.nickname === 'string' ? p.nickname.trim() : '',
      countryCode: typeof p.countryCode === 'string' ? p.countryCode : 'NA',
      scoreMasked: p.scoreMasked === true,
      todayScore,
      previousDayScore: prev,
      progress,
      updatedAt: p.updatedAt || 0,
    };
    if (
      !bestProgress
      || candidate.progress > bestProgress.progress
      || (candidate.progress === bestProgress.progress && compareTieBreak(candidate, bestProgress, 'todayScore') < 0)
    ) {
      bestProgress = candidate;
    }
  }

  if (bestProgress) {
    heroes.biggestDailyProgress = {
      labelAr: LABEL_BIGGEST_DAILY_PROGRESS,
      uid: bestProgress.uid,
      nickname: bestProgress.nickname,
      countryCode: bestProgress.countryCode,
      ...(bestProgress.scoreMasked
        ? { scoreMasked: true }
        : {
          todayScore: bestProgress.todayScore,
          previousDayScore: bestProgress.previousDayScore,
          progress: bestProgress.progress,
        }),
    };
  }

  if (!heroes.dayChampion && !heroes.biggestDailyProgress) return null;
  return heroes;
}

function publicRoundHeroEntry(player, fields) {
  const entry = {
    name: cleanName(player.nickname),
    ...(cleanCountryCode(player.countryCode) && { countryCode: cleanCountryCode(player.countryCode) }),
  };
  if (player.scoreMasked === true) {
    entry.scoreMasked = true;
  } else {
    Object.assign(entry, fields);
  }
  return entry;
}

/**
 * Weekly heroes for round-results (no uids).
 * `previousRoundScoresByUid`: uid -> total in the immediately previous round; omit uids not in that round.
 * `priorAchievementRoundsByUid`: uid -> string[] of round keys before `round` (for newcomer detection).
 */
function buildRoundCompetitionHeroes({
  round,
  rankedPlayers,
  previousRoundScoresByUid = {},
  priorAchievementRoundsByUid = {},
}) {
  if (!rankedPlayers || rankedPlayers.length === 0) return null;

  const ranked = rankedPlayers.slice();
  const winner = ranked[0];
  const heroes = {
    roundChampion: {
      labelAr: LABEL_ROUND_CHAMPION,
      ...publicRoundHeroEntry(winner, { roundTotal: winner.score }),
    },
  };

  let bestProgress = null;
  for (const p of ranked) {
    if (!p || !p.uid) continue;
    if (!Object.prototype.hasOwnProperty.call(previousRoundScoresByUid, p.uid)) continue;
    const prev = previousRoundScoresByUid[p.uid];
    if (typeof prev !== 'number') continue;
    const progress = p.score - prev;
    if (!Number.isFinite(progress) || progress <= 0) continue;
    const candidate = { ...p, previousRoundTotal: prev, progress };
    if (
      !bestProgress
      || candidate.progress > bestProgress.progress
      || (candidate.progress === bestProgress.progress && compareTieBreak(candidate, bestProgress) < 0)
    ) {
      bestProgress = candidate;
    }
  }
  if (bestProgress) {
    heroes.biggestRoundProgress = {
      labelAr: LABEL_BIGGEST_ROUND_PROGRESS,
      ...publicRoundHeroEntry(bestProgress, {
        roundTotal: bestProgress.score,
        previousRoundTotal: bestProgress.previousRoundTotal,
        progress: bestProgress.progress,
      }),
    };
  }

  let bestNewcomer = null;
  for (const p of ranked) {
    if (!p || !p.uid) continue;
    const prior = priorAchievementRoundsByUid[p.uid] || [];
    if (prior.length > 0) continue;
    if (!bestNewcomer || compareTieBreak(p, bestNewcomer) < 0) bestNewcomer = p;
  }
  if (bestNewcomer) {
    heroes.newcomerHighlight = {
      labelAr: LABEL_NEWCOMER,
      firstRound: true,
      ...publicRoundHeroEntry(bestNewcomer, { roundTotal: bestNewcomer.score }),
    };
  }

  heroes.round = round;
  return heroes;
}

function formatHeroScoreMasked(entry) {
  return entry && entry.scoreMasked ? 'مخفي' : null;
}

function renderDailyCompetitionHeroesMarkdown(heroes) {
  if (!heroes) return '';
  const lines = ['## أبطال اليوم', ''];
  if (heroes.dayChampion) {
    const h = heroes.dayChampion;
    const score = formatHeroScoreMasked(h) || (h.todayScore != null ? h.todayScore.toLocaleString('en-US') : '—');
    const name = (h.nickname && h.nickname.trim()) || ANONYMOUS_NAME;
    lines.push(`- **${h.labelAr}**: ${name} — ${score} صلاة اليوم`);
  }
  if (heroes.biggestDailyProgress) {
    const h = heroes.biggestDailyProgress;
    const name = (h.nickname && h.nickname.trim()) || ANONYMOUS_NAME;
    if (h.scoreMasked) {
      lines.push(`- **${h.labelAr}**: ${name} — مخفي`);
    } else {
      lines.push(
        `- **${h.labelAr}**: ${name} — +${h.progress.toLocaleString('en-US')} (${h.previousDayScore.toLocaleString('en-US')} → ${h.todayScore.toLocaleString('en-US')})`,
      );
    }
  }
  lines.push('');
  return lines.join('\n');
}

function renderRoundCompetitionHeroesMarkdown(heroes) {
  if (!heroes) return '';
  const lines = ['## أبطال الجولة', ''];
  if (heroes.roundChampion) {
    const h = heroes.roundChampion;
    const score = formatHeroScoreMasked(h) || (h.roundTotal != null ? h.roundTotal.toLocaleString('en-US') : '—');
    lines.push(`- **${h.labelAr}**: ${h.name} — ${score}`);
  }
  if (heroes.biggestRoundProgress) {
    const h = heroes.biggestRoundProgress;
    if (h.scoreMasked) {
      lines.push(`- **${h.labelAr}**: ${h.name} — مخفي`);
    } else {
      lines.push(
        `- **${h.labelAr}**: ${h.name} — +${h.progress.toLocaleString('en-US')} (${h.previousRoundTotal.toLocaleString('en-US')} → ${h.roundTotal.toLocaleString('en-US')})`,
      );
    }
  }
  if (heroes.newcomerHighlight) {
    const h = heroes.newcomerHighlight;
    const score = formatHeroScoreMasked(h) || (h.roundTotal != null ? h.roundTotal.toLocaleString('en-US') : '—');
    lines.push(`- **${h.labelAr}**: ${h.name} — ${score} (أول جولة)`);
  }
  lines.push('');
  return lines.join('\n');
}

function indexPlayerScoresByUid(players) {
  const map = {};
  for (const p of players || []) {
    if (p && p.uid && typeof p.score === 'number') map[p.uid] = p.score;
  }
  return map;
}

/** achievementValByUid: uid -> achievements object from RTDB (before this round is written). */
function priorAchievementRoundsByUid(achievementValByUid, closedRound) {
  const out = {};
  for (const [uid, node] of Object.entries(achievementValByUid || {})) {
    if (!node || typeof node !== 'object') {
      out[uid] = [];
      continue;
    }
    out[uid] = Object.keys(node).filter((k) => k !== closedRound && /^\d{4}-\d{2}-\d{2}$/.test(k));
  }
  return out;
}

module.exports = {
  ANONYMOUS_NAME,
  DAILY_PROGRESS_MIN_TODAY_SCORE,
  indexPlayerScoresByUid,
  priorAchievementRoundsByUid,
  LABEL_DAY_CHAMPION,
  LABEL_BIGGEST_DAILY_PROGRESS,
  LABEL_ROUND_CHAMPION,
  LABEL_BIGGEST_ROUND_PROGRESS,
  LABEL_NEWCOMER,
  buildDailyCompetitionHeroes,
  buildRoundCompetitionHeroes,
  renderDailyCompetitionHeroesMarkdown,
  renderRoundCompetitionHeroesMarkdown,
};
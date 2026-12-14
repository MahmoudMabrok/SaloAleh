// Reads live data from Firebase RTDB and writes stats.json to the repo root.
// Run daily via GitHub Actions (update-stats.yml) so landing.html always shows
// current numbers without any client-side Firebase credentials.
const admin = require('firebase-admin');
const { runCiScript } = require('./ci-script-lifecycle');
const { HARD_EXIT_MS } = require('./ci-script-timeouts');
const fs    = require('fs');
const path  = require('path');
const {
  mirrorYesterdayTotalScores,
  mirrorDailyBadgeClear,
  mirrorRoundStreakClear,
  mirrorDhikrAggregateAndClean,
  mirrorBaqiyatAggregateAndClean,
  mirrorIstighfarAggregateAndClean,
  mirrorAlBaqaraAggregateAndClean,
  mirrorQuranAggregateAndClean,
  mirrorHeroes,
} = require('./firestore-utils');
const { buildDailyCompetitionHeroes } = require('./competition-heroes-utils');
const { fetchPreviousDayScores } = require('./competition-heroes-load');
const {
  DHIKR_CHALLENGE_ROOT,
  BAQIYAT_CHALLENGE_ROOT,
  ISTIGHFAR_CHALLENGE_ROOT,
  ZABAD_CHALLENGE_ROOT,
  GHARS_CHALLENGE_ROOT,
  QURAN_CHALLENGE_ROOT,
  ALBAQARA_CHALLENGE_ROOT,
  ALF_HASANA_CHALLENGE_ROOT,
  KALIMAT_CHALLENGE_ROOT,
  HAWQALA_CHALLENGE_ROOT,
  readChallengeRankedUsers,
  awardChallengeMedals,
  cairoToday,
  buildDailyScoreSnapshots,
  roundDayNumber,
  ABNORMAL_DAILY_THRESHOLD,
  PACE_DAILY_INCREMENT,
  attachHeroesSupporterStatus,
} = require('./leaderboard-utils');

const serviceAccount = JSON.parse(process.env.FIREBASE_SERVICE_ACCOUNT);
const databaseURL    = process.env.FIREBASE_DATABASE_URL;

admin.initializeApp({ credential: admin.credential.cert(serviceAccount), databaseURL });

// Mirrors cairoRoundKey() in other scripts — returns the active round's key.
function cairoRoundKey() {
  const now  = new Date();
  const zone = 'Africa/Cairo';
  const weekdayStr = new Intl.DateTimeFormat('en-US', { timeZone: zone, weekday: 'short' }).format(now);
  const dayMap = { Sun: 0, Mon: 1, Tue: 2, Wed: 3, Thu: 4, Fri: 5, Sat: 6 };
  const jsDow  = dayMap[weekdayStr];
  const hourStr = new Intl.DateTimeFormat('en-US', { timeZone: zone, hour: 'numeric', hour12: false }).format(now);
  const cairoHour = parseInt(hourStr, 10);
  let daysToFriday = (5 - jsDow + 7) % 7;
  if (daysToFriday === 0 && cairoHour >= 19) daysToFriday = 7;
  const fridayDate = new Date(now.getTime() + daysToFriday * 86400000);
  return new Intl.DateTimeFormat('en-CA', {
    timeZone: zone, year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(fridayDate);
}

async function main() {
  const db       = admin.database();
  const roundKey = cairoRoundKey();
  console.log(`Active round: ${roundKey}`);

  const [allTimeTotalSnap, playersSnap, roundTotalSnap, leaderboardSnap, dailyLeaderboardSnap, inactivitySnap] = await Promise.all([
    db.ref('mohamed_lovers/allTimeTotal').get(),
    db.ref(`mohamed_lovers/${roundKey}/players`).get(),
    db.ref(`mohamed_lovers/${roundKey}/roundTotal`).get(),
    db.ref(`mohamed_lovers/${roundKey}/leaderboard`).get(),
    db.ref(`mohamed_lovers/${roundKey}/dailyLeaderboard`).get(),
    db.ref('mohamed_lovers/streakInactivity').get(),
  ]);

  const weekSalawat    = roundTotalSnap.val()    || 0;
  const allTimeSalawat = (allTimeTotalSnap.val() || 0) + weekSalawat;

  // Compute today's count by diffing against yesterday's file (same round only)
  const dateStr = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());
  const statsDir = path.join(__dirname, '..', 'stats');
  const yesterdayDate = new Date(Date.now() - 86400000);
  const yesterdayStr  = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(yesterdayDate);
  let prevWeekSalawat = 0;
  try {
    const prev = JSON.parse(fs.readFileSync(path.join(statsDir, `${yesterdayStr}.json`), 'utf8'));
    if (prev.roundKey === roundKey) prevWeekSalawat = prev.weekSalawat || 0;
  } catch {}
  const todaySalawat = Math.max(0, weekSalawat - prevWeekSalawat);

  let activePlayers = 0;
  let topScore      = 0;
  const countries   = new Set();
  const yesterdayTotalScoreUpdates = {};
  const playerSnapshots = [];
  const streakCandidates = [];

  if (playersSnap.exists()) {
    playersSnap.forEach(child => {
      const data  = child.val();
      const score = data?.totalCount || 0;
      activePlayers++;
      if (score > topScore) topScore = score;
      if (data?.countryCode) countries.add(data.countryCode);
      if (child.key) {
        yesterdayTotalScoreUpdates[
          `mohamed_lovers/${roundKey}/players/${child.key}/yesterdayTotalScore`
        ] = score;
        playerSnapshots.push({
          uid: child.key,
          totalCount: score,
          // Read BEFORE the yesterdayTotalScore update above is applied — still yesterday's value,
          // so the todayCount fallback (totalCount - yesterdayTotalScore) stays correct.
          todayCount: typeof data?.todayCount === 'number' ? data.todayCount : null,
          yesterdayTotalScore: data?.yesterdayTotalScore || 0,
          countryCode: typeof data?.countryCode === 'string' ? data.countryCode : 'NA',
          nickname: typeof data?.nickname === 'string' ? data.nickname : '',
          scoreMasked: data?.scoreMasked === true,
          updatedAt: data?.updatedAt || 0,
        });
        const streak = typeof data?.roundStreak === 'number' && data.roundStreak > 0 ? data.roundStreak : 0;
        if (streak > 0) {
          streakCandidates.push({
            uid: child.key,
            nickname: typeof data?.nickname === 'string' ? data.nickname : '',
            score: score,
            roundStreak: streak,
            countryCode: typeof data?.countryCode === 'string' ? data.countryCode : 'NA',
          });
        }
      }
    });
  }

  const leaderboard = [];
  if (leaderboardSnap.exists()) {
    const lb = leaderboardSnap.val();
    for (let i = 1; i <= 10; i++) {
      const entry = lb[String(i)];
      if (entry) leaderboard.push(entry);
    }
  }

  // Top 10 players by current roundStreak (highest first; score as tiebreaker).
  // Includes their round total (score) so the landing page can show both.
  streakCandidates.sort((a, b) => b.roundStreak - a.roundStreak || b.score - a.score);
  const topStreaks = streakCandidates.slice(0, 10).map((p, i) => ({
    rank: i + 1,
    ...p,
  }));

  const dailyLbVal = dailyLeaderboardSnap.exists() ? dailyLeaderboardSnap.val() : null;
  let competitionHeroes = null;
  try {
    const uids = playerSnapshots.map((p) => p.uid).filter(Boolean);
    const previousDayScoresByUid = await fetchPreviousDayScores(db, uids, yesterdayStr);
    competitionHeroes = buildDailyCompetitionHeroes({
      dateKey: dateStr,
      dailyLeaderboard: dailyLbVal,
      players: playerSnapshots,
      previousDayScoresByUid,
    });
  } catch (err) {
    console.warn('[competition-heroes] daily heroes skipped:', err.message);
  }

  const stats = {
    allTimeSalawat,
    weekSalawat,
    todaySalawat,
    activePlayers,
    countriesCount: countries.size,
    countries: [...countries].sort(),
    topScore,
    roundKey,
    leaderboard,
    topStreaks,
    updatedAt: new Date().toISOString(),
  };
  if (competitionHeroes) stats.competitionHeroes = competitionHeroes;

  if (Object.keys(yesterdayTotalScoreUpdates).length > 0) {
    await db.ref('/').update(yesterdayTotalScoreUpdates);
    console.log(`Updated yesterdayTotalScore for ${Object.keys(yesterdayTotalScoreUpdates).length} player(s).`);
    // Phase 1: mirror to Firestore
    await mirrorYesterdayTotalScores(admin.firestore(), roundKey, yesterdayTotalScoreUpdates);
  }

  // Per-user daily close: append a score-history snapshot for each active player, flag anyone who
  // exceeded the abnormal daily threshold for admin review, flag anyone whose cumulative round
  // total outran the day-of-round pace ceiling (day N * 35k) into users/{uid}/paceFlags/{dateKey},
  // and reset todayCount so the next Cairo day starts fresh (the daily leaderboard ranks on the
  // client-pushed todayCount).
  const roundDay = roundDayNumber(roundKey, dateStr);
  const { scoreHistoryUpdates, abnormalUpdates, todayCountResets, paceFlagUpdates, strictModeFlags } =
    buildDailyScoreSnapshots({ players: playerSnapshots, dateKey: dateStr, roundKey, roundDay });
  const dailyCloseUpdates = { ...scoreHistoryUpdates, ...abnormalUpdates, ...todayCountResets, ...paceFlagUpdates };
  if (Object.keys(dailyCloseUpdates).length > 0) {
    await db.ref('/').update(dailyCloseUpdates);
    console.log(
      `Daily close: ${Object.keys(scoreHistoryUpdates).length} history snapshot(s), ` +
      `${Object.keys(abnormalUpdates).length} abnormal user(s) (> ${ABNORMAL_DAILY_THRESHOLD}/day), ` +
      `${Object.keys(paceFlagUpdates).length} pace flag(s) (> day ${roundDay} × ${PACE_DAILY_INCREMENT} = ${roundDay * PACE_DAILY_INCREMENT}), ` +
      `${Object.keys(todayCountResets).length} todayCount reset(s).`
    );
  }

  // Strict mode (anti-cheat quarantine): anyone caught by the abnormal or pace checks is put
  // under strict mode — the client switches to online-only, prefs-free counting and shows a
  // cheating alarm. Auto-lifts after STRICT_MODE_CLEAN_DAYS_TO_CLEAR consecutive clean days
  // (a day with no new abnormal/pace flag). `since` keeps the earliest flag time on re-flags.
  // Stored at mohamed_lovers/strictMode/{uid} (server-owned; clients read their own entry only).
  const STRICT_MODE_CLEAN_DAYS_TO_CLEAR = 7;
  const strictModeSnap = await db.ref('mohamed_lovers/strictMode').get();
  const strictModeState = strictModeSnap.val() || {};
  const strictModeUpdates = {};
  for (const [uid, flag] of Object.entries(strictModeFlags)) {
    const prev = strictModeState[uid];
    strictModeUpdates[`mohamed_lovers/strictMode/${uid}`] = {
      since: prev?.since || Date.now(),
      reason: flag.reason,
      dateKey: flag.dateKey,
      cleanDays: 0,
    };
  }
  for (const [uid, prev] of Object.entries(strictModeState)) {
    if (strictModeFlags[uid]) continue;
    const cleanDays = (prev?.cleanDays || 0) + 1;
    if (cleanDays >= STRICT_MODE_CLEAN_DAYS_TO_CLEAR) {
      strictModeUpdates[`mohamed_lovers/strictMode/${uid}`] = null;
      console.log(`Strict mode lifted for ${uid} after ${cleanDays} clean days.`);
    } else {
      strictModeUpdates[`mohamed_lovers/strictMode/${uid}/cleanDays`] = cleanDays;
    }
  }
  if (Object.keys(strictModeUpdates).length > 0) {
    await db.ref('/').update(strictModeUpdates);
    console.log(`Strict mode: ${Object.keys(strictModeFlags).length} flagged, ${Object.keys(strictModeState).length} under quarantine.`);
  }

  // Clear dailyBadge for all players (midnight reset)
  const badgeUpdates = {};
  if (playersSnap.exists()) {
    playersSnap.forEach((child) => {
      if (child.val().dailyBadge) {
        badgeUpdates[`mohamed_lovers/${roundKey}/players/${child.key}/dailyBadge`] = null;
      }
    });
  }
  // Also clear from leaderboard entries
  if (leaderboardSnap.exists()) {
    leaderboardSnap.forEach((child) => {
      if (child.val().dailyBadge) {
        badgeUpdates[`mohamed_lovers/${roundKey}/leaderboard/${child.key}/dailyBadge`] = null;
      }
    });
  }
  if (Object.keys(badgeUpdates).length > 0) {
    await db.ref('/').update(badgeUpdates);
    console.log(`Cleared ${Object.keys(badgeUpdates).length} dailyBadge fields`);
    // Phase 1: mirror to Firestore
    const badgePlayerUids = [];
    const badgeLbKeys = [];
    if (playersSnap.exists()) {
      playersSnap.forEach((child) => {
        if (child.val().dailyBadge && child.key) badgePlayerUids.push(child.key);
      });
    }
    if (leaderboardSnap.exists()) {
      leaderboardSnap.forEach((child) => {
        if (child.val().dailyBadge && child.key) badgeLbKeys.push(child.key);
      });
    }
    await mirrorDailyBadgeClear(admin.firestore(), roundKey, badgePlayerUids, badgeLbKeys);
  }

  // Break the round-streak badge after 3 consecutive Cairo days with no salawat.
  // Missing 1–2 days keeps the published flame (the client freeze window); the 3rd
  // inactive day clears it. Consecutive inactivity is stored off the round player
  // node so a Friday rollover cannot reset the counter.
  const STREAK_RESET_AFTER_INACTIVE_DAYS = 3;
  const inactivity = inactivitySnap.val() || {};
  const streakUpdates = {};
  const inactivityUpdates = {};
  const brokenStreakUids = new Set();
  if (playersSnap.exists()) {
    playersSnap.forEach((child) => {
      const data = child.val();
      if (!child.key) return;
      const streak = data?.roundStreak || 0;
      const prevScore = data?.yesterdayTotalScore || 0;
      const curScore = data?.totalCount || 0;
      const inactiveToday = curScore <= prevScore;
      const prevInactive = inactivity[child.key]?.consecutiveInactiveDays || 0;
      const nextInactive = inactiveToday ? prevInactive + 1 : 0;
      if (streak > 0 || prevInactive > 0) {
        if (nextInactive !== prevInactive) {
          inactivityUpdates[`mohamed_lovers/streakInactivity/${child.key}/consecutiveInactiveDays`] = nextInactive;
          inactivityUpdates[`mohamed_lovers/streakInactivity/${child.key}/lastChecked`] = dateStr;
        }
      }
      if (streak > 0 && nextInactive >= STREAK_RESET_AFTER_INACTIVE_DAYS) {
        streakUpdates[`mohamed_lovers/${roundKey}/players/${child.key}/roundStreak`] = null;
        brokenStreakUids.add(child.key);
      }
    });
  }
  // Also clear from leaderboard entries (keyed by rank; match on uid).
  const brokenStreakLbKeys = [];
  if (leaderboardSnap.exists()) {
    leaderboardSnap.forEach((child) => {
      const entry = child.val();
      if (entry && entry.roundStreak && brokenStreakUids.has(entry.uid) && child.key) {
        streakUpdates[`mohamed_lovers/${roundKey}/leaderboard/${child.key}/roundStreak`] = null;
        brokenStreakLbKeys.push(child.key);
      }
    });
  }
  if (Object.keys(streakUpdates).length > 0 || Object.keys(inactivityUpdates).length > 0) {
    await db.ref('/').update({ ...inactivityUpdates, ...streakUpdates });
    if (brokenStreakUids.size > 0) {
      console.log(`Broke ${brokenStreakUids.size} inactive round-streak(s) after ${STREAK_RESET_AFTER_INACTIVE_DAYS} missed days`);
      await mirrorRoundStreakClear(admin.firestore(), roundKey, [...brokenStreakUids], brokenStreakLbKeys);
    }
  }

  if (!fs.existsSync(statsDir)) fs.mkdirSync(statsDir);
  const outPath = path.join(statsDir, `${dateStr}.json`);
  const payload = JSON.stringify(stats, null, 2);
  fs.writeFileSync(outPath, payload);
  // Pointer the landing page fetches first: always yesterday-or-today fresh,
  // so the page never depends on guessing the Cairo date filename.
  fs.writeFileSync(path.join(statsDir, 'latest.json'), payload);
  console.log(`stats/${dateStr}.json written:`, stats);

  // Delete daily stats files older than 7 days.
  const KEEP_DAYS = 7;
  const cutoff = new Date();
  cutoff.setUTCDate(cutoff.getUTCDate() - KEEP_DAYS);
  const cutoffStr = cutoff.toISOString().slice(0, 10); // YYYY-MM-DD
  try {
    const files = fs.readdirSync(statsDir);
    let deleted = 0;
    for (const file of files) {
      if (!file.endsWith('.json')) continue;
      const fileDate = file.replace('.json', '');
      if (/^\d{4}-\d{2}-\d{2}$/.test(fileDate) && fileDate < cutoffStr) {
        fs.unlinkSync(path.join(statsDir, file));
        deleted++;
        console.log(`Deleted old stats file: ${file}`);
      }
    }
    if (deleted > 0) console.log(`Cleaned up ${deleted} stats file(s) older than ${KEEP_DAYS} days.`);
  } catch (e) {
    console.error('Failed to clean old stats files:', e.message);
  }

  await sendDailyTop3Notifications(db, dailyLeaderboardSnap);
  await sendDhikrChallengeRank1Notification(db);
  await sendBaqiyatChallengeRank1Notification(db);
  await sendIstighfarChallengeRank1Notification(db);
  await sendZabadChallengeRank1Notification(db);
  await sendGharsChallengeRank1Notification(db);
  await sendQuranChallengeRank1Notification(db);
  await sendAlfHasanaChallengeRank1Notification(db);
  await sendKalimatChallengeRank1Notification(db);
  await sendHawqalaChallengeRank1Notification(db);
  // Persist the day's champions BEFORE the per-challenge day nodes are deleted by
  // the aggregate-and-clean steps below (those remove 100_challenge/{today} etc).
  await persistHeroes(db, dailyLeaderboardSnap);
  // Award each challenge's daily podium medals (🥇/🥈/🥉 to the day's top-3) from the
  // live end-of-day counts, BEFORE the aggregate-and-clean steps delete the day nodes.
  await awardAllChallengeMedals(db);
  await aggregateAndCleanDhikrChallenge(db);
  await aggregateAndCleanBaqiyatChallenge(db);
  await aggregateAndCleanIstighfarChallenge(db);
  await aggregateAndCleanZabadChallenge(db);
  await aggregateAndCleanGharsChallenge(db);
  await aggregateAndCleanQuranChallenge(db);
  await aggregateAndCleanAlBaqaraChallenge(db);
  await aggregateAndCleanAlfHasanaChallenge(db);
  await aggregateAndCleanKalimatChallenge(db);
  await aggregateAndCleanHawqalaChallenge(db);
}

async function sendDailyTop3Notifications(db, dailyLeaderboardSnap) {
  if (!dailyLeaderboardSnap.exists()) {
    console.log('[daily-top3] no daily leaderboard data — skip');
    return;
  }
  const lb = dailyLeaderboardSnap.val();
  if (lb.isFinal) {
    console.log('[daily-top3] round is final — skip');
    return;
  }

  const medals = ['🥇', '🥈', '🥉'];
  const nameParts = [];
  for (let rank = 1; rank <= 3; rank++) {
    const entry = lb[String(rank)];
    if (!entry?.uid) break;
    const name = entry.nickname || entry.uid.slice(-6).toUpperCase();
    nameParts.push(`${medals[rank - 1]} ${name}`);
  }

  if (nameParts.length === 0) {
    console.log('[daily-top3] no entries — skip');
    return;
  }

  const title = 'أبطال اليوم 🌟';
  const body = `تهانينا للمتصدرين في الصلاة على النبي ﷺ اليوم: ${nameParts.join(' | ')}`;

  const msgId = await admin.messaging().send({
    topic: 'leaderboard_notifs',
    notification: { title, body },
    data: { title, body, notification_type: 'daily_top3' },
  });
  console.log(`[daily-top3] broadcast to topic "general" msgId=${msgId}`);
}

async function sendDhikrChallengeRank1Notification(db) {
  const today = cairoToday();

  console.log(`[dhikr-rank1] computing rank 1 winner from live 100_challenge/${today} counts`);
  const rankedUsers = await readChallengeRankedUsers(db, DHIKR_CHALLENGE_ROOT, today);
  const winner = rankedUsers[0];

  if (!winner || !winner.uid || !winner.count) {
    console.log('[dhikr-rank1] no eligible participant — skip');
    return;
  }

  const rank1Uid = winner.uid;
  const rank1Count = winner.count;
  const name = winner.nickname && winner.nickname.trim()
    ? winner.nickname.trim()
    : rank1Uid.slice(-6).toUpperCase();

  const title = 'بطل اليوم في تحدي أهل لا إله إلا الله 🏆';
  const body = `تهانينا لـ ${name} على التصدر في تحدي أهل لا إله إلا الله اليوم بـ ${rank1Count} ذكراً — جزاك الله خيراً!`;

  try {
    const msgId = await admin.messaging().send({
      topic: 'challenges',
      notification: { title, body },
      data: { title, body, notification_type: 'dhikr_challenge_rank1', notification_action: 'open_dhikr_challenge' },
    });
    console.log(`[dhikr-rank1] sent to topic "challenges" uid=${rank1Uid} name="${name}" count=${rank1Count} msgId=${msgId}`);
  } catch (e) {
    console.error(`[dhikr-rank1] send failed: ${e.message}`);
  }
}

async function sendBaqiyatChallengeRank1Notification(db) {
  const today = cairoToday();

  console.log(`[baqiyat-rank1] computing rank 1 winner from live baqiyat_saliha/${today} counts`);
  const rankedUsers = await readChallengeRankedUsers(db, BAQIYAT_CHALLENGE_ROOT, today);
  const winner = rankedUsers[0];

  if (!winner || !winner.uid || !winner.count) {
    console.log('[baqiyat-rank1] no eligible participant — skip');
    return;
  }

  const rank1Uid = winner.uid;
  const rank1Count = winner.count;
  const name = winner.nickname && winner.nickname.trim()
    ? winner.nickname.trim()
    : rank1Uid.slice(-6).toUpperCase();

  const title = 'بطل اليوم في تحدي الباقيات الصالحات 🏆';
  const body = `تهانينا لـ ${name} على التصدر في تحدي الباقيات الصالحات اليوم بـ ${rank1Count} دورة — جزاك الله خيراً!`;

  try {
    const msgId = await admin.messaging().send({
      topic: 'challenges',
      notification: { title, body },
      data: { title, body, notification_type: 'baqiyat_challenge_rank1', notification_action: 'open_baqiyat_challenge' },
    });
    console.log(`[baqiyat-rank1] sent to topic "challenges" uid=${rank1Uid} name="${name}" count=${rank1Count} msgId=${msgId}`);
  } catch (e) {
    console.error(`[baqiyat-rank1] send failed: ${e.message}`);
  }
}

async function sendIstighfarChallengeRank1Notification(db) {
  const today = cairoToday();

  console.log(`[istighfar-rank1] computing rank 1 winner from live istighfar_challenge/${today} counts`);
  const rankedUsers = await readChallengeRankedUsers(db, ISTIGHFAR_CHALLENGE_ROOT, today);
  const winner = rankedUsers[0];

  if (!winner || !winner.uid || !winner.count) {
    console.log('[istighfar-rank1] no eligible participant — skip');
    return;
  }

  const rank1Uid = winner.uid;
  const rank1Count = winner.count;
  const name = winner.nickname && winner.nickname.trim()
    ? winner.nickname.trim()
    : rank1Uid.slice(-6).toUpperCase();

  const title = 'بطل اليوم في تحدي واستغفروه 🏆';
  const body = `تهانينا لـ ${name} على التصدر في تحدي واستغفروه اليوم بـ ${rank1Count} مرة — غفر الله لك!`;

  try {
    const msgId = await admin.messaging().send({
      topic: 'challenges',
      notification: { title, body },
      data: { title, body, notification_type: 'istighfar_challenge_rank1', notification_action: 'open_istighfar_challenge' },
    });
    console.log(`[istighfar-rank1] sent to topic "challenges" uid=${rank1Uid} name="${name}" count=${rank1Count} msgId=${msgId}`);
  } catch (e) {
    console.error(`[istighfar-rank1] send failed: ${e.message}`);
  }
}

async function sendQuranChallengeRank1Notification(db) {
  const today = cairoToday();

  console.log(`[quran-rank1] computing rank 1 winner from live quran_challenge/${today} counts`);
  const rankedUsers = await readChallengeRankedUsers(db, QURAN_CHALLENGE_ROOT, today);
  const winner = rankedUsers[0];

  if (!winner || !winner.uid || !winner.count) {
    console.log('[quran-rank1] no eligible participant — skip');
    return;
  }

  const rank1Uid = winner.uid;
  const rank1Count = winner.count;
  const name = winner.nickname && winner.nickname.trim()
    ? winner.nickname.trim()
    : rank1Uid.slice(-6).toUpperCase();

  const title = 'بطل اليوم في تحدي القرآن الكريم 🏆';
  const body = `تهانينا لـ ${name} على التصدر في تحدي القرآن الكريم اليوم بـ ${rank1Count} صفحة — بارك الله فيك!`;

  try {
    const msgId = await admin.messaging().send({
      topic: 'challenges',
      notification: { title, body },
      data: { title, body, notification_type: 'quran_challenge_rank1', notification_action: 'open_quran_challenge' },
    });
    console.log(`[quran-rank1] sent to topic "challenges" uid=${rank1Uid} name="${name}" count=${rank1Count} msgId=${msgId}`);
  } catch (e) {
    console.error(`[quran-rank1] send failed: ${e.message}`);
  }
}

async function sendAlfHasanaChallengeRank1Notification(db) {
  const today = cairoToday();

  console.log(`[alf_hasana-rank1] computing rank 1 winner from live alf_hasana_challenge/${today} counts`);
  const rankedUsers = await readChallengeRankedUsers(db, ALF_HASANA_CHALLENGE_ROOT, today);
  const winner = rankedUsers[0];

  if (!winner || !winner.uid || !winner.count) {
    console.log('[alf_hasana-rank1] no eligible participant — skip');
    return;
  }

  const rank1Uid = winner.uid;
  const rank1Count = winner.count;
  const name = winner.nickname && winner.nickname.trim()
    ? winner.nickname.trim()
    : rank1Uid.slice(-6).toUpperCase();

  const title = 'بطل اليوم في تحدي ألف حسنة 🏆';
  const body = `تهانينا لـ ${name} على التصدر في تحدي ألف حسنة اليوم بـ ${rank1Count} تسبيحة — بارك الله فيك!`;

  try {
    const msgId = await admin.messaging().send({
      topic: 'challenges',
      notification: { title, body },
      data: { title, body, notification_type: 'alf_hasana_challenge_rank1', notification_action: 'open_alf_hasana_challenge' },
    });
    console.log(`[alf_hasana-rank1] sent to topic "challenges" uid=${rank1Uid} name="${name}" count=${rank1Count} msgId=${msgId}`);
  } catch (e) {
    console.error(`[alf_hasana-rank1] send failed: ${e.message}`);
  }
}

async function sendHawqalaChallengeRank1Notification(db) {
  const today = cairoToday();

  console.log(`[hawqala-rank1] computing rank 1 winner from live hawqala_challenge/${today} counts`);
  const rankedUsers = await readChallengeRankedUsers(db, HAWQALA_CHALLENGE_ROOT, today);
  const winner = rankedUsers[0];

  if (!winner || !winner.uid || !winner.count) {
    console.log('[hawqala-rank1] no eligible participant — skip');
    return;
  }

  const rank1Uid = winner.uid;
  const rank1Count = winner.count;
  const name = winner.nickname && winner.nickname.trim()
    ? winner.nickname.trim()
    : rank1Uid.slice(-6).toUpperCase();

  const title = 'بطل اليوم في تحدي كنوز الجنة 🏆';
  const body = `تهانينا لـ ${name} على التصدر في تحدي كنوز الجنة اليوم بـ ${rank1Count} مرة — بارك الله فيك!`;

  try {
    const msgId = await admin.messaging().send({
      topic: 'challenges',
      notification: { title, body },
      data: { title, body, notification_type: 'hawqala_challenge_rank1', notification_action: 'open_hawqala_challenge' },
    });
    console.log(`[hawqala-rank1] sent to topic "challenges" uid=${rank1Uid} name="${name}" count=${rank1Count} msgId=${msgId}`);
  } catch (e) {
    console.error(`[hawqala-rank1] send failed: ${e.message}`);
  }
}

async function sendKalimatChallengeRank1Notification(db) {
  const today = cairoToday();

  console.log(`[kalimat-rank1] computing rank 1 winner from live kalimat_challenge/${today} counts`);
  const rankedUsers = await readChallengeRankedUsers(db, KALIMAT_CHALLENGE_ROOT, today);
  const winner = rankedUsers[0];

  if (!winner || !winner.uid || !winner.count) {
    console.log('[kalimat-rank1] no eligible participant — skip');
    return;
  }

  const rank1Uid = winner.uid;
  const rank1Count = winner.count;
  const name = winner.nickname && winner.nickname.trim()
    ? winner.nickname.trim()
    : rank1Uid.slice(-6).toUpperCase();

  const title = 'بطل اليوم في تحدي الكلمات الأربع 🏆';
  const body = `تهانينا لـ ${name} على التصدر في تحدي الكلمات الأربع اليوم بـ ${rank1Count} تسبيحة — بارك الله فيك!`;

  try {
    const msgId = await admin.messaging().send({
      topic: 'challenges',
      notification: { title, body },
      data: { title, body, notification_type: 'kalimat_challenge_rank1', notification_action: 'open_kalimat_challenge' },
    });
    console.log(`[kalimat-rank1] sent to topic "challenges" uid=${rank1Uid} name="${name}" count=${rank1Count} msgId=${msgId}`);
  } catch (e) {
    console.error(`[kalimat-rank1] send failed: ${e.message}`);
  }
}

// Persists the day's top-3 champions across all active challenges to a single
// RTDB node (mohamed_lovers/heroes) that the app reads (read-only). Overwritten
// daily. Mirrored to Firestore per the Phase-1 dual-write convention.
async function sendZabadChallengeRank1Notification(db) {
  const today = cairoToday();

  console.log(`[zabad-rank1] computing rank 1 winner from live zabad_challenge/${today} counts`);
  const rankedUsers = await readChallengeRankedUsers(db, ZABAD_CHALLENGE_ROOT, today);
  const winner = rankedUsers[0];

  if (!winner || !winner.uid || !winner.count) {
    console.log('[zabad-rank1] no eligible participant — skip');
    return;
  }

  const rank1Uid = winner.uid;
  const rank1Count = winner.count;
  const name = winner.nickname && winner.nickname.trim()
    ? winner.nickname.trim()
    : rank1Uid.slice(-6).toUpperCase();

  const title = 'بطل اليوم في تحدي تسبيح المئة 🏆';
  const body = `تهانينا لـ ${name} على التصدر في تحدي تسبيح المئة اليوم بـ ${rank1Count} تسبيحة!`;

  try {
    const msgId = await admin.messaging().send({
      topic: 'challenges',
      notification: { title, body },
      data: { title, body, notification_type: 'zabad_challenge_rank1', notification_action: 'open_zabad_challenge' },
    });
    console.log(`[zabad-rank1] sent to topic "challenges" uid=${rank1Uid} name="${name}" count=${rank1Count} msgId=${msgId}`);
  } catch (e) {
    console.error(`[zabad-rank1] send failed: ${e.message}`);
  }
}

async function sendGharsChallengeRank1Notification(db) {
  const today = cairoToday();

  console.log(`[ghars-rank1] computing rank 1 winner from live ghars_challenge/${today} counts`);
  const rankedUsers = await readChallengeRankedUsers(db, GHARS_CHALLENGE_ROOT, today);
  const winner = rankedUsers[0];

  if (!winner || !winner.uid || !winner.count) {
    console.log('[ghars-rank1] no eligible participant — skip');
    return;
  }

  const rank1Uid = winner.uid;
  const rank1Count = winner.count;
  const name = winner.nickname && winner.nickname.trim()
    ? winner.nickname.trim()
    : rank1Uid.slice(-6).toUpperCase();

  const title = 'غارس اليوم في تحدي اغرس نخلة 🌴';
  const body = `تهانينا لـ ${name} على التصدر في تحدي اغرس نخلة اليوم بـ ${rank1Count} نخلة!`;

  try {
    const msgId = await admin.messaging().send({
      topic: 'challenges',
      notification: { title, body },
      data: { title, body, notification_type: 'ghars_challenge_rank1', notification_action: 'open_ghars_challenge' },
    });
    console.log(`[ghars-rank1] sent to topic "challenges" uid=${rank1Uid} name="${name}" count=${rank1Count} msgId=${msgId}`);
  } catch (e) {
    console.error(`[ghars-rank1] send failed: ${e.message}`);
  }
}

async function persistHeroes(db, dailyLeaderboardSnap) {
  const today = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());

  const heroName = (entry) => {
    const nk = typeof entry.nickname === 'string' ? entry.nickname.trim() : '';
    if (nk) return nk.slice(0, 20);
    const uid = typeof entry.uid === 'string' ? entry.uid : '';
    return uid ? uid.slice(-6).toUpperCase() : '';
  };

  // Salawat daily leaderboard is 1-indexed ("1".."10") and uses `score`.
  const salawat = [];
  if (dailyLeaderboardSnap.exists()) {
    const lb = dailyLeaderboardSnap.val() || {};
    if (!lb.isFinal) {
      for (let rank = 1; rank <= 3; rank++) {
        const entry = lb[String(rank)];
        if (!entry?.uid) break;
        salawat.push({
          rank,
          name: heroName(entry),
          count: entry.score || 0,
          countryCode: entry.countryCode || '',
          uid: entry.uid,
        });
      }
    }
  }

  // Daily count challenges: recompute the top-3 from the live per-user counts
  // (same source the winner notifications use) instead of the periodically-written
  // leaderboard node, so the persisted heroes reflect the final end-of-day counts.
  async function challengeTop3(rootPath) {
    const rankedUsers = await readChallengeRankedUsers(db, rootPath, today);
    return rankedUsers.slice(0, 3).map((user, i) => ({
      rank: i + 1,
      name: heroName(user),
      count: user.count || 0,
      countryCode: user.countryCode || '',
      uid: user.uid,
    }));
  }

  const [dhikr, baqiyat, istighfar, quran, zabad, ghars, albaqara, alfHasana, kalimat, hawqala] = await Promise.all([
    challengeTop3(DHIKR_CHALLENGE_ROOT),
    challengeTop3(BAQIYAT_CHALLENGE_ROOT),
    challengeTop3(ISTIGHFAR_CHALLENGE_ROOT),
    challengeTop3(QURAN_CHALLENGE_ROOT),
    challengeTop3(ZABAD_CHALLENGE_ROOT),
    challengeTop3(GHARS_CHALLENGE_ROOT),
    challengeTop3(ALBAQARA_CHALLENGE_ROOT),
    challengeTop3(ALF_HASANA_CHALLENGE_ROOT),
    challengeTop3(KALIMAT_CHALLENGE_ROOT),
    challengeTop3(HAWQALA_CHALLENGE_ROOT),
  ]);

  const heroes = {
    date: today,
    updatedAt: new Date().toISOString(),
    challenges: { salawat, dhikr, baqiyat, istighfar, quran, zabad, ghars, albaqara, alf_hasana: alfHasana, kalimat, hawqala },
  };

  await attachHeroesSupporterStatus(db, heroes);

  // RTDB is the source of truth; overwrite the whole node so stale entries from
  // yesterday never linger.
  await db.ref('mohamed_lovers/heroes').set(heroes);
  console.log(
    `[heroes] persisted for ${today}: salawat=${salawat.length} dhikr=${dhikr.length} baqiyat=${baqiyat.length} istighfar=${istighfar.length} quran=${quran.length} zabad=${zabad.length} ghars=${ghars.length} albaqara=${albaqara.length} alf_hasana=${alfHasana.length} kalimat=${kalimat.length} hawqala=${hawqala.length}`,
  );

  // Phase 1: mirror to Firestore.
  await mirrorHeroes(admin.firestore(), heroes);
}

// Awards daily podium medals for every count challenge. Each award is guarded and
// wrapped so one challenge's failure never blocks the others or the cleanup steps.
async function awardAllChallengeMedals(db) {
  const today = cairoToday();
  const roots = [
    DHIKR_CHALLENGE_ROOT,
    BAQIYAT_CHALLENGE_ROOT,
    ISTIGHFAR_CHALLENGE_ROOT,
    ZABAD_CHALLENGE_ROOT,
    GHARS_CHALLENGE_ROOT,
    QURAN_CHALLENGE_ROOT,
    ALBAQARA_CHALLENGE_ROOT,
    ALF_HASANA_CHALLENGE_ROOT,
    KALIMAT_CHALLENGE_ROOT,
    HAWQALA_CHALLENGE_ROOT,
  ];
  for (const root of roots) {
    try {
      await awardChallengeMedals(db, admin, root, today);
    } catch (e) {
      console.error(`[medals:${root}] award failed: ${e.message}`);
    }
  }
}

async function aggregateAndCleanDhikrChallenge(db) {
  const today = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());

  const [todayTotalSnap, globalTotalSnap] = await Promise.all([
    db.ref(`100_challenge/${today}/totalTodayDhikr`).get(),
    db.ref('100_challenge/totalDhkr').get(),
  ]);

  const todayTotal  = todayTotalSnap.val()  || 0;
  const globalTotal = globalTotalSnap.val() || 0;

  console.log(`[dhikr-aggregate] today=${today} todayTotal=${todayTotal} globalBefore=${globalTotal}`);

  if (todayTotal === 0) {
    console.log('[dhikr-aggregate] todayTotal is 0 — skip update and delete');
    return;
  }

  await db.ref('100_challenge/totalDhkr').set(globalTotal + todayTotal);
  console.log(`[dhikr-aggregate] totalDhkr updated: ${globalTotal} → ${globalTotal + todayTotal}`);

  await db.ref(`100_challenge/${today}`).remove();
  console.log(`[dhikr-aggregate] deleted 100_challenge/${today}`);

  // Phase 1: mirror to Firestore
  await mirrorDhikrAggregateAndClean(admin.firestore(), today, todayTotal, globalTotal + todayTotal);
}

async function aggregateAndCleanBaqiyatChallenge(db) {
  const today = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());

  const [todayTotalSnap, globalTotalSnap] = await Promise.all([
    db.ref(`baqiyat_saliha/${today}/totalTodayBaqiyat`).get(),
    db.ref('baqiyat_saliha/totalBaqiyat').get(),
  ]);

  const todayTotal = todayTotalSnap.val() || 0;
  const globalTotal = globalTotalSnap.val() || 0;

  console.log(`[baqiyat-aggregate] today=${today} todayTotal=${todayTotal} globalBefore=${globalTotal}`);

  if (todayTotal === 0) {
    console.log('[baqiyat-aggregate] todayTotal is 0 — skip update and delete');
    return;
  }

  await db.ref('baqiyat_saliha/totalBaqiyat').set(globalTotal + todayTotal);
  console.log(`[baqiyat-aggregate] totalBaqiyat updated: ${globalTotal} → ${globalTotal + todayTotal}`);

  await db.ref(`baqiyat_saliha/${today}`).remove();
  console.log(`[baqiyat-aggregate] deleted baqiyat_saliha/${today}`);

  // Phase 1: mirror to Firestore
  await mirrorBaqiyatAggregateAndClean(admin.firestore(), today, todayTotal, globalTotal + todayTotal);
}

async function aggregateAndCleanIstighfarChallenge(db) {
  const today = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());

  const [todayTotalSnap, globalTotalSnap] = await Promise.all([
    db.ref(`istighfar_challenge/${today}/totalTodayIstighfar`).get(),
    db.ref('istighfar_challenge/totalIstighfar').get(),
  ]);

  const todayTotal = todayTotalSnap.val() || 0;
  const globalTotal = globalTotalSnap.val() || 0;

  console.log(`[istighfar-aggregate] today=${today} todayTotal=${todayTotal} globalBefore=${globalTotal}`);

  if (todayTotal === 0) {
    console.log('[istighfar-aggregate] todayTotal is 0 — skip update and delete');
    return;
  }

  await db.ref('istighfar_challenge/totalIstighfar').set(globalTotal + todayTotal);
  console.log(`[istighfar-aggregate] totalIstighfar updated: ${globalTotal} → ${globalTotal + todayTotal}`);

  await db.ref(`istighfar_challenge/${today}`).remove();
  console.log(`[istighfar-aggregate] deleted istighfar_challenge/${today}`);

  // Phase 1: mirror to Firestore
  await mirrorIstighfarAggregateAndClean(admin.firestore(), today, todayTotal, globalTotal + todayTotal);
}

async function aggregateAndCleanAlBaqaraChallenge(db) {
  const today = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());

  const [todayTotalSnap, globalTotalSnap] = await Promise.all([
    db.ref(`albaqara_challenge/${today}/totalTodayAlBaqara`).get(),
    db.ref('albaqara_challenge/totalAlBaqara').get(),
  ]);

  const todayTotal = todayTotalSnap.val() || 0;
  const globalTotal = globalTotalSnap.val() || 0;

  console.log(`[albaqara-aggregate] today=${today} todayTotal=${todayTotal} globalBefore=${globalTotal}`);

  if (todayTotal === 0) {
    console.log('[albaqara-aggregate] todayTotal is 0 — skip update and delete');
    return;
  }

  await db.ref('albaqara_challenge/totalAlBaqara').set(globalTotal + todayTotal);
  console.log(`[albaqara-aggregate] totalAlBaqara updated: ${globalTotal} → ${globalTotal + todayTotal}`);

  await db.ref(`albaqara_challenge/${today}`).remove();
  console.log(`[albaqara-aggregate] deleted albaqara_challenge/${today}`);

  // Phase 1: mirror to Firestore
  await mirrorAlBaqaraAggregateAndClean(admin.firestore(), today, todayTotal, globalTotal + todayTotal);
}

async function aggregateAndCleanZabadChallenge(db) {
  const today = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());
  const [todaySnap, globalSnap] = await Promise.all([
    db.ref(`zabad_challenge/${today}/totalTodayZabad`).get(),
    db.ref('zabad_challenge/totalZabad').get(),
  ]);
  const todayTotal = todaySnap.val() || 0;
  const globalTotal = globalSnap.val() || 0;
  if (todayTotal === 0) return;
  await db.ref('zabad_challenge/totalZabad').set(globalTotal + todayTotal);
  await db.ref(`zabad_challenge/${today}`).remove();
  console.log(`[zabad-aggregate] totalZabad updated: ${globalTotal} → ${globalTotal + todayTotal}`);
}

async function aggregateAndCleanGharsChallenge(db) {
  const today = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());
  const [todaySnap, globalSnap] = await Promise.all([
    db.ref(`ghars_challenge/${today}/totalTodayGhars`).get(),
    db.ref('ghars_challenge/totalGhars').get(),
  ]);
  const todayTotal = todaySnap.val() || 0;
  const globalTotal = globalSnap.val() || 0;
  if (todayTotal === 0) return;
  await db.ref('ghars_challenge/totalGhars').set(globalTotal + todayTotal);
  await db.ref(`ghars_challenge/${today}`).remove();
  console.log(`[ghars-aggregate] totalGhars updated: ${globalTotal} → ${globalTotal + todayTotal}`);
}

async function aggregateAndCleanQuranChallenge(db) {
  const today = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());

  const [todayTotalSnap, globalTotalSnap] = await Promise.all([
    db.ref(`quran_challenge/${today}/totalTodayQuran`).get(),
    db.ref('quran_challenge/totalQuran').get(),
  ]);

  const todayTotal = todayTotalSnap.val() || 0;
  const globalTotal = globalTotalSnap.val() || 0;

  console.log(`[quran-aggregate] today=${today} todayTotal=${todayTotal} globalBefore=${globalTotal}`);

  if (todayTotal === 0) {
    console.log('[quran-aggregate] todayTotal is 0 — skip update and delete');
    return;
  }

  await db.ref('quran_challenge/totalQuran').set(globalTotal + todayTotal);
  console.log(`[quran-aggregate] totalQuran updated: ${globalTotal} → ${globalTotal + todayTotal}`);

  await db.ref(`quran_challenge/${today}`).remove();
  console.log(`[quran-aggregate] deleted quran_challenge/${today}`);

  // Phase 1: mirror to Firestore
  await mirrorQuranAggregateAndClean(admin.firestore(), today, todayTotal, globalTotal + todayTotal);
}

async function aggregateAndCleanAlfHasanaChallenge(db) {
  const today = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());

  const [todayTotalSnap, globalTotalSnap] = await Promise.all([
    db.ref(`alf_hasana_challenge/${today}/totalTodayAlfHasana`).get(),
    db.ref('alf_hasana_challenge/totalAlfHasana').get(),
  ]);

  const todayTotal = todayTotalSnap.val() || 0;
  const globalTotal = globalTotalSnap.val() || 0;

  console.log(`[alf_hasana-aggregate] today=${today} todayTotal=${todayTotal} globalBefore=${globalTotal}`);

  if (todayTotal === 0) {
    console.log('[alf_hasana-aggregate] todayTotal is 0 — skip update and delete');
    return;
  }

  await db.ref('alf_hasana_challenge/totalAlfHasana').set(globalTotal + todayTotal);
  console.log(`[alf_hasana-aggregate] totalAlfHasana updated: ${globalTotal} → ${globalTotal + todayTotal}`);

  await db.ref(`alf_hasana_challenge/${today}`).remove();
  console.log(`[alf_hasana-aggregate] deleted alf_hasana_challenge/${today}`);
}

async function aggregateAndCleanKalimatChallenge(db) {
  const today = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());

  const [todayTotalSnap, globalTotalSnap] = await Promise.all([
    db.ref(`kalimat_challenge/${today}/totalTodayKalimat`).get(),
    db.ref('kalimat_challenge/totalKalimat').get(),
  ]);

  const todayTotal = todayTotalSnap.val() || 0;
  const globalTotal = globalTotalSnap.val() || 0;

  console.log(`[kalimat-aggregate] today=${today} todayTotal=${todayTotal} globalBefore=${globalTotal}`);

  if (todayTotal === 0) {
    console.log('[kalimat-aggregate] todayTotal is 0 — skip update and delete');
    return;
  }

  await db.ref('kalimat_challenge/totalKalimat').set(globalTotal + todayTotal);
  console.log(`[kalimat-aggregate] totalKalimat updated: ${globalTotal} → ${globalTotal + todayTotal}`);

  await db.ref(`kalimat_challenge/${today}`).remove();
  console.log(`[kalimat-aggregate] deleted kalimat_challenge/${today}`);
}

async function aggregateAndCleanHawqalaChallenge(db) {
  const today = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo', year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());

  const [todayTotalSnap, globalTotalSnap] = await Promise.all([
    db.ref(`hawqala_challenge/${today}/totalTodayHawqala`).get(),
    db.ref('hawqala_challenge/totalHawqala').get(),
  ]);

  const todayTotal = todayTotalSnap.val() || 0;
  const globalTotal = globalTotalSnap.val() || 0;

  console.log(`[hawqala-aggregate] today=${today} todayTotal=${todayTotal} globalBefore=${globalTotal}`);

  if (todayTotal === 0) {
    console.log('[hawqala-aggregate] todayTotal is 0 — skip update and delete');
    return;
  }

  await db.ref('hawqala_challenge/totalHawqala').set(globalTotal + todayTotal);
  console.log(`[hawqala-aggregate] totalHawqala updated: ${globalTotal} → ${globalTotal + todayTotal}`);

  await db.ref(`hawqala_challenge/${today}`).remove();
  console.log(`[hawqala-aggregate] deleted hawqala_challenge/${today}`);
}

if (require.main === module) {
  runCiScript('generate-stats', main, {
    admin,
    db: () => admin.database(),
    hardExitMs: HARD_EXIT_MS['generate-stats'],
  });
}

// Runs once per week on Fridays after the 19:00 Cairo round close. Sums all past
// rounds (including the one that just closed) into allTimeTotal, then writes
// achievement records for every finisher so the app can surface them
// to users who missed the live isFinal event. Top-5 finishers also receive
// a unique winnerCode in their achievement record. Also closes out the round's
// leaderboard (final ranks) and seeds the brand-new round's leaderboard, so the
// whole round-boundary handoff happens from this single cron slot instead of a
// separate leaderboard-populate dispatch.
//
// Finally writes the public top-10 summary of the closed round to round-results/
// (see scripts/round-results-utils.js); the workflow commits that folder back to main.
const admin = require('firebase-admin');
const { runCiScript } = require('./ci-script-lifecycle');
const { HARD_EXIT_MS } = require('./ci-script-timeouts');
const { addDaysToDateKey, populateMohamedLoversRound } = require('./leaderboard-utils');
const { awardWeeklyGroupChampion } = require('./group-stats-utils');
const { MIRROR_ENABLED, mirrorAllTimeTotal, mirrorAchievements, mirrorUserAllTimeTotals } = require('./firestore-utils');
const {
  buildRoundResults,
  extractRoundPlayers,
  writeRoundResults,
  cairoIsoTimestamp,
} = require('./round-results-utils');
const { processLeagueRoundClose, buildPublicLeagueMovements } = require('./leagues-utils');
const { fetchLeaguesEnabled } = require('./leagues-remote-config');
const { loadWeeklyHeroesContext } = require('./competition-heroes-load');

const serviceAccount = JSON.parse(process.env.FIREBASE_SERVICE_ACCOUNT);
const databaseURL = process.env.FIREBASE_DATABASE_URL;

admin.initializeApp({ credential: admin.credential.cert(serviceAccount), databaseURL });

// Returns today's Cairo date — the round that just closed.
// Reliable only when called on Friday after 19:00 Cairo (matches this cron).
// Override by setting CLOSED_ROUND=YYYY-MM-DD env var or passing as first arg.
function closedRoundKey() {
  const override = process.env.CLOSED_ROUND || process.argv[2];
  if (override) {
    if (!/^\d{4}-\d{2}-\d{2}$/.test(override)) {
      console.error(`Invalid CLOSED_ROUND: "${override}" — expected YYYY-MM-DD`);
      process.exit(1);
    }
    return override;
  }
  return new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo',
    year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(new Date());
}

function generateWinnerCode() {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';
  let code = '';
  for (let i = 0; i < 8; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  return code;
}

async function main() {
  const closedRound = closedRoundKey();
  console.log(`Closed round: ${closedRound}`);

  const db = admin.database();
  const rootSnapshot = await db.ref('mohamed_lovers').get();

  if (!rootSnapshot.exists()) {
    console.log('No data found under mohamed_lovers.');
  } else {
    const playersSnap = await db.ref(`mohamed_lovers/${closedRound}/players`).get();
    const { players, roundTotal } = extractRoundPlayers(playersSnap.exists() ? playersSnap.val() : null);
    if (playersSnap.exists()) {
      console.log(`Closed round total: ${roundTotal}`);
    }

    const previousTotal = rootSnapshot.child('allTimeTotal').val() || 0;
    const allTimeTotal = previousTotal + roundTotal;
    await db.ref('mohamed_lovers/allTimeTotal').set(allTimeTotal);
    console.log(`allTimeTotal: ${previousTotal} + ${roundTotal} (closed round) = ${allTimeTotal}`);

    // Phase 1: mirror allTimeTotal to Firestore
    await mirrorAllTimeTotal(admin.firestore(), allTimeTotal);

    // Per-user all-time total: add this round's score to each player's lifetime total
    if (players.length > 0) {
      const userTotalWrites = {};
      for (const player of players) {
        const prevSnap = await db.ref(`mohamed_lovers/users/${player.uid}/allTimeTotal`).get();
        const prevTotal = (prevSnap.exists() && typeof prevSnap.val() === 'number') ? prevSnap.val() : 0;
        const newTotal = prevTotal + player.score;
        userTotalWrites[`mohamed_lovers/users/${player.uid}/allTimeTotal`] = newTotal;
      }
      await db.ref('/').update(userTotalWrites);
      console.log(`Updated allTimeTotal for ${Object.keys(userTotalWrites).length} users.`);

      // Phase 1: mirror per-user allTimeTotal to Firestore
      await mirrorUserAllTimeTotals(admin.firestore(), userTotalWrites);
    }

    if (!playersSnap.exists() || players.length === 0) {
      console.log(`No players found for ${closedRound} — no history/leaderboard written.`);
    } else {
      // Same tie-break as populateMohamedLoversRound's ranking, so achievement
      // rank always agrees with the final rank written to each player node.
      players.sort((a, b) => b.score - a.score || b.updatedAt - a.updatedAt);

      let weeklyHeroesContext = { previousRoundScoresByUid: {}, priorAchievementRoundsByUid: {} };
      try {
        weeklyHeroesContext = await loadWeeklyHeroesContext(
          db,
          closedRound,
          players.map((p) => p.uid),
        );
      } catch (err) {
        console.warn('[competition-heroes] weekly context skipped:', err.message);
      }

      const writes = {};
      // Podium medal increments, keyed by uid: gold (rank 1), silver (rank 2), bronze (rank 3).
      // Kept in a separate map from `writes` so the achievements Firestore mirror never
      // mistakes a medal path for an achievement entry.
      const medalWinners = [];
      players.forEach((player, i) => {
        const rank = i + 1;
        const winnerCode = rank <= 5 ? generateWinnerCode() : undefined;

        writes[`mohamed_lovers/users/${player.uid}/achievements/${closedRound}`] = {
          rank,
          score: player.score,
          date: closedRound,
          ...(winnerCode !== undefined && { winnerCode }),
        };
        console.log(`  History: uid=${player.uid} rank=${rank} score=${player.score}${winnerCode ? ` winnerCode=${winnerCode}` : ''}`);

        const medalType = rank === 1 ? 'gold' : rank === 2 ? 'silver' : rank === 3 ? 'bronze' : null;
        if (medalType) medalWinners.push({ uid: player.uid, medalType });
      });

      await db.ref('/').update(writes);
      console.log(`Wrote ${Object.keys(writes).length} achievement entries.`);

      // Phase 1: mirror achievements to Firestore
      await mirrorAchievements(admin.firestore(), writes);

      // Increment the podium winners' cumulative medal counts on their user node.
      // The leaderboard cron copies each winner's gold count into leaderboard entries.
      if (medalWinners.length > 0) {
        const medalWrites = {};
        for (const { uid, medalType } of medalWinners) {
          medalWrites[`mohamed_lovers/users/${uid}/medals/${medalType}`] =
            admin.database.ServerValue.increment(1);
        }
        await db.ref('/').update(medalWrites);
        console.log(`Incremented medals for ${medalWinners.length} podium winner(s).`);

        // Phase 1: mirror medal increments to Firestore (non-blocking).
        if (MIRROR_ENABLED) {
          try {
            const firestore = admin.firestore();
            const FieldValue = admin.firestore.FieldValue;
            const batch = firestore.batch();
            for (const { uid, medalType } of medalWinners) {
              batch.set(
                firestore.collection('mohamed_lovers_users').doc(uid),
                { medals: { [medalType]: FieldValue.increment(1) } },
                { merge: true },
              );
            }
            await batch.commit();
          } catch (err) {
            console.warn('Medal Firestore mirror failed (non-blocking):', err.message);
          }
        }
      }

      // Close the round: write final per-player ranks + leaderboard + dailyLeaderboard
      // (isFinal: true) via the same builder used for the periodic in-round runs.
      const finalRound = await populateMohamedLoversRound(db, admin, closedRound, true);
      console.log(`Round ${closedRound} closed.`);

      // Weekly friend-group champion (idempotent). Non-blocking.
      let groupChampion = null;
      try {
        groupChampion = await awardWeeklyGroupChampion(db, admin, closedRound);
      } catch (err) {
        console.warn('Group weekly champion failed (non-blocking):', err.message);
      }

      // Public top-10 summary for the poster. Never blocks the round close.
      try {
        const closedAt = cairoIsoTimestamp();
        let results = buildRoundResults({
          round: closedRound,
          players,
          roundTotal: finalRound?.roundTotal ?? roundTotal,
          playerCount: finalRound?.roundPlayerCount ?? players.length,
          closedAt,
          groupChampion,
          previousRoundScoresByUid: weeklyHeroesContext.previousRoundScoresByUid,
          priorAchievementRoundsByUid: weeklyHeroesContext.priorAchievementRoundsByUid,
        });
        const leaguesEnabled = await fetchLeaguesEnabled(admin);
        if (!leaguesEnabled) {
          console.log('leagues_enabled is off in Remote Config — skipping league JSON and round-results leagues block.');
        } else {
          const newRoundKey = addDaysToDateKey(closedRound, 7);
          const leagueResult = processLeagueRoundClose({
            closedRound,
            newRoundKey,
            players,
            closedAt,
          });
          if (leagueResult.skipped) {
            console.log(`League close skipped (already processed for ${closedRound}).`);
          } else {
            console.log(
              `League close written: promotions=${leagueResult.promotions.length} demotions=${leagueResult.demotions.length}`,
            );
            results = {
              ...results,
              leagues: buildPublicLeagueMovements(
                leagueResult.promotions,
                leagueResult.demotions,
                players,
              ),
            };
          }
        }
        const written = writeRoundResults(results);
        console.log(`Round results written: ${written.join(', ')}`);
      } catch (err) {
        console.warn('Writing round-results/leagues failed (non-blocking):', err.message);
      }
    }
  }

  // Seed the brand-new round's leaderboard/roundTotal/roundPlayerCount right away,
  // instead of leaving it for the next generic leaderboard-populate cron slot.
  const newRoundKey = addDaysToDateKey(closedRound, 7);
  console.log(`New round: ${newRoundKey}`);
  await populateMohamedLoversRound(db, admin, newRoundKey, false);
}

if (require.main === module) {
  runCiScript('aggregate-all-time', main, {
    admin,
    db: () => admin.database(),
    hardExitMs: HARD_EXIT_MS['aggregate-all-time'],
  });
}

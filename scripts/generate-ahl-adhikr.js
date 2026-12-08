// Builds the daily أهل الذكر snapshot (public/ahl-adhikr JSON) from Firebase RTDB.
//
// Data sources (mirroring scripts/populate-leaderboard.js):
//   * the 9 daily challenges — readChallengeRankedUsers() over today's day node
//     (same source the leaderboards rank from; each user's continuous streak is
//     written by their own client). Day nodes are deleted by generate-stats.js at
//     23:45 Cairo, so this must run before that. There is no cron schedule —
//     both workflows are dispatched manually (Actions minutes are limited).
//   * salawat — read exactly what the mohamed_lovers leaderboard shows: the
//     continuous day streak each client publishes to its own player node
//     (mohamed_lovers/{roundKey}/players/{uid}/roundStreak). No server-side
//     recomputation and no ledger — the snapshot and the leaderboard can never
//     disagree about a user's streak.
//
// Output: ahl-adhikr/latest.json (the only file the app fetches), written
// atomically
// (tmp + rename) and only after validateSnapshot passes — on any failure the last
// valid snapshot stays untouched. Same day + same data = same bytes (idempotent).
//
// After the streaks are computed, each exact milestone (7, 30, 90) produces
// one FCM message on topic "general" — the same all-users broadcast the other
// app-wide pushes use. Every subscriber receives it. The body names the people
// who just landed on that streak; those names are not the recipient list.
// A milestone with nobody new is skipped. The per-uid claim under
// ahl_adhikr_notifs/{date}/{days}/{uid} only remembers who was already named
// today, so a re-run does not broadcast those names again. The claim is
// removed if the send fails. --dry-run logs the messages and writes nothing.
//
// Usage:
//   node scripts/generate-ahl-adhikr.js [--dry-run] [--date YYYY-MM-DD]
//   Env: FIREBASE_SERVICE_ACCOUNT, FIREBASE_DATABASE_URL

const fs = require('fs');
const path = require('path');

const {
  CHALLENGE_KEYS,
  buildSnapshot,
  salawatStreaksFromPlayers,
  validateSnapshot,
  exactMilestoneHits,
  buildMilestoneMessages,
  milestoneNotifPath,
} = require('./ahl-adhikr-utils');
const {
  DHIKR_CHALLENGE_ROOT,
  BAQIYAT_CHALLENGE_ROOT,
  ISTIGHFAR_CHALLENGE_ROOT,
  ZABAD_CHALLENGE_ROOT,
  GHARS_CHALLENGE_ROOT,
  QURAN_CHALLENGE_ROOT,
  ALF_HASANA_CHALLENGE_ROOT,
  KALIMAT_CHALLENGE_ROOT,
  HAWQALA_CHALLENGE_ROOT,
  MOHAMED_LOVERS_ROOT,
  readChallengeRankedUsers,
  readMohamedLoversSupporterFlags,
  cairoToday,
} = require('./leaderboard-utils');

// Challenge key → RTDB root. albaqara has no app challenge screen today; the
// issue's canonical list is the 10 above.
const CHALLENGE_ROOTS = {
  dhikr: DHIKR_CHALLENGE_ROOT,
  baqiyat: BAQIYAT_CHALLENGE_ROOT,
  istighfar: ISTIGHFAR_CHALLENGE_ROOT,
  zabad: ZABAD_CHALLENGE_ROOT,
  quran: QURAN_CHALLENGE_ROOT,
  ghars: GHARS_CHALLENGE_ROOT,
  alf_hasana: ALF_HASANA_CHALLENGE_ROOT,
  kalimat: KALIMAT_CHALLENGE_ROOT,
  hawqala: HAWQALA_CHALLENGE_ROOT,
};

const OUTPUT_DIR = path.join(__dirname, '..', 'ahl-adhikr');

const RETRY_ATTEMPTS = 3;
const RETRY_BASE_DELAY_MS = 500;

// Transient RTDB failures (socket resets, 5xx) should not discard a whole day's snapshot.
// Retries with a linear backoff; a real outage still fails after the last attempt.
async function withRetry(label, fn, attempts = RETRY_ATTEMPTS, baseDelayMs = RETRY_BASE_DELAY_MS) {
  let lastError;
  for (let attempt = 1; attempt <= attempts; attempt++) {
    try {
      return await fn();
    } catch (error) {
      lastError = error;
      if (attempt < attempts) {
        const delay = baseDelayMs * attempt;
        console.warn(`[retry] ${label} failed (attempt ${attempt}/${attempts}): ${error.message}; retrying in ${delay}ms`);
        await new Promise(resolve => setTimeout(resolve, delay));
      }
    }
  }
  throw new Error(`${label} failed after ${attempts} attempts: ${lastError && lastError.message}`);
}

function parseArgs(argv) {
  const args = { dryRun: false, date: null };
  for (let i = 0; i < argv.length; i++) {
    if (argv[i] === '--dry-run') args.dryRun = true;
    else if (argv[i] === '--date') args.date = argv[++i];
    else if (argv[i] === '--help' || argv[i] === '-h') args.help = true;
  }
  if (args.date && !/^\d{4}-\d{2}-\d{2}$/.test(args.date)) {
    throw new Error(`Invalid --date: "${args.date}" — expected YYYY-MM-DD`);
  }
  return args;
}

// Round key of the round whose Friday close is on/after `dateStr` — the round the
// given Cairo day belongs to. Mirrors cairoRoundKey() in populate-leaderboard.js
// but anchored to an explicit date instead of now.
function roundKeyForDate(dateStr) {
  const [y, m, d] = dateStr.split('-').map(Number);
  const utc = Date.UTC(y, m - 1, d);
  // 1970-01-01 was a Thursday (JS weekday 4); Friday is weekday 5.
  const weekday = (Math.floor(utc / 86400000) + 4) % 7;
  const daysToFriday = (5 - weekday + 7) % 7;
  const friday = new Date(utc + daysToFriday * 86400000);
  return friday.toISOString().slice(0, 10);
}

// Reads today's ranked users (streak included) for each of the 9 challenges.
async function readChallengeStreaks(db, dateStr) {
  const result = {};
  for (const key of Object.keys(CHALLENGE_ROOTS)) {
    const ranked = await withRetry(
      `read challenge ${key}`,
      () => readChallengeRankedUsers(db, CHALLENGE_ROOTS[key], dateStr),
    );
    result[key] = ranked;
    const eligible = ranked.filter(u => u.streak >= 30).length;
    console.log(`[challenge:${key}] users=${ranked.length} streak>=30=${eligible}`);
  }
  return result;
}

// Salawat: reads the current round's players and takes the client-published
// continuous streak (roundStreak) — the same value populateMohamedLoversRound
// shows on the leaderboard. Returns a uid → streak map.
async function readSalawatStreaks(db, dateStr) {
  const roundKey = roundKeyForDate(dateStr);
  const playersSnap = await withRetry(
    'read salawat players',
    () => db.ref(`${MOHAMED_LOVERS_ROOT}/${roundKey}/players`).get(),
  );
  const players = playersSnap.exists() ? playersSnap.val() : null;
  const streaks = salawatStreaksFromPlayers(players);
  console.log(
    `[salawat] round=${roundKey} players=${players ? Object.keys(players).length : 0} withStreak=${Object.keys(streaks).length}`,
  );
  return streaks;
}

// Remember that this person was already named in today's broadcast for this
// milestone. This is not who receives the push — the push goes to topic
// "general". Returns false when a previous run today already named them.
async function claimCelebratedUser(db, dateStr, days, uid) {
  const ref = db.ref(milestoneNotifPath(dateStr, days, uid));
  const result = await ref.transaction(current => {
    if (current) return;
    return true;
  });
  return result.committed === true;
}

async function releaseCelebratedUsers(db, dateStr, days, uids) {
  if (!uids.length) return;
  const updates = {};
  for (const uid of uids) updates[milestoneNotifPath(dateStr, days, uid)] = null;
  await db.ref('/').update(updates);
}

// One broadcast per milestone, to every subscriber of topic "general".
// People already named today are left out of the text; if that empties the
// list, the milestone is skipped. A failed send forgets the names this
// attempt claimed so the next run can retry. Snapshot writing does not
// depend on this — a messaging failure is logged.
async function dispatchMilestoneNotifications(db, dateStr, hits, { dryRun, send }) {
  const planned = buildMilestoneMessages(hits);
  if (planned.length === 0) {
    console.log('[milestone] nobody at exactly 7, 30, or 90 — no notifications');
    return;
  }
  for (const plannedMessage of planned) {
    if (dryRun) {
      console.log(
        `[milestone ${plannedMessage.days}] dry-run: would broadcast ${plannedMessage.uids.length} name(s) to topic "${plannedMessage.topic}", omitted=${plannedMessage.omitted}`,
      );
      continue;
    }
    const claimed = [];
    for (const uid of plannedMessage.uids) {
      try {
        if (await claimCelebratedUser(db, dateStr, plannedMessage.days, uid)) claimed.push(uid);
      } catch (error) {
        console.error(`[milestone ${plannedMessage.days}] claim failed: ${error.message}`);
      }
    }
    if (claimed.length === 0) {
      console.log(`[milestone ${plannedMessage.days}] already sent today — skip`);
      continue;
    }
    const claimedSet = new Set(claimed);
    const people = (hits[plannedMessage.days] || []).filter(person => claimedSet.has(person.uid));
    const message = buildMilestoneMessages({ [plannedMessage.days]: people })[0];
    if (!message) continue;
    try {
      if (message.token || message.tokens) {
        throw new Error('milestone notifications are a broadcast to topic "general", not a per-device send');
      }
      const messageId = await send({
        topic: message.topic,
        notification: message.notification,
        data: message.data,
        // Distinct tag per milestone so the three tray notifications stay
        // separate, and a same-day retry replaces only that milestone.
        android: { notification: { tag: `ahl_adhikr_streak_${message.days}` } },
      });
      console.log(
        `[milestone ${message.days}] broadcast ${message.uids.length} name(s) to topic=${message.topic} msgId=${messageId}`,
      );
    } catch (error) {
      console.error(
        `[milestone ${message.days}] send failed: ${error.message} — releasing claims so a re-run can retry`,
      );
      try {
        await releaseCelebratedUsers(db, dateStr, message.days, message.uids);
      } catch (releaseError) {
        console.error(`[milestone ${message.days}] could not release claims: ${releaseError.message}`);
      }
    }
  }
}

// Atomic write: latest.json is staged in a sibling tmp dir and renamed into
// place only after validation, so a reader never sees a partial file. The app
// fetches only latest.json — the Cairo date it covers travels inside the file
// (`date` field), so no dated archive copies are written.
function writeSnapshotFiles(snapshot, outDir = OUTPUT_DIR) {
  const json = JSON.stringify(snapshot, null, 2);
  const stage = fs.mkdtempSync(path.join(path.dirname(outDir), '.ahl-adhikr-tmp-'));
  try {
    fs.writeFileSync(path.join(stage, 'latest.json'), json);
    fs.mkdirSync(outDir, { recursive: true });
    fs.renameSync(path.join(stage, 'latest.json'), path.join(outDir, 'latest.json'));
  } finally {
    fs.rmSync(stage, { recursive: true, force: true });
  }
  return json;
}

async function main() {
  const args = parseArgs(process.argv.slice(2));
  if (args.help) {
    console.log('Usage: node scripts/generate-ahl-adhikr.js [--dry-run] [--date YYYY-MM-DD]');
    process.exit(0);
  }

  const dateStr = args.date || cairoToday();
  console.log(`Ahl Adhikr snapshot for ${dateStr}${args.dryRun ? ' (dry-run)' : ''}`);

  const admin = require('firebase-admin'); // lazy, so tests can require this file
  admin.initializeApp({
    credential: admin.credential.cert(JSON.parse(process.env.FIREBASE_SERVICE_ACCOUNT)),
    databaseURL: process.env.FIREBASE_DATABASE_URL,
  });
  const db = admin.database();

  // Reads first — any failure here exits before a single file is touched.
  const challenges = await readChallengeStreaks(db, dateStr);
  const salawatStreaks = await readSalawatStreaks(db, dateStr);

  const allUids = new Set();
  for (const key of Object.keys(CHALLENGE_ROOTS)) {
    for (const user of challenges[key] || []) {
      if (user && typeof user.uid === 'string' && user.uid) allUids.add(user.uid);
    }
  }
  for (const uid of Object.keys(salawatStreaks || {})) {
    if (uid) allUids.add(uid);
  }
  const supporterByUid = await readMohamedLoversSupporterFlags(db, [...allUids]);

  const snapshot = buildSnapshot({ dateStr, challenges, salawatStreaks, supporterByUid });
  const counts = validateSnapshot(snapshot);

  const total = Object.values(counts)
    .map(m => m['30_days'])
    .reduce((a, b) => a + b, 0);
  console.log(`Validation ok — ${total} users at 30+ days across ${CHALLENGE_KEYS.length} challenges`);
  for (const key of CHALLENGE_KEYS) {
    const c = counts[key];
    console.log(`  ${key}: 30=${c['30_days']} 60=${c['60_days']} 90=${c['90_days']}`);
  }

  // Same in-memory streaks the snapshot just validated — not the range buckets.
  const hits = exactMilestoneHits({ challenges, salawatStreaks });
  await dispatchMilestoneNotifications(db, dateStr, hits, {
    dryRun: args.dryRun,
    send: payload => admin.messaging().send(payload),
  });

  if (args.dryRun) {
    console.log('Dry-run: not writing files or sending notifications.');
    console.log('--- SNAPSHOT BEGIN ---');
    console.log(JSON.stringify(snapshot, null, 2));
    console.log('--- SNAPSHOT END ---');
    // The RTDB connection would keep this process alive, and the workflow would
    // never finish. Same exit the real run uses after the snapshot is written.
    process.exit(0);
  }

  const json = writeSnapshotFiles(snapshot);
  console.log(`Wrote ahl-adhikr/latest.json (${json.length} bytes, covering ${dateStr})`);
  // The RTDB connection would keep this process alive forever — the workflow's
  // next steps and commit never run. Exit like generate-stats.js does.
  process.exit(0);
}

if (require.main === module) {
  main().catch(err => {
    console.error('FAILED — last valid snapshot left untouched:', err.message);
    process.exit(1);
  });
}

module.exports = { parseArgs, roundKeyForDate, writeSnapshotFiles, withRetry, OUTPUT_DIR };

// Mid-round league JSON refresh: place new players and update leagues/ standings.
// Dispatched manually (~every 3h) via .github/workflows/leagues-update.yml.
const admin = require('firebase-admin');
const { runCiScript } = require('./ci-script-lifecycle');
const { HARD_EXIT_MS } = require('./ci-script-timeouts');
const { extractRoundPlayers } = require('./round-results-utils');
const {
  writeLiveStandings,
  isLeagueStateUnseeded,
  loadState,
  readLatestClosedRoundKey,
  DEFAULT_LEAGUES_DIR,
} = require('./leagues-utils');
const { fetchLeaguesEnabled } = require('./leagues-remote-config');

const serviceAccount = JSON.parse(process.env.FIREBASE_SERVICE_ACCOUNT);
const databaseURL = process.env.FIREBASE_DATABASE_URL;
const explicitRoundKey = process.env.ROUND_KEY || '';

admin.initializeApp({ credential: admin.credential.cert(serviceAccount), databaseURL });

const ROUND_CLOSE_HOUR_CAIRO = 17;

function cairoRoundKey() {
  const now = new Date();
  const zone = 'Africa/Cairo';
  const weekdayStr = new Intl.DateTimeFormat('en-US', { timeZone: zone, weekday: 'short' }).format(now);
  const dayMap = { Sun: 0, Mon: 1, Tue: 2, Wed: 3, Thu: 4, Fri: 5, Sat: 6 };
  const jsDow = dayMap[weekdayStr];
  const hourStr = new Intl.DateTimeFormat('en-US', { timeZone: zone, hour: 'numeric', hour12: false }).format(now);
  const cairoHour = parseInt(hourStr, 10);
  let daysToFriday = (5 - jsDow + 7) % 7;
  if (daysToFriday === 0 && cairoHour >= ROUND_CLOSE_HOUR_CAIRO) daysToFriday = 7;
  const fridayDate = new Date(now.getTime() + daysToFriday * 86400000);
  return new Intl.DateTimeFormat('en-CA', {
    timeZone: zone,
    year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(fridayDate);
}

function isRoundFinal(roundKey) {
  const now = new Date();
  const zone = 'Africa/Cairo';
  const todayKey = new Intl.DateTimeFormat('en-CA', {
    timeZone: zone,
    year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(now);
  if (String(roundKey) > String(todayKey)) return false;
  if (String(roundKey) < String(todayKey)) return true;
  const hourStr = new Intl.DateTimeFormat('en-US', {
    timeZone: zone, hour: 'numeric', hour12: false,
  }).format(now);
  return parseInt(hourStr, 10) >= ROUND_CLOSE_HOUR_CAIRO;
}

async function main() {
  const roundKey = explicitRoundKey || cairoRoundKey();
  const isFinal = isRoundFinal(roundKey);
  console.log(`League update | roundKey: ${roundKey} | isFinal: ${isFinal}`);

  if (isFinal) {
    console.log('Round is final — mid-round league refresh skipped (Friday close handles leagues).');
    return;
  }

  const leaguesEnabled = await fetchLeaguesEnabled(admin);
  if (!leaguesEnabled) {
    console.log('leagues_enabled is off in Remote Config — skipping league JSON updates.');
    return;
  }

  const db = admin.database();
  const playersSnap = await db.ref(`mohamed_lovers/${roundKey}/players`).get();
  const { players } = extractRoundPlayers(playersSnap.exists() ? playersSnap.val() : null);

  let seedPlayers = null;
  let seedRoundKey = null;
  if (isLeagueStateUnseeded(loadState(DEFAULT_LEAGUES_DIR))) {
    seedRoundKey = readLatestClosedRoundKey();
    if (seedRoundKey) {
      const seedSnap = await db.ref(`mohamed_lovers/${seedRoundKey}/players`).get();
      ({ players: seedPlayers } = extractRoundPlayers(seedSnap.exists() ? seedSnap.val() : null));
    }
  }

  const leaguePaths = writeLiveStandings({
    roundKey,
    players,
    seedPlayers,
    seedRoundKey,
  });
  console.log(`League live standings: ${leaguePaths.length} file(s) updated.`);
}

runCiScript('leagues-update', main, {
  admin,
  db: () => admin.database(),
  hardExitMs: HARD_EXIT_MS['leagues-update'],
});
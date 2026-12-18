// Builds the أهل الفضل snapshot (ahl-alfadl/latest.json) from Firebase RTDB.
//
// Data sources (same trees update-referral-stats.js already reads):
//   * mohamed_lovers/referral_codes/{code} → referrer uid
//   * mohamed_lovers/users/{uid}/referrals/{referredUid}
//   * mohamed_lovers/users/{referredUid}/allTimeTotal  (referred salawat sum)
//   * mohamed_lovers/{roundKey}/players/{uid} nickname + countryCode (display)
//
// Output: ahl-alfadl/latest.json — GitHub Pages serves it for the app, same
// pattern as ahl-adhikr/latest.json. No new Firebase schema; no Deno endpoint.
//
// Usage:
//   node scripts/generate-ahl-alfadl.js [--dry-run] [--date YYYY-MM-DD]
//   Env: FIREBASE_SERVICE_ACCOUNT, FIREBASE_DATABASE_URL

const fs = require('fs');
const path = require('path');

const {
  cairoDateStr,
  buildSnapshot,
  validateSnapshot,
} = require('./ahl-alfadl-utils');
const { MOHAMED_LOVERS_ROOT, cairoToday } = require('./leaderboard-utils');
const { roundKeyForDate } = require('./generate-ahl-adhikr');

const OUTPUT_DIR = path.join(__dirname, '..', 'ahl-alfadl');

const RETRY_ATTEMPTS = 3;
const RETRY_BASE_DELAY_MS = 500;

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
        await new Promise((resolve) => setTimeout(resolve, delay));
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

function writeSnapshotFiles(snapshot, outDir = OUTPUT_DIR) {
  const json = JSON.stringify(snapshot, null, 2);
  const stage = fs.mkdtempSync(path.join(path.dirname(outDir), '.ahl-alfadl-tmp-'));
  try {
    fs.writeFileSync(path.join(stage, 'latest.json'), json);
    fs.mkdirSync(outDir, { recursive: true });
    fs.renameSync(path.join(stage, 'latest.json'), path.join(outDir, 'latest.json'));
  } finally {
    fs.rmSync(stage, { recursive: true, force: true });
  }
  return json;
}

let ciAdmin;

async function main() {
  const args = parseArgs(process.argv.slice(2));
  if (args.help) {
    console.log('Usage: node scripts/generate-ahl-alfadl.js [--dry-run] [--date YYYY-MM-DD]');
    return;
  }

  const dateStr = args.date || cairoToday() || cairoDateStr();
  console.log(`Ahl Al-Fadl snapshot for ${dateStr}${args.dryRun ? ' (dry-run)' : ''}`);

  ciAdmin = require('firebase-admin');
  ciAdmin.initializeApp({
    credential: ciAdmin.credential.cert(JSON.parse(process.env.FIREBASE_SERVICE_ACCOUNT)),
    databaseURL: process.env.FIREBASE_DATABASE_URL,
  });
  const db = ciAdmin.database();

  const codesSnap = await withRetry('read referral_codes', () => db.ref(`${MOHAMED_LOVERS_ROOT}/referral_codes`).get());
  const codeToUid = {};
  if (codesSnap.exists()) {
    codesSnap.forEach((child) => {
      const uid = child.val();
      if (typeof uid === 'string') codeToUid[child.key] = uid;
    });
  }
  console.log(`[codes] ${Object.keys(codeToUid).length}`);

  const usersSnap = await withRetry('read users', () => db.ref(`${MOHAMED_LOVERS_ROOT}/users`).get());
  const users = usersSnap.exists() ? usersSnap.val() : {};

  const roundKey = roundKeyForDate(dateStr);
  const playersSnap = await withRetry(
    'read players',
    () => db.ref(`${MOHAMED_LOVERS_ROOT}/${roundKey}/players`).get(),
  );
  const players = playersSnap.exists() ? playersSnap.val() : null;
  console.log(`[players] round=${roundKey} count=${players ? Object.keys(players).length : 0}`);

  const snapshot = buildSnapshot({ dateStr, codeToUid, users, players });
  const counts = validateSnapshot(snapshot);
  console.log(`Validation ok — ${counts.referrerCount} referrers`);

  if (args.dryRun) {
    console.log('Dry-run: not writing files.');
    console.log('--- SNAPSHOT BEGIN ---');
    console.log(JSON.stringify(snapshot, null, 2));
    console.log('--- SNAPSHOT END ---');
    return;
  }

  const json = writeSnapshotFiles(snapshot);
  console.log(`Wrote ahl-alfadl/latest.json (${json.length} bytes, covering ${dateStr})`);
}

if (require.main === module) {
  const { runCiScript } = require('./ci-script-lifecycle');
  const { HARD_EXIT_MS } = require('./ci-script-timeouts');
  runCiScript('generate-ahl-alfadl', main, {
    admin: () => ciAdmin,
    db: () => (ciAdmin?.apps?.length ? ciAdmin.database() : null),
    hardExitMs: HARD_EXIT_MS['generate-ahl-alfadl'],
  });
}

module.exports = { parseArgs, writeSnapshotFiles, withRetry, OUTPUT_DIR };

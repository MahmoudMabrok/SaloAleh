'use strict';

const fs = require('fs');
const path = require('path');
const admin = require('firebase-admin');
const { runCiScript } = require('./ci-script-lifecycle');
const { HARD_EXIT_MS } = require('./ci-script-timeouts');
const {
  RAJAB_FCM_TOPIC,
  RAJAB_NOTIF_TYPE,
  RAJAB_NOTIF_ACTION,
  cairoHourKey,
  cairoDateKey,
  flattenRajabCompletions,
  planRajabHourlyRun,
} = require('./rajab-hourly-utils');

const REPO_ROOT = path.join(__dirname, '..');
const RAJAB_DIR = path.join(REPO_ROOT, 'rajab');
const LATEST_PATH = path.join(RAJAB_DIR, 'latest.json');
const ANNOUNCED_PATH = path.join(RAJAB_DIR, 'announced.json');

const serviceAccountJson = process.env.FIREBASE_SERVICE_ACCOUNT;
const databaseURL = process.env.FIREBASE_DATABASE_URL;
const dryRun = process.argv.includes('--dry-run');
const skipFcm = process.env.RAJAB_SKIP_FCM === '1';

function readJsonFile(filePath, fallback) {
  try {
    return JSON.parse(fs.readFileSync(filePath, 'utf8'));
  } catch {
    return fallback;
  }
}

function writeJson(filePath, value) {
  fs.mkdirSync(path.dirname(filePath), { recursive: true });
  fs.writeFileSync(filePath, `${JSON.stringify(value, null, 2)}\n`, 'utf8');
}

async function fetchCompletionsTree(db) {
  const snap = await db.ref('rajab/completions').get();
  return snap.exists() ? snap.val() : null;
}

async function sendRajabFcm({ title, body, hourKey }) {
  const messageId = await admin.messaging().send({
    topic: RAJAB_FCM_TOPIC,
    notification: { title, body },
    data: {
      title,
      body,
      notification_type: RAJAB_NOTIF_TYPE,
      notification_action: RAJAB_NOTIF_ACTION,
    },
    android: { notification: { tag: `rajab_hourly_${hourKey}` } },
  });
  return messageId;
}

async function main() {
  const now = new Date();
  const hourKey = cairoHourKey(now);
  const cairoDate = cairoDateKey(now);

  if (!serviceAccountJson || !databaseURL) {
    throw new Error('FIREBASE_SERVICE_ACCOUNT and FIREBASE_DATABASE_URL are required');
  }

  if (!admin.apps.length) {
    admin.initializeApp({
      credential: admin.credential.cert(JSON.parse(serviceAccountJson)),
      databaseURL,
    });
  }
  const db = admin.database();

  const announcedState = readJsonFile(ANNOUNCED_PATH, {
    lastFcmHourKey: null,
    ledger: {},
    namesSentThisHour: [],
    namesSentHourKey: null,
  });

  let namesSentThisHour = Array.isArray(announcedState.namesSentThisHour)
    ? announcedState.namesSentThisHour
    : [];
  if (announcedState.namesSentHourKey !== hourKey) {
    namesSentThisHour = [];
  }

  const rows = flattenRajabCompletions(await fetchCompletionsTree(db));
  const plan = planRajabHourlyRun({
    lastFcmHourKey: announcedState.lastFcmHourKey || null,
    ledger: announcedState.ledger || {},
    namesSentThisHour,
    rows,
    hourKey,
    cairoDate,
  });

  const khatmaFinishers = rows
    .filter((r) => r.type === 'khatma')
    .map((r) => ({ name: r.name, country: r.country.toUpperCase() }))
    .slice(0, 50);

  const latest = {
    generatedAt: now.toISOString(),
    cairoDate,
    counts: plan.counts,
    khatmaFinishers,
  };

  console.log(
    `[rajab-hourly] hour=${hourKey} completions=${rows.length} sendFcm=${plan.sendFcm} reason=${plan.reason || 'ok'}`,
  );

  if (plan.sendFcm && !dryRun && !skipFcm) {
    const msgId = await sendRajabFcm({ title: plan.title, body: plan.body, hourKey });
    console.log(`[rajab-hourly] FCM topic=${RAJAB_FCM_TOPIC} msgId=${msgId}`);
  } else if (plan.sendFcm && (dryRun || skipFcm)) {
    console.log(`[rajab-hourly] skipped FCM dryRun=${dryRun} skipFcm=${skipFcm} body=${JSON.stringify(plan.body)}`);
  }

  const nextAnnounced = {
    lastFcmHourKey: plan.sendFcm ? plan.lastFcmHourKey : announcedState.lastFcmHourKey,
    ledger: plan.ledger,
    namesSentThisHour: plan.sendFcm ? plan.namesSentThisHour : namesSentThisHour,
    namesSentHourKey: hourKey,
    updatedAt: now.toISOString(),
  };

  if (!dryRun) {
    writeJson(LATEST_PATH, latest);
    writeJson(ANNOUNCED_PATH, nextAnnounced);
  }

  console.log(JSON.stringify({ latest, announced: nextAnnounced, plan: { sendFcm: plan.sendFcm, reason: plan.reason } }));
}

if (require.main === module) {
  runCiScript('rajab-hourly', main, {
    admin,
    db: () => (admin.apps.length ? admin.database() : null),
    hardExitMs: HARD_EXIT_MS['rajab-hourly'],
  });
}
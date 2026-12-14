// Polls Google Play until a pending production versionCode is on the production
// track and its versionName appears on the public store listing, then sends one
// FCM data broadcast and marks release-notify/pending.json as notified.
//
// State lives in the repo (release-notify/pending.json) so hourly runs are cheap
// no-ops without Firebase RTDB/Firestore. Deploy writes "pending" with [skip ci].

const fs = require('node:fs');
const path = require('node:path');
const {
  evaluatePlayStoreVersionGate,
  fetchPlayStoreListingHtml,
} = require('./play-store-listing-version');

const PENDING_PATH = path.join(__dirname, '..', 'release-notify', 'pending.json');
const PLAY_PACKAGE_ID = 'tools.mo3ta.salo';
const DEFAULT_PLAY_URL = `https://play.google.com/store/apps/details?id=${PLAY_PACKAGE_ID}`;
const FCM_TOPIC = 'general';
const LIVE_RELEASE_STATUSES = new Set(['completed', 'inProgress']);

const PUSH_TITLE = 'إصدار جديد من صلوا عليه 🌙';
const NOTIFICATION_TYPE = 'play_release_live';

function asVersionCode(value) {
  if (typeof value === 'number' && Number.isInteger(value) && value >= 0) return value;
  if (typeof value === 'string' && /^[0-9]+$/.test(value)) return Number(value);
  return null;
}

function defaultPlayUrl() {
  return (process.env.PLAY_STORE_URL || DEFAULT_PLAY_URL).trim();
}

function pendingPathFromEnv() {
  const override = (process.env.RELEASE_NOTIFY_PENDING_PATH || '').trim();
  return override || PENDING_PATH;
}

function readPendingState(filePath = PENDING_PATH) {
  const raw = fs.readFileSync(filePath, 'utf8');
  const parsed = JSON.parse(raw);
  const pending = parsed && parsed.pending;
  if (pending == null) return { file: parsed, pending: null };
  return { file: parsed, pending };
}

function writePendingState(file, pending, filePath = PENDING_PATH) {
  const next = { ...file, pending };
  fs.writeFileSync(filePath, `${JSON.stringify(next, null, 2)}\n`, 'utf8');
}

/**
 * True when versionCode appears on the production track in a completed or
 * in-progress (staged rollout) release.
 */
function isVersionLiveOnProductionTrack(productionTrack, versionCode) {
  const code = asVersionCode(versionCode);
  if (code == null) return false;
  const releases = productionTrack && Array.isArray(productionTrack.releases)
    ? productionTrack.releases
    : [];
  for (const release of releases) {
    if (!release || !LIVE_RELEASE_STATUSES.has(release.status)) continue;
    const versionCodes = Array.isArray(release.versionCodes) ? release.versionCodes : [];
    for (const value of versionCodes) {
      if (asVersionCode(value) === code) return true;
    }
  }
  return false;
}

/**
 * @param {object} params
 * @param {object} params.pending
 * @param {boolean} [params.isLive] legacy shortcut — treated as both track and store ready
 * @param {boolean} [params.isLiveOnTrack]
 * @param {{ ready: boolean, reason: string, storeVersion?: string|null }} [params.playStoreGate]
 */
function shouldSendPlayReleaseNotification({
  pending,
  isLive,
  isLiveOnTrack,
  playStoreGate,
  now = new Date(),
}) {
  if (!pending || pending.status === 'notified' || pending.notifiedAt) {
    return { action: 'skip', reason: 'already_notified' };
  }
  const versionCode = asVersionCode(pending.versionCode);
  if (versionCode == null) {
    return { action: 'skip', reason: 'invalid_version_code' };
  }
  const versionName = (pending.versionName || '').trim();
  const liveOnTrack = typeof isLiveOnTrack === 'boolean' ? isLiveOnTrack : Boolean(isLive);
  const storeReady =
    playStoreGate == null
      ? liveOnTrack && Boolean(isLive)
      : playStoreGate.ready;

  if (!liveOnTrack) {
    return { action: 'wait', reason: 'not_live_on_production_track', versionCode, versionName };
  }
  if (!storeReady) {
    const reason = playStoreGate?.reason || 'not_visible_on_play_store';
    return {
      action: 'wait',
      reason,
      versionCode,
      versionName,
      storeVersion: playStoreGate?.storeVersion ?? null,
    };
  }
  return {
    action: 'send',
    versionCode,
    versionName,
    playUrl: (pending.playUrl || defaultPlayUrl()).trim(),
    notifiedAt: now.toISOString(),
  };
}

function logPlayStoreWait(versionCode, versionName, gate) {
  const storePart = gate.storeVersion ? `store=${gate.storeVersion}` : 'store=unknown';
  console.log(
    `[release-notify] v${versionCode} (${versionName}) waiting on public Play listing — `
      + `${gate.reason} (${storePart}); pending kept for retry`,
  );
}

function buildFcmBody(versionName) {
  const base = 'حدّث التطبيق الآن من متجر Google Play';
  if (!versionName) return base;
  return `${base} (الإصدار ${versionName})`;
}

function buildFcmData({ versionCode, versionName, playUrl }) {
  return {
    title: PUSH_TITLE,
    body: buildFcmBody(versionName),
    notification_type: NOTIFICATION_TYPE,
    version_code: String(versionCode),
    ...(versionName ? { version_name: versionName } : {}),
    play_url: playUrl,
  };
}

function loadPlayVersionCode() {
  return require('./play-version-code');
}

function loadFirebaseAdmin() {
  return require('firebase-admin');
}

function loadPublishLatestVersion() {
  return require('./app-config-utils').publishLatestVersion;
}

async function fetchProductionTrack({ accessToken, packageName, fetchImpl }) {
  const { withPlayEdit } = loadPlayVersionCode();
  return withPlayEdit(
    accessToken,
    packageName,
    async ({ call, root, editId }) =>
      call(
        accessToken,
        'GET',
        `${root}/${encodeURIComponent(editId)}/tracks/production`,
      ),
    fetchImpl,
  );
}

async function sendPlayReleaseFcm(messaging, decision) {
  const data = buildFcmData(decision);
  const messageId = await messaging.send({
    topic: FCM_TOPIC,
    data,
    android: { priority: 'high' },
  });
  return { messageId, data };
}

async function runReleaseNotifyCheck(env = process.env, deps = {}) {
  const filePath = deps.pendingPath || PENDING_PATH;
  const readState = deps.readPendingState || (() => readPendingState(filePath));
  const writeState = deps.writePendingState || ((file, pending) => writePendingState(file, pending, filePath));
  const fetchTrack = deps.fetchProductionTrack || fetchProductionTrack;
  const sendFcm = deps.sendPlayReleaseFcm || sendPlayReleaseFcm;
  const publishLatest = deps.publishLatestVersion || loadPublishLatestVersion();

  const { file, pending } = readState();
  if (!pending) {
    console.log('[release-notify] no pending entry — exit');
    return { outcome: 'noop', reason: 'no_pending' };
  }

  const versionCode = asVersionCode(pending.versionCode);
  if (versionCode == null) {
    console.log('[release-notify] pending versionCode is invalid — exit');
    return { outcome: 'noop', reason: 'invalid_version_code' };
  }

  if (pending.status === 'notified' || pending.notifiedAt) {
    console.log(`[release-notify] v${versionCode} already notified at ${pending.notifiedAt} — exit`);
    return { outcome: 'noop', reason: 'already_notified', versionCode };
  }

  const versionName = (pending.versionName || '').trim();
  let isLiveOnTrack;
  if (deps.isVersionLiveOnProduction) {
    isLiveOnTrack = await deps.isVersionLiveOnProduction(versionCode);
  } else {
    const {
      getPlayAccessToken,
      loadServiceAccount,
      packageNameFromEnv,
    } = loadPlayVersionCode();
    const serviceAccount = loadServiceAccount(env.GOOGLE_PLAY_SERVICE_ACCOUNT_JSON);
    const packageName = packageNameFromEnv(env);
    const accessToken = await getPlayAccessToken(serviceAccount);
    const productionTrack = await fetchTrack({ accessToken, packageName, fetchImpl: deps.fetchImpl });
    isLiveOnTrack = isVersionLiveOnProductionTrack(productionTrack, versionCode);
  }

  if (!isLiveOnTrack) {
    console.log(
      `[release-notify] v${versionCode} (${versionName}) not on production track yet — pending kept for retry`,
    );
    return { outcome: 'waiting', versionCode, reason: 'not_live_on_production_track' };
  }

  let playStoreGate;
  if (deps.playStoreGate) {
    playStoreGate = await deps.playStoreGate({ pending, versionCode, versionName });
  } else {
    const fetchResult = deps.fetchPlayStoreListingHtml
      ? await deps.fetchPlayStoreListingHtml({ playUrl: pending.playUrl })
      : await fetchPlayStoreListingHtml({
          playUrl: pending.playUrl,
          fetchImpl: deps.fetchImpl,
        });
    if (!fetchResult.ok) {
      playStoreGate = { ready: false, reason: fetchResult.reason, storeVersion: null };
    } else {
      playStoreGate = evaluatePlayStoreVersionGate(versionName, fetchResult.html);
    }
  }

  const decision = shouldSendPlayReleaseNotification({
    pending,
    isLiveOnTrack,
    playStoreGate,
  });
  if (decision.action === 'wait') {
    logPlayStoreWait(versionCode, versionName, playStoreGate);
    return { outcome: 'waiting', versionCode, reason: decision.reason, storeVersion: decision.storeVersion };
  }
  if (decision.action === 'skip') {
    console.log(`[release-notify] skip (${decision.reason})`);
    return { outcome: 'noop', reason: decision.reason };
  }

  let messaging = deps.messaging;
  let admin;
  try {
    if (!messaging) {
      const serviceAccountJson = env.FIREBASE_SERVICE_ACCOUNT;
      const databaseURL = env.FIREBASE_DATABASE_URL;
      if (!serviceAccountJson || !databaseURL) {
        throw new Error('FIREBASE_SERVICE_ACCOUNT and FIREBASE_DATABASE_URL are required to send FCM');
      }
      admin = loadFirebaseAdmin();
      admin.initializeApp({
        credential: admin.credential.cert(JSON.parse(serviceAccountJson)),
        databaseURL,
      });
      messaging = admin.messaging();
    }

    const { messageId, data } = await sendFcm(messaging, decision);
    console.log(`[release-notify] sent play-release FCM topic=${FCM_TOPIC} msgId=${messageId} v${decision.versionCode}`);

    if (deps.database != null) {
      await publishLatest(deps.database, decision.versionName);
    } else if (admin) {
      await publishLatest(admin.database(), decision.versionName);
    }

    const updated = {
      ...pending,
      status: 'notified',
      notifiedAt: decision.notifiedAt,
      fcmMessageId: messageId,
      fcmTopic: FCM_TOPIC,
      pushTitle: data.title,
      pushBody: data.body,
    };
    writeState(file, updated);
    return { outcome: 'sent', versionCode: decision.versionCode, messageId };
  } finally {
    if (admin?.apps?.length) {
      const { shutdownFirebaseAdmin } = require('./ci-script-lifecycle');
      await shutdownFirebaseAdmin(admin, () => admin.database());
    }
  }
}

/** Called from deploy workflow after a successful production upload. */
function writeNewPendingRelease({
  versionCode,
  versionName,
  playUrl = defaultPlayUrl(),
  now = new Date(),
  filePath = PENDING_PATH,
}) {
  const code = asVersionCode(versionCode);
  if (code == null) {
    throw new Error(`Refusing to queue release notify with invalid versionCode: ${versionCode}`);
  }
  const name = (versionName || '').trim();
  if (!name) {
    throw new Error('Refusing to queue release notify with empty versionName');
  }
  const pending = {
    versionCode: code,
    versionName: name,
    playUrl: (playUrl || defaultPlayUrl()).trim(),
    status: 'pending',
    createdAt: now.toISOString(),
    notifiedAt: null,
  };
  const file = { pending: null };
  writePendingState(file, pending, filePath);
  return pending;
}

module.exports = {
  FCM_TOPIC,
  NOTIFICATION_TYPE,
  PUSH_TITLE,
  asVersionCode,
  buildFcmBody,
  buildFcmData,
  isVersionLiveOnProductionTrack,
  logPlayStoreWait,
  readPendingState,
  writePendingState,
  shouldSendPlayReleaseNotification,
  sendPlayReleaseFcm,
  fetchProductionTrack,
  runReleaseNotifyCheck,
  writeNewPendingRelease,
};

if (require.main === module) {
  const { runCiScript } = require('./ci-script-lifecycle');
  const { HARD_EXIT_MS } = require('./ci-script-timeouts');
  const mode = (process.env.RELEASE_NOTIFY_MODE || 'check').trim();
  if (mode === 'queue') {
    try {
      const pending = writeNewPendingRelease({
        versionCode: process.env.RELEASE_VERSION_CODE,
        versionName: process.env.RELEASE_VERSION_NAME,
        playUrl: process.env.RELEASE_PLAY_URL,
        filePath: pendingPathFromEnv(),
      });
      console.log(
        `[release-notify] queued v${pending.versionCode} (${pending.versionName}) status=pending`,
      );
      process.exit(0);
    } catch (error) {
      console.error(error.message);
      process.exit(1);
    }
  }
  runCiScript('release-notify-play-live', () => runReleaseNotifyCheck(), {
    hardExitMs: HARD_EXIT_MS['release-notify-play-live'],
  });
}
const admin = require('firebase-admin');
const { runCiScript } = require('./ci-script-lifecycle');
const { HARD_EXIT_MS } = require('./ci-script-timeouts');

const serviceAccountJson = process.env.FIREBASE_SERVICE_ACCOUNT;
const databaseURL = process.env.FIREBASE_DATABASE_URL;
const title = (process.env.FCM_TITLE || '').trim();
const body = (process.env.FCM_BODY || '').trim();
const topic = process.env.FCM_TOPIC || 'general';
const dryRun = process.env.FCM_DRY_RUN === 'true';
const notificationAction = (process.env.FCM_NOTIFICATION_ACTION || '').trim();

if (!title) throw new Error('FCM_TITLE is required');
if (!body) throw new Error('FCM_BODY is required');

function buildMessage() {
  const data = {
    title,
    body,
    notification_type: 'broadcast',
  };
  if (notificationAction) {
    data.notification_action = notificationAction;
  }
  return {
    topic,
    notification: { title, body },
    data,
  };
}

async function main() {
  const message = buildMessage();

  if (dryRun) {
    console.log(`[send-fcm-broadcast] DRY_RUN topic=${topic}`);
    console.log(JSON.stringify(message, null, 2));
    return;
  }

  if (!serviceAccountJson) throw new Error('FIREBASE_SERVICE_ACCOUNT is required');
  if (!databaseURL) throw new Error('FIREBASE_DATABASE_URL is required');

  admin.initializeApp({
    credential: admin.credential.cert(JSON.parse(serviceAccountJson)),
    databaseURL,
  });

  console.log(`[send-fcm-broadcast] sending topic=${topic} title=${JSON.stringify(title)}`);

  const messageId = await admin.messaging().send(message);

  console.log(`[send-fcm-broadcast] sent topic=${topic} messageId=${messageId}`);
}

runCiScript('send-fcm-broadcast', main, { admin, hardExitMs: HARD_EXIT_MS['send-fcm-broadcast'] });

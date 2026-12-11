const { describe, it, beforeEach, afterEach } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const {
  buildFcmData,
  isVersionLiveOnProductionTrack,
  readPendingState,
  shouldSendPlayReleaseNotification,
  writeNewPendingRelease,
  writePendingState,
  runReleaseNotifyCheck,
  NOTIFICATION_TYPE,
} = require('./release-notify-play-live');

function readyStoreGate(version = '5.1.2') {
  return { ready: true, reason: 'store_version_visible', storeVersion: version };
}

describe('isVersionLiveOnProductionTrack', () => {
  it('accepts completed and in-progress production releases', () => {
    const track = {
      track: 'production',
      releases: [
        { status: 'draft', versionCodes: [100] },
        { status: 'completed', versionCodes: ['125'] },
        { status: 'inProgress', versionCodes: [126] },
      ],
    };
    assert.equal(isVersionLiveOnProductionTrack(track, 125), true);
    assert.equal(isVersionLiveOnProductionTrack(track, 126), true);
    assert.equal(isVersionLiveOnProductionTrack(track, 100), false);
    assert.equal(isVersionLiveOnProductionTrack(track, 999), false);
  });

  it('ignores other tracks when only a production payload is passed', () => {
    assert.equal(
      isVersionLiveOnProductionTrack({ track: 'production', releases: [] }, 1),
      false,
    );
  });
});

describe('shouldSendPlayReleaseNotification', () => {
  const pending = {
    versionCode: 130,
    versionName: '4.1.0',
    playUrl: 'https://play.google.com/store/apps/details?id=tools.mo3ta.salo',
    status: 'pending',
  };

  it('waits when the version is not live on the production track', () => {
    const decision = shouldSendPlayReleaseNotification({
      pending,
      isLiveOnTrack: false,
      playStoreGate: { ready: false, reason: 'not_live_on_production_track' },
    });
    assert.equal(decision.action, 'wait');
    assert.equal(decision.reason, 'not_live_on_production_track');
  });

  it('waits when the track is live but the public store listing is not ready', () => {
    const decision = shouldSendPlayReleaseNotification({
      pending,
      isLiveOnTrack: true,
      playStoreGate: { ready: false, reason: 'store_version_older_than_expected', storeVersion: '4.0.0' },
    });
    assert.equal(decision.action, 'wait');
    assert.equal(decision.reason, 'store_version_older_than_expected');
  });

  it('sends only when the track and store gate are both ready', () => {
    const live = shouldSendPlayReleaseNotification({
      pending,
      isLiveOnTrack: true,
      playStoreGate: readyStoreGate(pending.versionName),
    });
    assert.equal(live.action, 'send');
    assert.equal(live.versionCode, 130);

    const done = shouldSendPlayReleaseNotification({
      pending: { ...pending, status: 'notified', notifiedAt: '2026-01-01T00:00:00.000Z' },
      isLiveOnTrack: true,
      playStoreGate: readyStoreGate(),
    });
    assert.equal(done.action, 'skip');
    assert.equal(done.reason, 'already_notified');
  });
});

describe('pending.json state', () => {
  let dir;

  beforeEach(() => {
    dir = fs.mkdtempSync(path.join(os.tmpdir(), 'release-notify-'));
  });

  afterEach(() => {
    fs.rmSync(dir, { recursive: true, force: true });
  });

  it('queues a pending release for the hourly workflow', () => {
    const filePath = path.join(dir, 'pending.json');
    const pending = writeNewPendingRelease({
      versionCode: 140,
      versionName: '4.2.0',
      filePath,
    });
    const { pending: loaded } = readPendingState(filePath);
    assert.equal(loaded.versionCode, 140);
    assert.equal(loaded.status, 'pending');
    assert.equal(pending.playUrl, loaded.playUrl);
  });

  it('transitions to notified after a successful send', async () => {
    const filePath = path.join(dir, 'pending.json');
    writeNewPendingRelease({ versionCode: 141, versionName: '4.2.1', filePath });

    const messaging = {
      send: async (message) => {
        assert.equal(message.topic, 'general');
        assert.equal(message.data.notification_type, NOTIFICATION_TYPE);
        assert.equal(message.data.version_code, '141');
        assert.ok(!message.notification);
        return 'projects/test/messages/abc';
      },
    };

    const result = await runReleaseNotifyCheck(
      {},
      {
        pendingPath: filePath,
        isVersionLiveOnProduction: async (code) => code === 141,
        playStoreGate: async () => readyStoreGate('4.2.1'),
        database: {},
        publishLatestVersion: async () => {},
        messaging,
      },
    );
    assert.equal(result.outcome, 'sent');
    const { pending } = readPendingState(filePath);
    assert.equal(pending.status, 'notified');
    assert.equal(pending.fcmMessageId, 'projects/test/messages/abc');
    assert.ok(pending.notifiedAt);
  });

  it('keeps pending when the store page is not ready yet', async () => {
    const filePath = path.join(dir, 'pending.json');
    writeNewPendingRelease({ versionCode: 143, versionName: '4.2.3', filePath });

    let fcmCalls = 0;
    let publishCalls = 0;
    const result = await runReleaseNotifyCheck(
      {},
      {
        pendingPath: filePath,
        isVersionLiveOnProduction: async () => true,
        playStoreGate: async () => ({
          ready: false,
          reason: 'store_version_older_than_expected',
          storeVersion: '4.2.2',
        }),
        messaging: {
          send: async () => {
            fcmCalls += 1;
            return 'x';
          },
        },
        publishLatestVersion: async () => {
          publishCalls += 1;
        },
      },
    );
    assert.equal(result.outcome, 'waiting');
    assert.equal(result.reason, 'store_version_older_than_expected');
    assert.equal(fcmCalls, 0);
    assert.equal(publishCalls, 0);
    const { pending } = readPendingState(filePath);
    assert.equal(pending.status, 'pending');
  });

  it('is idempotent on re-run after notify', async () => {
    const filePath = path.join(dir, 'pending.json');
    writeNewPendingRelease({ versionCode: 142, versionName: '4.2.2', filePath });
    const { file, pending } = readPendingState(filePath);
    writePendingState(
      file,
      {
        ...pending,
        status: 'notified',
        notifiedAt: '2026-01-02T00:00:00.000Z',
        fcmMessageId: 'msg-1',
      },
      filePath,
    );

    let sendCount = 0;
    const result = await runReleaseNotifyCheck(
      {},
      {
        pendingPath: filePath,
        isVersionLiveOnProduction: async () => {
          sendCount += 1;
          return true;
        },
        playStoreGate: async () => readyStoreGate('4.2.2'),
        messaging: { send: async () => { sendCount += 1; return 'x'; } },
      },
    );
    assert.equal(result.outcome, 'noop');
    assert.equal(sendCount, 0);
  });
});

describe('buildFcmData', () => {
  it('carries versionCode and play URL in the data payload', () => {
    const data = buildFcmData({
      versionCode: 150,
      versionName: '5.0.0',
      playUrl: 'https://play.google.com/store/apps/details?id=tools.mo3ta.salo',
    });
    assert.equal(data.version_code, '150');
    assert.equal(data.version_name, '5.0.0');
    assert.match(data.body, /5\.0\.0/);
    assert.equal(data.notification_type, NOTIFICATION_TYPE);
  });
});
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

  it('waits when the version is not live yet', () => {
    const decision = shouldSendPlayReleaseNotification({ pending, isLive: false });
    assert.equal(decision.action, 'wait');
  });

  it('sends once live and never after notified', () => {
    const live = shouldSendPlayReleaseNotification({ pending, isLive: true });
    assert.equal(live.action, 'send');
    assert.equal(live.versionCode, 130);

    const done = shouldSendPlayReleaseNotification({
      pending: { ...pending, status: 'notified', notifiedAt: '2026-01-01T00:00:00.000Z' },
      isLive: true,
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
        messaging,
      },
    );
    assert.equal(result.outcome, 'sent');
    const { pending } = readPendingState(filePath);
    assert.equal(pending.status, 'notified');
    assert.equal(pending.fcmMessageId, 'projects/test/messages/abc');
    assert.ok(pending.notifiedAt);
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
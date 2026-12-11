const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { spawnSync } = require('node:child_process');

const SCRIPT = path.join(__dirname, 'release-notify-play-live.js');

describe('release-notify-play-live queue CLI', () => {
  it('runs without firebase-admin installed (deploy queue step)', () => {
    const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'release-notify-queue-cli-'));
    try {
      const pendingPath = path.join(dir, 'pending.json');
      const result = spawnSync(
        process.execPath,
        [SCRIPT],
        {
          cwd: dir,
          env: {
            ...process.env,
            NODE_PATH: '',
            RELEASE_NOTIFY_MODE: 'queue',
            RELEASE_VERSION_CODE: '424242',
            RELEASE_VERSION_NAME: '9.9.9-queue-test',
            RELEASE_NOTIFY_PENDING_PATH: pendingPath,
          },
          encoding: 'utf8',
        },
      );
      assert.equal(result.status, 0, result.stderr || result.stdout);
      assert.match(result.stdout, /queued v424242/);
      const parsed = JSON.parse(fs.readFileSync(pendingPath, 'utf8'));
      assert.equal(parsed.pending.versionCode, 424242);
      assert.equal(parsed.pending.status, 'pending');
    } finally {
      fs.rmSync(dir, { recursive: true, force: true });
    }
  });
});
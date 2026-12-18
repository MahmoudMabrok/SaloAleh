'use strict';

const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('fs');
const path = require('path');
const os = require('os');
const {
  jobsMissingTimeout,
  scriptUsesFirebaseAdmin,
  scriptMissingProcessExit,
  runCiScriptCallsMissingHardExit,
  scriptLazyCiAdminBareAdminRefs,
} = require('./check-ci-scripts');

test('jobsMissingTimeout flags jobs without timeout-minutes', () => {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'wf-'));
  const wf = path.join(dir, 'sample.yml');
  fs.writeFileSync(
    wf,
    `name: Sample
jobs:
  ok:
    runs-on: ubuntu-latest
    timeout-minutes: 5
    steps: []
  bad:
    runs-on: ubuntu-latest
    steps: []
`,
    'utf8',
  );
  assert.deepEqual(jobsMissingTimeout(wf), ['bad']);
});

test('jobsMissingTimeout exempts jobs that only call a reusable workflow', () => {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'wf-'));
  const caller = path.join(dir, 'caller.yml');
  const callee = path.join(dir, 'callee.yml');
  fs.writeFileSync(
    caller,
    `name: Caller
jobs:
  send:
    uses: ./.github/workflows/callee.yml
    secrets: inherit
  bad:
    runs-on: ubuntu-latest
    steps: []
`,
    'utf8',
  );
  fs.writeFileSync(
    callee,
    `name: Callee
jobs:
  run:
    runs-on: ubuntu-latest
    timeout-minutes: 10
    steps: []
`,
    'utf8',
  );
  assert.deepEqual(jobsMissingTimeout(caller), ['bad']);
  assert.deepEqual(jobsMissingTimeout(callee), []);
});

test('scriptUsesFirebaseAdmin ignores allowlisted lazy-import libraries', () => {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'scr-'));
  const lib = path.join(dir, 'firestore-utils.js');
  fs.writeFileSync(lib, "const admin = require('firebase-admin');\n", 'utf8');
  assert.equal(scriptUsesFirebaseAdmin(lib), false);
});

test('runCiScriptCallsMissingHardExit flags calls without hardExitMs', () => {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'scr-'));
  const file = path.join(dir, 'cron.js');
  fs.writeFileSync(
    file,
    "const { runCiScript } = require('./ci-script-lifecycle');\nrunCiScript('foo', async () => {}, { admin: null });\n",
    'utf8',
  );
  assert.deepEqual(runCiScriptCallsMissingHardExit(file), ['foo']);
  fs.writeFileSync(
    file,
    "runCiScript('foo', async () => {}, { hardExitMs: 1 });\n",
    'utf8',
  );
  assert.deepEqual(runCiScriptCallsMissingHardExit(file), []);
});

test('scriptLazyCiAdminBareAdminRefs flags admin.credential without top-level admin', () => {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'scr-'));
  const file = path.join(dir, 'lazy.js');
  fs.writeFileSync(
    file,
    `let ciAdmin;
async function main() {
  ciAdmin = require('firebase-admin');
  ciAdmin.initializeApp({
    credential: admin.credential.cert({}),
  });
}
`,
    'utf8',
  );
  assert.equal(scriptLazyCiAdminBareAdminRefs(file).length, 1);
  fs.writeFileSync(
    file,
    `const admin = require('firebase-admin');
let ciAdmin;
ciAdmin = admin;
`,
    'utf8',
  );
  assert.deepEqual(scriptLazyCiAdminBareAdminRefs(file), []);
});

test('scriptMissingProcessExit detects absent exit', () => {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'scr-'));
  const file = path.join(dir, 'hang.js');
  fs.writeFileSync(file, "require('firebase-admin');\n", 'utf8');
  assert.equal(scriptMissingProcessExit(file), true);
  fs.appendFileSync(file, 'process.exit(0);\n');
  assert.equal(scriptMissingProcessExit(file), false);
});
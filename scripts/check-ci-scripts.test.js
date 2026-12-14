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

test('scriptUsesFirebaseAdmin ignores allowlisted lazy-import libraries', () => {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'scr-'));
  const lib = path.join(dir, 'firestore-utils.js');
  fs.writeFileSync(lib, "const admin = require('firebase-admin');\n", 'utf8');
  assert.equal(scriptUsesFirebaseAdmin(lib), false);
});

test('scriptMissingProcessExit detects absent exit', () => {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'scr-'));
  const file = path.join(dir, 'hang.js');
  fs.writeFileSync(file, "require('firebase-admin');\n", 'utf8');
  assert.equal(scriptMissingProcessExit(file), true);
  fs.appendFileSync(file, 'process.exit(0);\n');
  assert.equal(scriptMissingProcessExit(file), false);
});
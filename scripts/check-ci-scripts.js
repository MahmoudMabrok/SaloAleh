'use strict';

const fs = require('fs');
const path = require('path');

const REPO_ROOT = path.join(__dirname, '..');
const WORKFLOWS_DIR = path.join(REPO_ROOT, '.github', 'workflows');
const SCRIPTS_DIR = path.join(REPO_ROOT, 'scripts');

/** Libraries that require firebase-admin lazily; not CI entry points. */
const FIREBASE_ADMIN_LIB_ALLOWLIST = new Set(['firestore-utils.js']);

function listWorkflowFiles() {
  return fs.readdirSync(WORKFLOWS_DIR).filter((f) => f.endsWith('.yml') || f.endsWith('.yaml'));
}

function jobsMissingTimeout(workflowPath) {
  const text = fs.readFileSync(workflowPath, 'utf8');
  const lines = text.split('\n');
  const missing = [];
  let inJobs = false;
  let jobsIndent = -1;
  let currentJob = null;
  let jobIndent = -1;
  let jobHasTimeout = false;

  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    const trimmed = line.trimStart();
    const indent = line.length - trimmed.length;

    if (/^jobs:\s*$/.test(trimmed)) {
      inJobs = true;
      jobsIndent = indent;
      continue;
    }
    if (!inJobs) continue;

    if (indent <= jobsIndent && trimmed && !trimmed.startsWith('#')) {
      break;
    }

    const jobMatch = trimmed.match(/^([a-zA-Z0-9_-]+):\s*$/);
    if (jobMatch && indent === jobsIndent + 2) {
      if (currentJob && !jobHasTimeout) {
        missing.push(currentJob);
      }
      currentJob = jobMatch[1];
      jobIndent = indent;
      jobHasTimeout = false;
      continue;
    }

    if (currentJob && indent > jobIndent && /^timeout-minutes:/.test(trimmed)) {
      jobHasTimeout = true;
    }
  }
  if (currentJob && !jobHasTimeout) {
    missing.push(currentJob);
  }
  return missing;
}

function scriptUsesFirebaseAdmin(filePath) {
  const base = path.basename(filePath);
  if (FIREBASE_ADMIN_LIB_ALLOWLIST.has(base)) return false;
  if (base.endsWith('.test.js')) return false;
  const text = fs.readFileSync(filePath, 'utf8');
  return /require\s*\(\s*['"]firebase-admin['"]\s*\)/.test(text);
}

function scriptMissingProcessExit(filePath) {
  const text = fs.readFileSync(filePath, 'utf8');
  return !/process\.exit\s*\(/.test(text) && !/runCiScript\s*\(/.test(text);
}

function main() {
  const errors = [];

  for (const wf of listWorkflowFiles()) {
    const full = path.join(WORKFLOWS_DIR, wf);
    const missing = jobsMissingTimeout(full);
    for (const job of missing) {
      errors.push(`${wf}: job "${job}" is missing timeout-minutes`);
    }
  }

  for (const name of fs.readdirSync(SCRIPTS_DIR)) {
    if (!name.endsWith('.js') || name.endsWith('.test.js')) continue;
    const full = path.join(SCRIPTS_DIR, name);
    if (scriptUsesFirebaseAdmin(full) && scriptMissingProcessExit(full)) {
      errors.push(`scripts/${name}: uses firebase-admin but has no process.exit()`);
    }
  }

  if (errors.length) {
    console.error('[check-ci-scripts] FAILED:\n' + errors.map((e) => `  - ${e}`).join('\n'));
    process.exit(1);
  }
  console.log('[check-ci-scripts] OK');
  process.exit(0);
}

if (require.main === module) {
  main();
}

module.exports = {
  jobsMissingTimeout,
  scriptUsesFirebaseAdmin,
  scriptMissingProcessExit,
  FIREBASE_ADMIN_LIB_ALLOWLIST,
};
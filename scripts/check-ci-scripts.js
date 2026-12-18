'use strict';

const fs = require('fs');
const path = require('path');

const REPO_ROOT = path.join(__dirname, '..');
const WORKFLOWS_DIR = path.join(REPO_ROOT, '.github', 'workflows');
const SCRIPTS_DIR = path.join(REPO_ROOT, 'scripts');

/** Libraries that require firebase-admin lazily; not CI entry points. */
const FIREBASE_ADMIN_LIB_ALLOWLIST = new Set(['firestore-utils.js']);

/** Infrastructure files — not firebase cron entry points. */
const RUNCI_GUARD_SKIP = new Set([
  'check-ci-scripts.js',
  'ci-script-lifecycle.js',
  'ci-script-timeouts.js',
]);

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
  let jobIsReusableWorkflowCaller = false;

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
      if (currentJob && !jobHasTimeout && !jobIsReusableWorkflowCaller) {
        missing.push(currentJob);
      }
      currentJob = jobMatch[1];
      jobIndent = indent;
      jobHasTimeout = false;
      jobIsReusableWorkflowCaller = false;
      continue;
    }

    if (currentJob && indent > jobIndent && /^timeout-minutes:/.test(trimmed)) {
      jobHasTimeout = true;
    }
    if (currentJob && indent > jobIndent && /^uses:\s+\.\/\.github\/workflows\//.test(trimmed)) {
      jobIsReusableWorkflowCaller = true;
    }
  }
  if (currentJob && !jobHasTimeout && !jobIsReusableWorkflowCaller) {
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

/** Each runCiScript( options object must name hardExitMs. */
function runCiScriptCallsMissingHardExit(filePath) {
  const text = fs.readFileSync(filePath, 'utf8');
  if (!text.includes('runCiScript(')) return [];
  const missing = [];
  const parts = text.split('runCiScript(');
  for (let i = 1; i < parts.length; i++) {
    const rest = parts[i];
    const end = rest.indexOf(');');
    const chunk = end === -1 ? rest.slice(0, 1200) : rest.slice(0, end);
    if (!/hardExitMs\s*:/.test(chunk)) {
      const nameMatch = chunk.match(/^['"]([^'"]+)['"]/);
      missing.push(nameMatch ? nameMatch[1] : `call#${i}`);
    }
  }
  return missing;
}

/** armHardExitTimer used without an explicit millisecond budget. */
function armHardExitTimerMissingMs(filePath) {
  const text = fs.readFileSync(filePath, 'utf8');
  if (!text.includes('armHardExitTimer(')) return [];
  const bad = [];
  const re = /armHardExitTimer\s*\(\s*['"][^'"]+['"]\s*\)/g;
  let m;
  while ((m = re.exec(text)) !== null) bad.push(m[0]);
  return bad;
}

/** Lazy ciAdmin scripts must not reference bare `admin.*` (ReferenceError at runtime). */
function scriptLazyCiAdminBareAdminRefs(filePath) {
  const text = fs.readFileSync(filePath, 'utf8');
  const hasTopLevelAdmin =
    /(?:^|\n)\s*(?:const|let|var)\s+admin\s*=\s*require\s*\(\s*['"]firebase-admin['"]\s*\)/.test(text);
  const usesLazyCiAdmin =
    /\blet\s+ciAdmin\b/.test(text) ||
    /ciAdmin\s*=\s*require\s*\(\s*['"]firebase-admin['"]\s*\)/.test(text);
  if (!usesLazyCiAdmin || hasTopLevelAdmin) return [];

  const bad = [];
  const adminApiRe = /\badmin\.(credential|database|firestore|messaging|initializeApp|apps)\b/;
  const lines = text.split('\n');
  for (let i = 0; i < lines.length; i++) {
    if (adminApiRe.test(lines[i])) {
      bad.push(`line ${i + 1}: ${lines[i].trim()}`);
    }
  }
  return bad;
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
    if (!RUNCI_GUARD_SKIP.has(name)) {
      for (const call of runCiScriptCallsMissingHardExit(full)) {
        errors.push(`scripts/${name}: runCiScript("${call}") missing hardExitMs`);
      }
      for (const call of armHardExitTimerMissingMs(full)) {
        errors.push(`scripts/${name}: ${call} must pass hardExitMs (use HARD_EXIT_MS)`);
      }
    }
    for (const ref of scriptLazyCiAdminBareAdminRefs(full)) {
      errors.push(`scripts/${name}: lazy ciAdmin script uses undefined admin — ${ref}`);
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
  runCiScriptCallsMissingHardExit,
  armHardExitTimerMissingMs,
  scriptLazyCiAdminBareAdminRefs,
  FIREBASE_ADMIN_LIB_ALLOWLIST,
};
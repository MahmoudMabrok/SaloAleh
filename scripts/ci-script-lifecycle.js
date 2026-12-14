'use strict';

/** Hard ceiling so a firebase-admin / open-handle leak cannot hang CI for hours. */
const DEFAULT_HARD_EXIT_MS = 8 * 60 * 1000;

function armHardExitTimer(scriptName, ms = DEFAULT_HARD_EXIT_MS) {
  const timer = setTimeout(() => {
    console.error(
      `[${scriptName}] FATAL: exceeded ${Math.round(ms / 1000)}s hard safety limit — forcing exit`,
    );
    process.exit(1);
  }, ms);
  if (typeof timer.unref === 'function') timer.unref();
  return timer;
}

async function shutdownFirebaseAdmin(admin, dbOrGetter) {
  let db = dbOrGetter;
  if (typeof dbOrGetter === 'function') {
    try {
      db = dbOrGetter();
    } catch {
      db = null;
    }
  }
  if (db && typeof db.goOffline === 'function') {
    try {
      db.goOffline();
    } catch (err) {
      console.warn('[shutdown] db.goOffline:', err.message);
    }
  }
  if (admin?.apps?.length) {
    try {
      await admin.app().delete();
    } catch (err) {
      console.warn('[shutdown] admin.app().delete:', err.message);
    }
  }
}

/**
 * Run a CI script entry point: optional hard timeout, Firebase teardown, explicit exit.
 * Replace in-main process.exit(0) with return so this finally path runs.
 */
function runCiScript(scriptName, mainFn, { admin, db, hardExitMs } = {}) {
  if (hardExitMs == null || !Number.isFinite(hardExitMs) || hardExitMs <= 0) {
    throw new Error(`runCiScript("${scriptName}") requires a positive hardExitMs (see ci-script-timeouts.js)`);
  }
  const timer = armHardExitTimer(scriptName, hardExitMs);
  let exitCode = 0;
  Promise.resolve()
    .then(() => mainFn())
    .catch((err) => {
      console.error(`[${scriptName}] failed:`, err);
      exitCode = 1;
    })
    .finally(async () => {
      clearTimeout(timer);
      await shutdownFirebaseAdmin(admin, db);
      process.exit(exitCode);
    });
}

module.exports = {
  DEFAULT_HARD_EXIT_MS,
  armHardExitTimer,
  shutdownFirebaseAdmin,
  runCiScript,
};
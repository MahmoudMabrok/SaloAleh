'use strict';

/**
 * Hard safety exits for CI firebase scripts: (workflow job timeout-minutes − 2) minutes.
 * Keep in sync with .github/workflows/*.yml job timeout-minutes.
 *
 * Recent successful run maxima (GitHub Actions, Dec 2025 — wall clock, full job):
 * aggregate-all-time ~163s, update-stats ~57s, notify-users ~49s,
 * leaderboard-populate ~41s, update-referral-stats ~70s, leagues-update ~23s,
 * release-notify ~25s, process-event-journal ~22s.
 * Manual backfills / delete-inactive-users have no recent success under 2h in history.
 */
const MIN = 60 * 1000;

function jobMinus2Minutes(jobTimeoutMinutes) {
  return (jobTimeoutMinutes - 2) * MIN;
}

const HARD_EXIT_MS = {
  'aggregate-all-time': jobMinus2Minutes(45),
  'backfill-all-time-totals': jobMinus2Minutes(45),
  'backfill-medal-counts': jobMinus2Minutes(45),
  'clamp-flagged-players': jobMinus2Minutes(20),
  'delete-inactive-users': jobMinus2Minutes(30),
  'generate-ahl-adhikr': jobMinus2Minutes(15),
  'generate-ahl-alfadl': jobMinus2Minutes(15),
  'generate-stats': jobMinus2Minutes(35),
  'leagues-update': jobMinus2Minutes(25),
  'notify-users': jobMinus2Minutes(10),
  'populate-leaderboard': jobMinus2Minutes(25),
  'process-event-journal': jobMinus2Minutes(10),
  'rajab-hourly': jobMinus2Minutes(10),
  'read-node': jobMinus2Minutes(10),
  'release-notify-play-live': jobMinus2Minutes(15),
  'reset-strict-mode-round': jobMinus2Minutes(15),
  'send-fcm-broadcast': jobMinus2Minutes(10),
  'set-min-supported-version': jobMinus2Minutes(10),
  'update-referral-stats': jobMinus2Minutes(25),
  'write-round-results': jobMinus2Minutes(10),
};

module.exports = { HARD_EXIT_MS, jobMinus2Minutes, MIN };
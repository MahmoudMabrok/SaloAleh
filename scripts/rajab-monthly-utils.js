'use strict';

const crypto = require('crypto');
const fs = require('fs');
const path = require('path');
const { normalizeRajabRows } = require('./rajab-hourly-utils');

const REPO_ROOT = path.join(__dirname, '..');
const MONTHLY_DIR = path.join(REPO_ROOT, 'rajab', 'monthly');

function hashUid(uid) {
  return crypto.createHash('sha256').update(String(uid).trim()).digest('hex');
}

/** Completion rows store the app’s public id (already sha256); tolerate legacy raw uuids. */
function publicUidKey(uid) {
  const trimmed = String(uid).trim();
  if (/^[a-f0-9]{64}$/i.test(trimmed)) return trimmed.toLowerCase();
  return hashUid(trimmed);
}

/**
 * Maps a Cairo calendar ISO date to `YYYY-MM` Hijri month key (Umm al-Qura via ICU).
 * @param {string} isoDate `YYYY-MM-DD`
 */
function hijriMonthKeyFromCairoDate(isoDate) {
  const m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(String(isoDate).trim());
  if (!m) return null;
  const y = Number(m[1]);
  const mo = Number(m[2]);
  const d = Number(m[3]);
  const instant = new Date(Date.UTC(y, mo - 1, d, 12, 0, 0));
  const fmt = new Intl.DateTimeFormat('en-u-ca-islamic', {
    timeZone: 'Africa/Cairo',
    year: 'numeric',
    month: 'numeric',
  });
  const parts = fmt.formatToParts(instant);
  const year = Number(parts.find((p) => p.type === 'year')?.value);
  const month = Number(parts.find((p) => p.type === 'month')?.value);
  if (!year || !month) return null;
  return `${year}-${String(month).padStart(2, '0')}`;
}

/**
 * Builds per-month, per-user completion-day counts from flattened completions.
 * Never includes names or sadaqa amounts.
 * @returns {Map<string, object>} monthKey -> { hijriMonthKey, users: { [hash]: { wirdCounts } } }
 */
function buildMonthlyStatsFromRows(rows) {
  const normalized = normalizeRajabRows(rows);
  const byMonth = new Map();

  const seen = new Set();

  for (const row of normalized) {
    if (!row.dailyType || !row.periodKey) continue;
    const monthKey = hijriMonthKeyFromCairoDate(row.periodKey);
    if (!monthKey) continue;
    const userHash = publicUidKey(row.uid);
    const dedupeKey = `${monthKey}|${userHash}|${row.dailyType}|${row.periodKey}`;
    if (seen.has(dedupeKey)) continue;
    seen.add(dedupeKey);

    let bucket = byMonth.get(monthKey);
    if (!bucket) {
      bucket = { hijriMonthKey: monthKey, users: {} };
      byMonth.set(monthKey, bucket);
    }
    const user = bucket.users[userHash] || { wirdCounts: {} };
    const type = row.dailyType;
    user.wirdCounts[type] = (user.wirdCounts[type] || 0) + 1;
    bucket.users[userHash] = user;
  }

  return byMonth;
}

function writeMonthlyStatsFiles(byMonth, dryRun) {
  const written = [];
  for (const [monthKey, payload] of byMonth.entries()) {
    const outPath = path.join(MONTHLY_DIR, `${monthKey}.json`);
    const body = {
      hijriMonthKey: monthKey,
      generatedAt: new Date().toISOString(),
      users: payload.users,
    };
    if (!dryRun) {
      fs.mkdirSync(MONTHLY_DIR, { recursive: true });
      fs.writeFileSync(outPath, `${JSON.stringify(body, null, 2)}\n`, 'utf8');
    }
    written.push(outPath);
  }
  return written;
}

module.exports = {
  MONTHLY_DIR,
  hashUid,
  publicUidKey,
  hijriMonthKeyFromCairoDate,
  buildMonthlyStatsFromRows,
  writeMonthlyStatsFiles,
};
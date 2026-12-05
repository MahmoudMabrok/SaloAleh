// Node mirror of shared/competition-window.ts and CompetitionWindowUtils.kt.
// Used by scripts tests; Deno tests import shared/competition-window.ts directly.

const CAIRO_TZ = 'Africa/Cairo';
const ROUND_CLOSE_HOUR_CAIRO = 17;
const ROUND_MASK_HOURS = 12;

const WEEKDAYS = { Sun: 0, Mon: 1, Tue: 2, Wed: 3, Thu: 4, Fri: 5, Sat: 6 };

function cairoParts(date = new Date()) {
  const parts = {};
  for (const p of new Intl.DateTimeFormat('en-US', {
    timeZone: CAIRO_TZ,
    weekday: 'short',
    year: 'numeric',
    month: 'numeric',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    hourCycle: 'h23',
  }).formatToParts(date)) {
    parts[p.type] = p.value;
  }
  return {
    weekday: WEEKDAYS[parts.weekday],
    year: Number(parts.year),
    month: Number(parts.month),
    day: Number(parts.day),
    hour: Number(parts.hour) % 24,
    minute: Number(parts.minute),
  };
}

function zoneOffsetMinutes(utc, timeZone) {
  const parts = {};
  for (const p of new Intl.DateTimeFormat('en-US', {
    timeZone,
    hour: '2-digit',
    minute: '2-digit',
    hourCycle: 'h23',
    timeZoneName: 'shortOffset',
  }).formatToParts(utc)) {
    parts[p.type] = p.value;
  }
  const m = parts.timeZoneName?.match(/GMT([+-])(\d+)(?::(\d+))?/);
  if (!m) return 0;
  const sign = m[1] === '-' ? -1 : 1;
  const hours = Number(m[2]);
  const mins = Number(m[3] ?? '0');
  return sign * (hours * 60 + mins);
}

function zonedTimeToUtc(localIso, timeZone) {
  const guess = new Date(`${localIso}Z`);
  const offset1 = zoneOffsetMinutes(guess, timeZone);
  let utc = new Date(guess.getTime() - offset1 * 60_000);
  const offset2 = zoneOffsetMinutes(utc, timeZone);
  if (offset2 !== offset1) {
    utc = new Date(guess.getTime() - offset2 * 60_000);
  }
  return utc;
}

function nextRoundEndUtc(date = new Date()) {
  const now = cairoParts(date);
  let daysUntilFriday = (5 - now.weekday + 7) % 7;
  if (daysUntilFriday === 0 && now.hour >= ROUND_CLOSE_HOUR_CAIRO) daysUntilFriday = 7;
  const closeLocal = new Date(Date.UTC(now.year, now.month - 1, now.day + daysUntilFriday));
  const y = closeLocal.getUTCFullYear();
  const m = closeLocal.getUTCMonth() + 1;
  const d = closeLocal.getUTCDate();
  const iso = `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}T${String(ROUND_CLOSE_HOUR_CAIRO).padStart(2, '0')}:00:00`;
  return zonedTimeToUtc(iso, CAIRO_TZ);
}

function roundMaskStartsUtc(roundEndUtc) {
  return new Date(roundEndUtc.getTime() - ROUND_MASK_HOURS * 60 * 60 * 1000);
}

function isRoundScoreMaskActive(date, roundScoreMaskEnabled = true) {
  if (!roundScoreMaskEnabled) return false;
  const end = nextRoundEndUtc(date);
  const start = roundMaskStartsUtc(end);
  const t = date.getTime();
  return t >= start.getTime() && t < end.getTime();
}

module.exports = {
  CAIRO_TZ,
  ROUND_CLOSE_HOUR_CAIRO,
  ROUND_MASK_HOURS,
  cairoParts,
  nextRoundEndUtc,
  roundMaskStartsUtc,
  isRoundScoreMaskActive,
};
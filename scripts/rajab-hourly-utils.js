'use strict';

const RAJAB_NAME_CAP = 5;
const RAJAB_FCM_TOPIC = 'rajab_khatma_celebrations';
const RAJAB_NOTIF_TYPE = 'rajab_khatma_completion_batch';
const RAJAB_NOTIF_ACTION = 'open_ramadan_prep_rajab';
const { formatRajabWirdFcm } = require('./rajab-fcm-copy');

const { publicId } = require('./ahl-adhikr-utils');

const COUNT_TYPES = ['khatmaWird', 'baqara', 'salawat1000', 'adhkarSabah', 'adhkarMasa', 'sadaqah', 'silatRahim', 'qiyamLayl'];
/** Whole-khatma (season) completion — distinct from daily [khatmaWird]. */
const KHATMA_SEASON_TYPE = 'khatma';
/** Hourly FCM announce key for season khatma (not the RTDB `khatma` type string). */
const KHATMA_SEASON_ANNOUNCE = 'khatmaSeason';
const ANNOUNCE_TYPES = new Set([...COUNT_TYPES, KHATMA_SEASON_ANNOUNCE]);
const FINISHERS_CAP = 50;

const LEGACY_TYPE_ALIASES = {
  khatma_wird: 'khatmaWird',
  albaqara: 'baqara',
  salawat_1000: 'salawat1000',
  adhkar_morning: 'adhkarSabah',
  adhkar_evening: 'adhkarMasa',
  qiyam_layl: 'qiyamLayl',
};

const ISO_DATE_RE = /^\d{4}-\d{2}-\d{2}$/;

function isIsoCairoDate(periodKey) {
  return typeof periodKey === 'string' && ISO_DATE_RE.test(periodKey);
}

function isKhatmaSeasonPeriod(periodKey) {
  return typeof periodKey === 'string' && periodKey.includes(':') && !isIsoCairoDate(periodKey);
}

/**
 * Canonical daily wird type for counts/finishers, or null when not a daily row.
 * Legacy: `khatma` + ISO date → `khatmaWird`.
 */
function canonicalDailyType(type, periodKey) {
  const raw = typeof type === 'string' ? type.trim() : '';
  if (!raw) return null;
  if (raw === KHATMA_SEASON_TYPE) {
    if (isIsoCairoDate(periodKey)) return 'khatmaWird';
    if (isKhatmaSeasonPeriod(periodKey)) return null;
    return null;
  }
  if (LEGACY_TYPE_ALIASES[raw]) return LEGACY_TYPE_ALIASES[raw];
  if (COUNT_TYPES.includes(raw)) return raw;
  return null;
}

/** Type used for hourly celebration FCM (all six daily wirds + season khatma). */
function canonicalAnnounceType(type, periodKey) {
  const raw = typeof type === 'string' ? type.trim() : '';
  if (raw === KHATMA_SEASON_TYPE && isKhatmaSeasonPeriod(periodKey)) return KHATMA_SEASON_ANNOUNCE;
  const daily = canonicalDailyType(raw, periodKey);
  if (daily && COUNT_TYPES.includes(daily)) return daily;
  return null;
}

/**
 * @param {Array<{type:string,periodKey:string,uid:string,name:string,country:string,at:number}>} rows
 */
function normalizeRajabRows(rows) {
  return rows.map((row) => {
    const dailyType = canonicalDailyType(row.type, row.periodKey);
    const announceType = canonicalAnnounceType(row.type, row.periodKey);
    return {
      ...row,
      dailyType,
      announceType,
    };
  });
}

/**
 * Cairo wall-clock hour bucket for dedupe / idempotency.
 * @param {Date} [date]
 * @returns {string} yyyy-MM-ddTHH (Cairo)
 */
function cairoHourKey(date = new Date()) {
  const parts = Object.fromEntries(
    new Intl.DateTimeFormat('en-CA', {
      timeZone: 'Africa/Cairo',
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      hour12: false,
    }).formatToParts(date).map((p) => [p.type, p.value]),
  );
  return `${parts.year}-${parts.month}-${parts.day}T${parts.hour}`;
}

function cairoDateKey(date = new Date()) {
  return cairoHourKey(date).slice(0, 10);
}

function cairoIsoForInstant(date) {
  const parts = Object.fromEntries(
    new Intl.DateTimeFormat('en-CA', {
      timeZone: 'Africa/Cairo',
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
    })
      .formatToParts(date)
      .map((p) => [p.type, p.value]),
  );
  return `${parts.year}-${parts.month}-${parts.day}`;
}

/** Umm al-Qura hijri month key `YYYY-M` for a Cairo ISO date (e.g. `1448-7`). */
function hijriMonthKeyForCairoIso(isoDate) {
  if (!isIsoCairoDate(isoDate)) return null;
  const [y, m, d] = isoDate.split('-').map(Number);
  for (let hour = 0; hour < 48; hour += 1) {
    const instant = new Date(Date.UTC(y, m - 1, d - 1, hour, 0, 0));
    if (cairoIsoForInstant(instant) !== isoDate) continue;
    const parts = Object.fromEntries(
      new Intl.DateTimeFormat('en', {
        calendar: 'islamic-umalqura',
        timeZone: 'Africa/Cairo',
        year: 'numeric',
        month: 'numeric',
      })
        .formatToParts(instant)
        .filter((p) => p.type !== 'literal')
        .map((p) => [p.type, p.value]),
    );
    return `${parts.year}-${parts.month}`;
  }
  return null;
}

const SADAQA_AMOUNT_MAX = 10_000_000;

/**
 * Community sadaqa aggregates (no per-person amounts in the result).
 * @param {Array<{type:string,periodKey:string,uid:string,amount:number}>} rows
 * @param {string} cairoDate
 */
function buildSadaqaCommunityTotals(rows, cairoDate) {
  const monthKey = hijriMonthKeyForCairoIso(cairoDate);
  let todayAmount = 0;
  let monthAmount = 0;
  const todayDonorUids = new Set();
  const monthDonorUids = new Set();

  for (const row of normalizeRajabRows(rows)) {
    if (row.dailyType !== 'sadaqah' || !isIsoCairoDate(row.periodKey)) continue;
    const amount = Math.min(
      SADAQA_AMOUNT_MAX,
      typeof row.amount === 'number' && row.amount > 0 ? row.amount : 0,
    );
    const rowMonth = hijriMonthKeyForCairoIso(row.periodKey);
    if (row.periodKey === cairoDate) {
      todayAmount += amount;
      if (amount > 0) todayDonorUids.add(row.uid);
    }
    if (monthKey && rowMonth === monthKey) {
      monthAmount += amount;
      if (amount > 0) monthDonorUids.add(row.uid);
    }
  }

  return {
    todayAmount,
    monthAmount,
    todayDonors: todayDonorUids.size,
    monthDonors: monthDonorUids.size,
  };
}

function parseIsoDate(s) {
  if (typeof s !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(s)) return null;
  return s;
}

function ledgerKeyKhatma(uid, khatmaId) {
  return `khatma:${uid}:${khatmaId}`;
}

function ledgerKeyBaqara(uid, dateKey) {
  return ledgerKeyDaily('baqara', uid, dateKey);
}

function ledgerKeyDaily(dailyType, uid, dateKey) {
  return `${dailyType}:${uid}:${dateKey}`;
}

function khatmaEndDateFromId(khatmaId) {
  if (typeof khatmaId !== 'string') return null;
  const segments = khatmaId.split(':');
  if (segments.length < 3) return null;
  return parseIsoDate(segments[segments.length - 1]);
}

/**
 * @param {Record<string, number>} ledger
 * @param {string} cairoToday
 */
function pruneRajabLedger(ledger, cairoToday) {
  const out = { ...ledger };
  const todayMs = Date.parse(`${cairoToday}T12:00:00Z`);
  for (const [key, ts] of Object.entries(out)) {
    const parts = key.split(':');
    const dailyPrefix = parts[0];
    if (COUNT_TYPES.includes(dailyPrefix) && parts.length === 3) {
      const dateKey = parts[2];
      const d = parseIsoDate(dateKey);
      if (!d) {
        delete out[key];
        continue;
      }
      const ageDays = (todayMs - Date.parse(`${d}T12:00:00Z`)) / 86400000;
      if (ageDays > 2) delete out[key];
      continue;
    }
    if (key.startsWith('khatma:')) {
      const khatmaId = key.split(':').slice(2).join(':');
      const end = khatmaEndDateFromId(khatmaId);
      if (!end) continue;
      const ageDays = (todayMs - Date.parse(`${end}T12:00:00Z`)) / 86400000;
      if (ageDays > 70) delete out[key];
    }
  }
  return out;
}

/**
 * Flatten RTDB `rajab/completions` tree.
 * @returns {Array<{type:string,periodKey:string,uid:string,name:string,country:string,at:number}>}
 */
function flattenRajabCompletions(tree) {
  const rows = [];
  if (!tree || typeof tree !== 'object') return rows;
  for (const [type, byPeriod] of Object.entries(tree)) {
    if (!byPeriod || typeof byPeriod !== 'object') continue;
    for (const [periodKey, byUid] of Object.entries(byPeriod)) {
      if (!byUid || typeof byUid !== 'object') continue;
      for (const [uid, row] of Object.entries(byUid)) {
        if (!row || typeof row !== 'object') continue;
        const name = typeof row.name === 'string' ? row.name.trim() : '';
        const country = typeof row.country === 'string' ? row.country.trim() : '';
        const at = typeof row.at === 'number' ? row.at : 0;
        const amount = typeof row.amount === 'number' && row.amount >= 0 ? row.amount : 0;
        if (!name || !uid) continue;
        rows.push({ type, periodKey, uid, name, country, at, amount });
      }
    }
  }
  return rows;
}

function countCompletionsForDate(rows, cairoDate) {
  const counts = Object.fromEntries(COUNT_TYPES.map((t) => [t, 0]));
  const normalized = normalizeRajabRows(rows);
  for (const row of normalized) {
    if (!row.dailyType) continue;
    if (row.periodKey !== cairoDate) continue;
    counts[row.dailyType] += 1;
  }
  return counts;
}

/**
 * @param {Array} rows — normalized via [normalizeRajabRows]
 * @param {string} cairoDate
 */
function finisherPublicLabel(dailyType, uid, storedName) {
  if (dailyType === 'sadaqah') return publicId(uid);
  return storedName;
}

function buildFinishersSnapshot(rows, cairoDate) {
  const normalized = normalizeRajabRows(rows);
  const finishers = Object.fromEntries(COUNT_TYPES.map((t) => [t, []]));
  const byTypeUid = Object.fromEntries(COUNT_TYPES.map((t) => [t, new Map()]));

  for (const row of normalized) {
    if (!row.dailyType || row.periodKey !== cairoDate) continue;
    const bucket = byTypeUid[row.dailyType];
    const prev = bucket.get(row.uid);
    const at = typeof row.at === 'number' ? row.at : 0;
    if (!prev || at >= prev.at) {
      bucket.set(row.uid, {
        name: finisherPublicLabel(row.dailyType, row.uid, row.name),
        country: (row.country || '').toUpperCase(),
        at,
      });
    }
  }

  for (const type of COUNT_TYPES) {
    const list = [...byTypeUid[type].values()]
      .sort((a, b) => b.at - a.at)
      .slice(0, FINISHERS_CAP)
      .map(({ name, country }) => ({ name, country }));
    finishers[type] = list;
  }

  const khatmaFinishers = finishers.khatmaWird;
  return { finishers, khatmaFinishers };
}

/**
 * Rows eligible for hourly celebration FCM.
 */
function selectAnnounceCandidates(rows, ledger, cairoDate) {
  const pending = [];
  for (const row of normalizeRajabRows(rows)) {
    if (!row.announceType || !ANNOUNCE_TYPES.has(row.announceType)) continue;
    let key;
    if (row.announceType === KHATMA_SEASON_ANNOUNCE) {
      key = ledgerKeyKhatma(row.uid, row.periodKey);
    } else if (COUNT_TYPES.includes(row.announceType) && row.periodKey === cairoDate) {
      key = ledgerKeyDaily(row.announceType, row.uid, row.periodKey);
    } else {
      continue;
    }
    if (ledger[key]) continue;
    pending.push({ ...row, ledgerKey: key });
  }
  return pending;
}

function dedupeNamesInHour(names, namesSentThisHour) {
  const seen = new Set(namesSentThisHour.map((n) => n.trim()).filter(Boolean));
  const out = [];
  for (const raw of names) {
    const n = raw.trim();
    if (!n || seen.has(n)) continue;
    seen.add(n);
    out.push(n);
  }
  return out;
}

function formatRajabBatchBody(names, cap = RAJAB_NAME_CAP) {
  const unique = [...new Set(names.map((n) => n.trim()).filter((n) => n.length > 0))];
  const shownNames = unique.slice(0, cap);
  const omitted = Math.max(0, unique.length - shownNames.length);
  let body = shownNames.join('، ');
  if (omitted > 0) {
    body = body.length > 0 ? `${body} و${omitted} آخرين` : `و${omitted} آخرين`;
  }
  return { body, shown: shownNames.length, omitted };
}

/**
 * One FCM per wird per Cairo hour (not one global batch), so up to six topic messages per run
 * when every daily wird and a season khatma complete in the same hour.
 *
 * @param {object} state
 * @param {Record<string, number>} state.ledger
 * @param {Record<string, string[]>} [state.namesSentByWird]
 * @param {Record<string, boolean>} [state.wirdFcmSentThisHour]
 * @param {string|null} [state.namesSentHourKey]
 * @param {string|null} [state.lastFcmHourKey] legacy — ignored for throttle when per-wird state exists
 * @param {string[]} [state.namesSentThisHour] legacy flat list
 * @param {Array} rows — flattened completions
 * @param {string} hourKey
 */
function planRajabHourlyRun({
  lastFcmHourKey = null,
  ledger,
  namesSentThisHour = [],
  namesSentByWird = null,
  wirdFcmSentThisHour = null,
  namesSentHourKey = null,
  rows,
  hourKey,
  cairoDate,
}) {
  const prunedLedger = pruneRajabLedger(ledger, cairoDate);
  let byWirdNames = namesSentByWird && typeof namesSentByWird === 'object' ? { ...namesSentByWird } : {};
  let sentThisHour =
    wirdFcmSentThisHour && typeof wirdFcmSentThisHour === 'object' ? { ...wirdFcmSentThisHour } : {};

  if (namesSentHourKey !== hourKey) {
    byWirdNames = {};
    sentThisHour = {};
  } else if (
    Object.keys(sentThisHour).length === 0 &&
    lastFcmHourKey === hourKey &&
    namesSentThisHour.length > 0
  ) {
    /** Legacy announced.json: one send locked the whole hour — avoid a duplicate blast on deploy. */
    for (const t of ANNOUNCE_TYPES) {
      sentThisHour[t] = true;
    }
  }

  const candidates = selectAnnounceCandidates(rows, prunedLedger, cairoDate);
  const grouped = new Map();
  for (const c of candidates) {
    if (!grouped.has(c.announceType)) grouped.set(c.announceType, []);
    grouped.get(c.announceType).push(c);
  }

  const messages = [];
  const nextLedger = { ...prunedLedger };
  const nextByWirdNames = { ...byWirdNames };
  const nextSentThisHour = { ...sentThisHour };
  const announcedAt = Date.now();

  for (const [announceKey, group] of grouped) {
    if (nextSentThisHour[announceKey]) continue;

    const priorNames = nextByWirdNames[announceKey] || [];
    const newNames = dedupeNamesInHour(
      group.map((c) => (c.announceType === 'sadaqah' ? publicId(c.uid) : c.name)),
      priorNames,
    );
    if (newNames.length === 0) continue;

    const { title, body, rajabWirdWire } = formatRajabWirdFcm(announceKey, newNames);
    if (!title || !body) continue;

    messages.push({ title, body, rajabWirdWire, announceKey });

    for (const c of group) {
      nextLedger[c.ledgerKey] = announcedAt;
    }
    nextByWirdNames[announceKey] = [...priorNames, ...newNames];
    nextSentThisHour[announceKey] = true;
  }

  let reason;
  if (messages.length === 0) {
    const sentAnyThisHour = Object.values(nextSentThisHour).some(Boolean);
    if (candidates.length === 0) {
      reason = sentAnyThisHour ? 'already_sent_this_hour' : 'nothing_to_announce';
    } else if (sentAnyThisHour) {
      reason = 'already_sent_this_hour';
    } else {
      reason = 'names_already_this_hour';
    }
  }

  const legacyFlatNames = Object.values(nextByWirdNames).flat();

  return {
    sendFcm: messages.length > 0,
    messages,
    title: messages[0]?.title,
    body: messages[0]?.body,
    reason,
    counts: countCompletionsForDate(rows, cairoDate),
    ledger: nextLedger,
    namesSentByWird: nextByWirdNames,
    wirdFcmSentThisHour: nextSentThisHour,
    namesSentThisHour: legacyFlatNames,
    namesSentHourKey: hourKey,
    lastFcmHourKey: messages.length > 0 ? hourKey : lastFcmHourKey,
    candidates,
  };
}

module.exports = {
  RAJAB_NAME_CAP,
  RAJAB_FCM_TOPIC,
  RAJAB_NOTIF_TYPE,
  RAJAB_NOTIF_ACTION,
  COUNT_TYPES,
  KHATMA_SEASON_TYPE,
  KHATMA_SEASON_ANNOUNCE,
  FINISHERS_CAP,
  LEGACY_TYPE_ALIASES,
  isIsoCairoDate,
  isKhatmaSeasonPeriod,
  canonicalDailyType,
  canonicalAnnounceType,
  normalizeRajabRows,
  cairoHourKey,
  cairoDateKey,
  ledgerKeyKhatma,
  ledgerKeyBaqara,
  ledgerKeyDaily,
  pruneRajabLedger,
  flattenRajabCompletions,
  hijriMonthKeyForCairoIso,
  buildSadaqaCommunityTotals,
  countCompletionsForDate,
  buildFinishersSnapshot,
  selectAnnounceCandidates,
  dedupeNamesInHour,
  formatRajabBatchBody,
  planRajabHourlyRun,
};
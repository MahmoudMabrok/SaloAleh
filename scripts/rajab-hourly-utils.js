'use strict';

const RAJAB_NAME_CAP = 5;
const RAJAB_FCM_TOPIC = 'rajab_khatma_celebrations';
const RAJAB_NOTIF_TYPE = 'rajab_khatma_completion_batch';
const RAJAB_NOTIF_ACTION = 'open_ramadan_prep_rajab';
const RAJAB_BATCH_TITLE = 'بارك الله لهم — أتمّوا أعمال رجب 🌙';

const COUNT_TYPES = ['khatmaWird', 'baqara', 'salawat1000', 'adhkarSabah', 'adhkarMasa'];
const ANNOUNCE_TYPES = new Set(['khatma', 'baqara']);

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

function parseIsoDate(s) {
  if (typeof s !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(s)) return null;
  return s;
}

function ledgerKeyKhatma(uid, khatmaId) {
  return `khatma:${uid}:${khatmaId}`;
}

function ledgerKeyBaqara(uid, dateKey) {
  return `baqara:${uid}:${dateKey}`;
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
    if (key.startsWith('baqara:')) {
      const dateKey = key.split(':').pop();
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
        if (!name || !uid) continue;
        rows.push({ type, periodKey, uid, name, country, at });
      }
    }
  }
  return rows;
}

function countCompletionsForDate(rows, cairoDate) {
  const counts = Object.fromEntries(COUNT_TYPES.map((t) => [t, 0]));
  for (const row of rows) {
    if (!COUNT_TYPES.includes(row.type)) continue;
    if (row.periodKey !== cairoDate) continue;
    counts[row.type] += 1;
  }
  return counts;
}

/**
 * Rows eligible for hourly celebration FCM.
 */
function selectAnnounceCandidates(rows, ledger, hourKey) {
  const pending = [];
  for (const row of rows) {
    if (!ANNOUNCE_TYPES.has(row.type)) continue;
    let key;
    if (row.type === 'khatma') {
      key = ledgerKeyKhatma(row.uid, row.periodKey);
    } else if (row.type === 'baqara') {
      key = ledgerKeyBaqara(row.uid, row.periodKey);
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
 * @param {object} state
 * @param {string} state.lastFcmHourKey
 * @param {Record<string, number>} state.ledger
 * @param {string[]} state.namesSentThisHour
 * @param {Array} rows — flattened completions
 * @param {string} hourKey
 */
function planRajabHourlyRun({ lastFcmHourKey, ledger, namesSentThisHour, rows, hourKey, cairoDate }) {
  const prunedLedger = pruneRajabLedger(ledger, cairoDate);
  if (lastFcmHourKey === hourKey) {
    return {
      sendFcm: false,
      reason: 'already_sent_this_hour',
      counts: countCompletionsForDate(rows, cairoDate),
      ledger: prunedLedger,
      namesSentThisHour,
      lastFcmHourKey,
      candidates: [],
    };
  }

  const candidates = selectAnnounceCandidates(rows, prunedLedger, hourKey);
  const newNames = dedupeNamesInHour(
    candidates.map((c) => c.name),
    namesSentThisHour,
  );

  if (newNames.length === 0) {
    return {
      sendFcm: false,
      reason: candidates.length === 0 ? 'nothing_to_announce' : 'names_already_this_hour',
      counts: countCompletionsForDate(rows, cairoDate),
      ledger: prunedLedger,
      namesSentThisHour,
      lastFcmHourKey,
      candidates,
    };
  }

  const { body } = formatRajabBatchBody(newNames);
  const nextLedger = { ...prunedLedger };
  const announcedAt = Date.now();
  for (const c of candidates) {
    if (!newNames.includes(c.name.trim())) continue;
    nextLedger[c.ledgerKey] = announcedAt;
  }

  return {
    sendFcm: true,
    title: RAJAB_BATCH_TITLE,
    body,
    counts: countCompletionsForDate(rows, cairoDate),
    ledger: nextLedger,
    namesSentThisHour: [...namesSentThisHour, ...newNames],
    lastFcmHourKey: hourKey,
    candidates,
  };
}

module.exports = {
  RAJAB_NAME_CAP,
  RAJAB_FCM_TOPIC,
  RAJAB_NOTIF_TYPE,
  RAJAB_NOTIF_ACTION,
  RAJAB_BATCH_TITLE,
  COUNT_TYPES,
  cairoHourKey,
  cairoDateKey,
  ledgerKeyKhatma,
  ledgerKeyBaqara,
  pruneRajabLedger,
  flattenRajabCompletions,
  countCompletionsForDate,
  selectAnnounceCandidates,
  dedupeNamesInHour,
  formatRajabBatchBody,
  planRajabHourlyRun,
};
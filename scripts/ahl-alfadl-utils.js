// Pure core of the أهل الفضل (Ahl Al-Fadl) referral leaderboard snapshot.
// No Firebase, no fs — generate-ahl-alfadl.js is the thin IO shell;
// ahl-alfadl.test.js covers aggregation, sorting, and privacy validation.

const { publicId, publicCountryCode } = require('./ahl-adhikr-utils');

// Identity + public aggregates only. Never publish tokens, codes, or full uids.
const ALLOWED_ENTRY_FIELDS = new Set([
  'id',
  'name',
  'countryCode',
  'referralCount',
  'salawatTotal',
]);

const FORBIDDEN_KEYS = new Set([
  'token', 'tokens', 'fcmToken', 'backupCode', 'backupCodes', 'password', 'secret',
  'uid', 'referralCode', 'referredBy', 'referrals',
]);

function cairoDateStr(date = new Date()) {
  return new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo',
    year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(date);
}

function entryName(uid, nickname) {
  const nick = typeof nickname === 'string' ? nickname.trim().slice(0, 20) : '';
  return nick || publicId(uid);
}

/**
 * Aggregate one referrer from the RTDB-shaped inputs the generator already has.
 *
 * @param {object} args
 * @param {string} args.uid - referrer uid
 * @param {string[]} args.referredUids - uids under users/{uid}/referrals
 * @param {Record<string, any>} args.users - mohamed_lovers/users tree (or subset)
 * @param {Record<string, any>|null} args.players - current-round players (nickname/country)
 */
function aggregateReferrer({ uid, referredUids, users, players }) {
  const referred = (referredUids || []).filter((id) => typeof id === 'string' && id.length > 0);
  if (referred.length === 0) return null;

  let salawatTotal = 0;
  for (const referredUid of referred) {
    const node = users && users[referredUid];
    const allTime = node && typeof node === 'object' ? node.allTimeTotal : null;
    if (typeof allTime === 'number' && Number.isFinite(allTime) && allTime > 0) {
      salawatTotal += allTime;
    }
  }

  const player = players && typeof players === 'object' ? players[uid] : null;
  const nickname = player && typeof player === 'object' && typeof player.nickname === 'string'
    ? player.nickname
    : '';
  const countryRaw = player && typeof player === 'object' ? player.countryCode : '';

  return {
    id: publicId(uid),
    name: entryName(uid, nickname),
    countryCode: publicCountryCode(countryRaw),
    referralCount: referred.length,
    salawatTotal,
  };
}

/**
 * Build every referrer entry from code→uid + users tree + optional players map.
 * codes with no referrals are skipped (never emit zero-count rows).
 *
 * @param {object} args
 * @param {Record<string, string>} args.codeToUid - referral_codes/{code} → uid
 * @param {Record<string, any>} args.users - mohamed_lovers/users
 * @param {Record<string, any>|null} [args.players]
 */
function buildReferrerEntries({ codeToUid, users, players = null }) {
  const byUid = new Map();
  for (const uid of Object.values(codeToUid || {})) {
    if (typeof uid !== 'string' || !uid) continue;
    if (byUid.has(uid)) continue;
    const userNode = users && users[uid];
    if (!userNode || typeof userNode !== 'object') continue;
    const referrals = userNode.referrals;
    if (!referrals || typeof referrals !== 'object') continue;
    const referredUids = Object.keys(referrals).filter((key) => referrals[key]);
    const entry = aggregateReferrer({ uid, referredUids, users, players });
    if (entry) byUid.set(uid, entry);
  }
  return Array.from(byUid.values());
}

/** Sort: referralCount desc, then salawatTotal desc, then id asc (stable public order). */
function sortReferrers(entries) {
  return [...(entries || [])].sort((a, b) => {
    const byCount = (b.referralCount || 0) - (a.referralCount || 0);
    if (byCount !== 0) return byCount;
    const bySalawat = (b.salawatTotal || 0) - (a.salawatTotal || 0);
    if (bySalawat !== 0) return bySalawat;
    return String(a.id || '').localeCompare(String(b.id || ''));
  });
}

function buildSnapshot({ dateStr, codeToUid, users, players = null, source = 'firebase-rtdb' }) {
  const referrers = sortReferrers(buildReferrerEntries({ codeToUid, users, players }));
  return {
    generatedAt: `${dateStr}T12:00:00Z`,
    date: dateStr,
    source,
    referrers,
  };
}

function validateSnapshot(snap) {
  if (!snap || typeof snap !== 'object') throw new Error('snapshot is not an object');
  if (typeof snap.generatedAt !== 'string' || !snap.generatedAt) throw new Error('generatedAt missing');
  if (!/^\d{4}-\d{2}-\d{2}$/.test(snap.date || '')) throw new Error(`bad date: ${snap.date}`);
  if (typeof snap.source !== 'string' || !snap.source) throw new Error('source missing');
  if (!Array.isArray(snap.referrers)) throw new Error('referrers missing');

  let prev = null;
  for (const entry of snap.referrers) {
    if (!entry || typeof entry !== 'object') throw new Error('referrer entry is not an object');
    for (const field of Object.keys(entry)) {
      if (!ALLOWED_ENTRY_FIELDS.has(field)) {
        throw new Error(`referrer entry has a non-public field: ${field}`);
      }
    }
    if (typeof entry.id !== 'string' || entry.id.length === 0 || entry.id.length > 6) {
      throw new Error('referrer id is not a short public id');
    }
    if (typeof entry.name !== 'string' || !entry.name) {
      throw new Error('referrer name missing');
    }
    if (typeof entry.referralCount !== 'number' || entry.referralCount < 1 || !Number.isFinite(entry.referralCount)) {
      throw new Error(`referralCount out of range: ${entry.referralCount}`);
    }
    if (typeof entry.salawatTotal !== 'number' || entry.salawatTotal < 0 || !Number.isFinite(entry.salawatTotal)) {
      throw new Error(`salawatTotal out of range: ${entry.salawatTotal}`);
    }
    if (entry.countryCode !== undefined && (typeof entry.countryCode !== 'string' || (entry.countryCode !== '' && !/^[A-Z]{2,3}$/.test(entry.countryCode)))) {
      throw new Error('referrer countryCode is invalid');
    }
    if (prev) {
      const ok =
        entry.referralCount < prev.referralCount ||
        (entry.referralCount === prev.referralCount && entry.salawatTotal < prev.salawatTotal) ||
        (entry.referralCount === prev.referralCount && entry.salawatTotal === prev.salawatTotal && entry.id >= prev.id);
      if (!ok) throw new Error('referrers are not sorted by referralCount then salawatTotal');
    }
    prev = entry;
  }

  const scan = (node, path) => {
    if (Array.isArray(node)) {
      node.forEach((v, i) => scan(v, `${path}[${i}]`));
    } else if (node && typeof node === 'object') {
      for (const [k, v] of Object.entries(node)) {
        if (FORBIDDEN_KEYS.has(k)) throw new Error(`forbidden key at ${path}.${k}`);
        scan(v, `${path}.${k}`);
      }
    }
  };
  scan(snap, '$');

  return { referrerCount: snap.referrers.length };
}

module.exports = {
  ALLOWED_ENTRY_FIELDS,
  FORBIDDEN_KEYS,
  cairoDateStr,
  entryName,
  aggregateReferrer,
  buildReferrerEntries,
  sortReferrers,
  buildSnapshot,
  validateSnapshot,
};

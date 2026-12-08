// Pure core of the أهل الذكر (Ahl Adhikr) daily snapshot — no Firebase, no fs.
// Everything here is deterministic so generate-ahl-adhikr.js stays a thin IO shell
// and ahl-adhikr.test.js can cover the semantics (thresholds, idempotency, privacy).

const CHALLENGE_KEYS = [
  'dhikr',
  'baqiyat',
  'istighfar',
  'zabad',
  'quran',
  'ghars',
  'alf_hasana',
  'kalimat',
  'hawqala',
  'salawat',
];

// Milestone buckets. Each user appears exactly once, in the highest milestone reached.
// The first tier starts at one week, then continues through the monthly milestones.
const MILESTONES = [
  { key: '7_days', min: 7 },
  { key: '30_days', min: 30 },
  { key: '60_days', min: 60 },
  { key: '90_days', min: 90 },
];

// Identity fields published for each user — the public uid suffix the app already
// shows when no nickname exists (generate-stats.js uses uid.slice(-6) too), plus the
// optional nickname and coarse country code. Nothing else (no tokens, codes, email, totals) leaves.
const ALLOWED_ENTRY_FIELDS = new Set(['id', 'name', 'streak', 'countryCode', 'isSupporter']);

// Forbidden anywhere in the snapshot — a hard stop in validateSnapshot so a future
// schema change can never silently leak credentials.
const FORBIDDEN_KEYS = new Set([
  'token', 'tokens', 'fcmToken', 'backupCode', 'backupCodes', 'password', 'secret',
]);

function cairoDateStr(date = new Date()) {
  return new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Africa/Cairo',
    year: 'numeric', month: '2-digit', day: '2-digit',
  }).format(date);
}

function publicId(uid) {
  const tail = String(uid || '').slice(-6);
  return tail ? tail.toUpperCase() : '';
}

function displayName(uid, nickname) {
  const trimmed = (typeof nickname === 'string' ? nickname : '').trim().slice(0, 20);
  return trimmed || publicId(uid);
}

function entryName(user) {
  return displayName(user.uid, user.nickname);
}

function publicCountryCode(value) {
  const code = typeof value === 'string' ? value.trim().toUpperCase() : '';
  return /^[A-Z]{2,3}$/.test(code) ? code : '';
}

// Challenge users → milestone buckets. `users` come straight from
// readChallengeRankedUsers (uid, count, nickname, streak); only the streak matters here.
function bucketByMilestone(users, supporterByUid = {}) {
  const entries = users
    .filter(u => typeof u.streak === 'number' && u.streak >= MILESTONES[0].min)
    .map(u => {
      const entry = {
        id: publicId(u.uid),
        name: entryName(u),
        streak: u.streak,
        countryCode: publicCountryCode(u.countryCode),
      };
      if (supporterByUid[u.uid] === true) entry.isSupporter = true;
      return entry;
    })
    .sort((a, b) => b.streak - a.streak || a.id.localeCompare(b.id));

  const buckets = Object.fromEntries(MILESTONES.map(({ key }) => [key, []]));
  for (const entry of entries) {
    const milestone = [...MILESTONES].reverse().find(({ min }) => entry.streak >= min);
    if (milestone) buckets[milestone.key].push(entry);
  }
  return buckets;
}

// Salawat streaks — read exactly what the mohamed_lovers leaderboard shows: the
// continuous day streak and nickname each client publishes to its own player node
// (mohamed_lovers/{roundKey}/players/{uid}/roundStreak, written by the app's
// writeRoundStreak from RoundStreakStore). No server-side recomputation, no ledger —
// the published value and the leaderboard can never disagree.
function salawatStreaksFromPlayers(players) {
  const streaks = {};
  if (!players || typeof players !== 'object') return streaks;
  for (const [uid, p] of Object.entries(players)) {
    const streak = p && typeof p === 'object' ? p.roundStreak : null;
    if (typeof uid === 'string' && uid && typeof streak === 'number' && streak > 0) {
      const nickname = typeof p.nickname === 'string' ? p.nickname.trim().slice(0, 20) : '';
      streaks[uid] = { streak, nickname, countryCode: publicCountryCode(p.countryCode) };
    }
  }
  return streaks;
}

// Full snapshot object. generatedAt is derived from the Cairo date (not the wall
// clock) so re-running the same day produces the exact same file — the issue's
// idempotency requirement.
function buildSnapshot({ dateStr, challenges, salawatStreaks, supporterByUid = {}, source = 'firebase-rtdb' }) {
  const out = { generatedAt: `${dateStr}T12:00:00Z`, date: dateStr, source, challenges: {} };
  for (const key of CHALLENGE_KEYS) {
    const users = key === 'salawat' ? toUsers(salawatStreaks) : (challenges[key] || []);
    out.challenges[key] = bucketByMilestone(users, supporterByUid);
  }
  return out;
}

function toUsers(streakMap) {
  return Object.entries(streakMap || {})
    .map(([uid, value]) => {
      if (typeof value === 'number') return { uid, streak: value, nickname: '', countryCode: '' };
      return {
        uid,
        streak: value && value.streak,
        nickname: value && typeof value.nickname === 'string' ? value.nickname : '',
        countryCode: value && typeof value.countryCode === 'string' ? value.countryCode : '',
      };
    })
    .filter(user => typeof user.streak === 'number' && user.streak > 0);
}

// Hard validation gate before anything is written. Throws on structural problems,
// leaked private fields, or out-of-range streaks; returns per-challenge counts for
// the workflow log.
function validateSnapshot(snap) {
  if (!snap || typeof snap !== 'object') throw new Error('snapshot is not an object');
  if (typeof snap.generatedAt !== 'string' || !snap.generatedAt) throw new Error('generatedAt missing');
  if (!/^\d{4}-\d{2}-\d{2}$/.test(snap.date || '')) throw new Error(`bad date: ${snap.date}`);
  if (typeof snap.source !== 'string' || !snap.source) throw new Error('source missing');
  if (!snap.challenges || typeof snap.challenges !== 'object') throw new Error('challenges missing');

  const counts = {};
  for (const key of CHALLENGE_KEYS) {
    const buckets = snap.challenges[key];
    if (!buckets || typeof buckets !== 'object') throw new Error(`challenge missing: ${key}`);
    counts[key] = {};
    for (const { key: mKey, min } of MILESTONES) {
      const list = buckets[mKey];
      if (!Array.isArray(list)) throw new Error(`${key}.${mKey} is not an array`);
      for (const entry of list) {
        if (!entry || typeof entry !== 'object') throw new Error(`${key}.${mKey} entry is not an object`);
        for (const field of Object.keys(entry)) {
          if (!ALLOWED_ENTRY_FIELDS.has(field)) {
            throw new Error(`${key}.${mKey} entry has a non-public field: ${field}`);
          }
        }
        if (typeof entry.id !== 'string' || entry.id.length === 0 || entry.id.length > 6) {
          throw new Error(`${key}.${mKey} entry id is not a short public id`);
        }
        if (typeof entry.streak !== 'number' || entry.streak < min || entry.streak > 3650) {
          throw new Error(`${key}.${mKey} entry streak out of range: ${entry.streak}`);
        }
        if (entry.name !== undefined && typeof entry.name !== 'string') {
          throw new Error(`${key}.${mKey} entry name is not a string`);
        }
        if (entry.countryCode !== undefined && (typeof entry.countryCode !== 'string' || (entry.countryCode !== '' && !/^[A-Z]{2,3}$/.test(entry.countryCode)))) {
          throw new Error(`${key}.${mKey} entry countryCode is invalid`);
        }
        if (entry.isSupporter !== undefined && entry.isSupporter !== true) {
          throw new Error(`${key}.${mKey} entry isSupporter must be true when present`);
        }
      }
      counts[key][mKey] = list.length;
    }
  }

  // Defense in depth: no forbidden key anywhere in the serialized shape.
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

  return counts;
}

// Streak-milestone broadcasts. The snapshot buckets are ranges (7+ lives in
// 7_days until 30); a name is included only when the streak is exactly one of
// these values, which is the day it was reached. 60 is a snapshot tier and is
// intentionally not announced. Each milestone is one message to every
// subscriber of MILESTONE_NOTIF_TOPIC ("general", the all-users broadcast).
// The people below are who the message congratulates, not who receives it.
const NOTIFY_STREAK_DAYS = [7, 30, 90];
const MILESTONE_NOTIF_TYPE = 'ahl_adhikr_streak_milestone';
const MILESTONE_NOTIF_TOPIC = 'general';
// Server-only RTDB ledger: ahl_adhikr_notifs/{Cairo date}/{7|30|90}/{uid}.
// Remembers who was already named today so a re-run does not broadcast them
// again. It is not a recipient list. The uid is the account backup code, so
// the node is not client-readable (see database.rules.json).
const MILESTONE_NOTIF_ROOT = 'ahl_adhikr_notifs';
// FCM data payloads cap at 4096 bytes, and `notification` repeats title/body.
// Stay under this for the data map alone.
const MILESTONE_DATA_BUDGET_BYTES = 3200;
// Tray text stays short; the dialog reads the fuller `names` list from data.
const MILESTONE_BODY_PREVIEW_BYTES = 500;

const MILESTONE_COPY = {
  7: {
    title: 'أهل الذكر — ٧ أيام متواصلة 🎉',
    lead: 'تهانينا لمن أتمّ ٧ أيام متواصلة',
  },
  30: {
    title: 'أهل الذكر — ٣٠ يومًا متواصلًا 🎉',
    lead: 'تهانينا لمن أتمّ ٣٠ يومًا متواصلًا',
  },
  90: {
    title: 'أهل الذكر — ٩٠ يومًا متواصلًا 🎉',
    lead: 'تهانينا لمن أتمّ ٩٠ يومًا متواصلًا',
  },
};

// Users whose streak is exactly 7, 30, or 90, across every challenge plus
// salawat. One person appears once per milestone even if several challenges
// landed on it the same day. The display name matches the snapshot: nickname
// (trimmed to 20) or the public id. A real nickname wins over the id fallback.
function exactMilestoneHits({ challenges, salawatStreaks } = {}) {
  const byDay = new Map(NOTIFY_STREAK_DAYS.map(day => [day, new Map()]));

  const consider = (uid, streak, nickname) => {
    if (typeof uid !== 'string' || uid.length === 0) return;
    if (typeof streak !== 'number' || !Number.isInteger(streak)) return;
    const bucket = byDay.get(streak);
    if (!bucket) return;
    const name = displayName(uid, nickname);
    if (!name) return;
    const existing = bucket.get(uid);
    if (!existing) {
      bucket.set(uid, { uid, name });
      return;
    }
    const pub = publicId(uid);
    if (existing.name === pub && name !== pub) existing.name = name;
  };

  const challengeMap = challenges && typeof challenges === 'object' ? challenges : {};
  for (const key of CHALLENGE_KEYS) {
    if (key === 'salawat') continue;
    const users = challengeMap[key];
    if (!Array.isArray(users)) continue;
    for (const user of users) {
      if (!user || typeof user !== 'object') continue;
      consider(user.uid, user.streak, user.nickname);
    }
  }

  if (salawatStreaks && typeof salawatStreaks === 'object') {
    for (const [uid, value] of Object.entries(salawatStreaks)) {
      if (typeof value === 'number') consider(uid, value, '');
      else if (value && typeof value === 'object') consider(uid, value.streak, value.nickname);
    }
  }

  const hits = {};
  for (const day of NOTIFY_STREAK_DAYS) {
    hits[day] = [...byDay.get(day).values()].sort(
      (a, b) => a.name.localeCompare(b.name, 'en') || a.uid.localeCompare(b.uid),
    );
  }
  return hits;
}

function sentUidSet(sentByDay, day) {
  const raw = sentByDay && (sentByDay[day] ?? sentByDay[String(day)]);
  if (!raw) return new Set();
  if (raw instanceof Set) return raw;
  if (Array.isArray(raw)) return new Set(raw);
  if (typeof raw === 'object') return new Set(Object.keys(raw).filter(key => raw[key]));
  return new Set();
}

function previewBody(lead, names) {
  const prefix = `${lead}: `;
  let body = prefix;
  let truncated = false;
  for (let i = 0; i < names.length; i++) {
    const sep = i === 0 ? '' : '، ';
    const next = body + sep + names[i];
    if (Buffer.byteLength(next, 'utf8') > MILESTONE_BODY_PREVIEW_BYTES) {
      truncated = true;
      break;
    }
    body = next;
  }
  return truncated ? `${body} …` : body;
}

function dataMapBytes(data) {
  let total = 0;
  for (const [key, value] of Object.entries(data)) {
    total += Buffer.byteLength(key, 'utf8') + Buffer.byteLength(String(value), 'utf8');
  }
  return total;
}

function milestoneData(title, body, days, names, omitted) {
  const data = {
    title,
    body,
    notification_type: MILESTONE_NOTIF_TYPE,
    milestone_days: String(days),
    names: JSON.stringify(names),
  };
  if (omitted > 0) data.names_omitted = String(omitted);
  return data;
}

// One FCM message per milestone that still has someone to name. Empty
// milestones are omitted. `names` is a JSON array string (FCM data values are
// strings). People who do not fit the payload stay out of `uids` so the caller
// can notify them on a later run instead of dropping them.
function buildMilestoneMessages(hits) {
  const messages = [];
  for (const days of NOTIFY_STREAK_DAYS) {
    const people = ((hits && hits[days]) || []).filter(
      person => person && typeof person.uid === 'string' && person.uid
        && typeof person.name === 'string' && person.name,
    );
    if (people.length === 0) continue;
    const copy = MILESTONE_COPY[days];
    const keptNames = [];
    const keptUids = [];
    for (const person of people) {
      const nextNames = keptNames.concat(person.name);
      const omitted = people.length - nextNames.length;
      const body = previewBody(copy.lead, nextNames);
      const data = milestoneData(copy.title, body, days, nextNames, omitted);
      if (dataMapBytes(data) > MILESTONE_DATA_BUDGET_BYTES) break;
      keptNames.push(person.name);
      keptUids.push(person.uid);
    }
    if (keptNames.length === 0) continue;
    const omitted = people.length - keptNames.length;
    const body = previewBody(copy.lead, keptNames);
    messages.push({
      days,
      topic: MILESTONE_NOTIF_TOPIC,
      notification: { title: copy.title, body },
      data: milestoneData(copy.title, body, days, keptNames, omitted),
      uids: keptUids,
      omitted,
    });
  }
  return messages;
}

// Drop people already recorded for this date + milestone. A same-day re-run
// with the same sent set produces no messages.
function milestoneMessagesToSend(hits, sentByDay = {}) {
  const pending = {};
  for (const day of NOTIFY_STREAK_DAYS) {
    const sent = sentUidSet(sentByDay, day);
    pending[day] = ((hits && hits[day]) || []).filter(person => person && !sent.has(person.uid));
  }
  return buildMilestoneMessages(pending);
}

function milestoneNotifPath(dateStr, days, uid) {
  return `${MILESTONE_NOTIF_ROOT}/${dateStr}/${days}/${uid}`;
}

module.exports = {
  CHALLENGE_KEYS,
  MILESTONES,
  ALLOWED_ENTRY_FIELDS,
  FORBIDDEN_KEYS,
  NOTIFY_STREAK_DAYS,
  MILESTONE_NOTIF_TYPE,
  MILESTONE_NOTIF_TOPIC,
  MILESTONE_NOTIF_ROOT,
  MILESTONE_DATA_BUDGET_BYTES,
  cairoDateStr,
  publicId,
  publicCountryCode,
  bucketByMilestone,
  salawatStreaksFromPlayers,
  buildSnapshot,
  validateSnapshot,
  exactMilestoneHits,
  buildMilestoneMessages,
  milestoneMessagesToSend,
  milestoneNotifPath,
};

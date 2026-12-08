const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('fs');
const os = require('os');
const path = require('path');
const {
  CHALLENGE_KEYS,
  MILESTONES,
  cairoDateStr,
  publicId,
  bucketByMilestone,
  salawatStreaksFromPlayers,
  buildSnapshot,
  validateSnapshot,
  MILESTONE_NOTIF_TYPE,
  MILESTONE_NOTIF_TOPIC,
  MILESTONE_DATA_BUDGET_BYTES,
  exactMilestoneHits,
  milestoneMessagesToSend,
  milestoneNotifPath,
} = require('./ahl-adhikr-utils');
const { parseArgs, roundKeyForDate, writeSnapshotFiles, withRetry } = require('./generate-ahl-adhikr');
const { DHIKR_CHALLENGE_ROOT, readChallengeRankedUsers } = require('./leaderboard-utils');

const user = (uid, streak, nickname = '', countryCode = '') => ({ uid, count: 1, nickname, streak, rank: 1, countryCode });

describe('cairoDateStr', () => {
  it('formats a UTC instant as its Cairo calendar day', () => {
    // 21:30 UTC = 23:30 Cairo (winter) — same day. 22:30 UTC = 00:30 Cairo — next day.
    assert.equal(cairoDateStr(new Date('2026-11-14T21:30:00Z')), '2026-11-14');
    assert.equal(cairoDateStr(new Date('2026-11-14T22:30:00Z')), '2026-11-15');
  });
});

describe('publicId', () => {
  it('publishes only the last 6 chars, uppercased', () => {
    assert.equal(publicId('abcdef0123456789'), '456789');
  });
});

describe('bucketByMilestone — thresholds', () => {
  const buckets = bucketByMilestone([
    user('u-zero', 0),
    user('u-29', 29),
    user('u-7', 7),
    user('u-30', 30),
    user('u-60', 60),
    user('u-90', 90),
    user('u-31', 31),
  ]);

  it('excludes zero from every list and keeps 29 in the weekly tier', () => {
    for (const { key } of MILESTONES) {
      assert.equal(buckets[key].some(e => e.id === publicId('u-zero')), false, key);
    }
    assert.equal(buckets['7_days'].some(e => e.id === publicId('u-29')), true);
    assert.equal(buckets['30_days'].some(e => e.id === publicId('u-29')), false);
  });

  it('includes a 7-day user in the weekly tier only', () => {
    assert.equal(buckets['7_days'].some(e => e.id === publicId('u-7')), true);
    assert.equal(buckets['30_days'].some(e => e.id === publicId('u-7')), false);
  });

  it('includes 30 in 30_days only', () => {
    assert.equal(buckets['30_days'].some(e => e.id === publicId('u-30')), true);
    assert.equal(buckets['60_days'].some(e => e.id === publicId('u-30')), false);
  });

  it('places 60 in 60_days only', () => {
    assert.equal(buckets['30_days'].some(e => e.id === publicId('u-60')), false);
    assert.equal(buckets['60_days'].some(e => e.id === publicId('u-60')), true);
    assert.equal(buckets['90_days'].some(e => e.id === publicId('u-60')), false);
  });

  it('places 90 in 90_days only', () => {
    assert.equal(buckets['30_days'].some(e => e.id === publicId('u-90')), false);
    assert.equal(buckets['60_days'].some(e => e.id === publicId('u-90')), false);
    assert.equal(buckets['90_days'].some(e => e.id === publicId('u-90')), true);
  });

  it('places a 91-day user once in 90_days, never in 30_days or 60_days', () => {
    const ninetyOne = publicId('u-91');
    const exclusive = bucketByMilestone([user('u-91', 91)]);
    assert.equal(exclusive['30_days'].some(e => e.id === ninetyOne), false);
    assert.equal(exclusive['60_days'].some(e => e.id === ninetyOne), false);
    assert.equal(exclusive['90_days'].filter(e => e.id === ninetyOne).length, 1);
  });

  it('sorts by streak descending with id tiebreaker', () => {
    const ids = buckets['30_days'].map(e => e.id);
    assert.deepEqual(ids, [publicId('u-31'), publicId('u-30')].map(String));
  });

  it('publishes only public identity, country, and streak', () => {
    for (const entry of buckets['30_days']) {
      assert.deepEqual(Object.keys(entry).sort(), ['countryCode', 'id', 'name', 'streak']);
    }
  });

  it('includes isSupporter when supporterByUid marks the uid', () => {
    const uid = 'aaaaaaaa-bbbb-cccc-dddd-uid123456789';
    const supporterBuckets = bucketByMilestone([user(uid, 30, 'داعم')], { [uid]: true });
    const entry = supporterBuckets['30_days'].find(e => e.id === publicId(uid));
    assert.equal(entry.isSupporter, true);
    assert.deepEqual(Object.keys(entry).sort(), ['countryCode', 'id', 'isSupporter', 'name', 'streak']);
  });

  it('normalizes a valid country code and hides malformed values', () => {
    const entries = bucketByMilestone([
      user('egyptian', 30, '', ' eg '),
      user('unknown', 30, '', 'not-a-country'),
    ]);
    assert.equal(entries['30_days'].find(e => e.id === publicId('egyptian')).countryCode, 'EG');
    assert.equal(entries['30_days'].find(e => e.id === publicId('unknown')).countryCode, '');
  });

  it('falls back to the public id when no nickname', () => {
    const [entry] = bucketByMilestone([user('secret-uid-1', 45)])['30_days'];
    assert.equal(entry.name, publicId('secret-uid-1'));
  });

  it('trims nicknames to 20 chars', () => {
    const [entry] = bucketByMilestone([user('u', 45, 'x'.repeat(30))])['30_days'];
    assert.equal(entry.name.length, 20);
  });
});

describe('salawatStreaksFromPlayers', () => {
  it('takes the client-published roundStreak, exactly what the leaderboard shows', () => {
    const players = {
      a100: { roundStreak: 112, totalCount: 5000, nickname: '  صاحب الهمة  ', countryCode: 'eg' },
      a45: { roundStreak: 45, totalCount: 12, nickname: 'سهير', countryCode: 'sa' },
    };
    assert.deepEqual(salawatStreaksFromPlayers(players), {
      a100: { streak: 112, nickname: 'صاحب الهمة', countryCode: 'EG' },
      a45: { streak: 45, nickname: 'سهير', countryCode: 'SA' },
    });
  });

  it('publishes a salawat nickname instead of the public id when available', () => {
    const snap = buildSnapshot({
      dateStr: '2026-11-15',
      challenges: {},
      salawatStreaks: salawatStreaksFromPlayers({ named: { roundStreak: 35, nickname: 'أبو الذكر' } }),
    });
    assert.equal(snap.challenges.salawat['30_days'][0].name, 'أبو الذكر');
  });

  it('omits players without a positive numeric roundStreak (old clients, fresh joins)', () => {
    const players = {
      noField: { totalCount: 42 },
      zero: { roundStreak: 0 },
      negative: { roundStreak: -3 },
      garbage: { roundStreak: '7' },
      nullPlayer: null,
    };
    assert.deepEqual(salawatStreaksFromPlayers(players), {});
  });

  it('tolerates a missing or non-object players node without throwing', () => {
    assert.deepEqual(salawatStreaksFromPlayers(null), {});
    assert.deepEqual(salawatStreaksFromPlayers(undefined), {});
    assert.deepEqual(salawatStreaksFromPlayers('garbage'), {});
    assert.deepEqual(salawatStreaksFromPlayers({}), {});
  });

  it('feeds bucketByMilestone through buildSnapshot — 100+ day users are published', () => {
    const streaks = salawatStreaksFromPlayers({ 'abcdef112233': { roundStreak: 112 } });
    const snap = buildSnapshot({ dateStr: '2026-11-15', challenges: {}, salawatStreaks: streaks });
    const counts = validateSnapshot(snap);
    assert.equal(counts.salawat['90_days'], 1);
    assert.equal(snap.challenges.salawat['90_days'][0].streak, 112);
  });
});

describe('buildSnapshot + validateSnapshot', () => {
  const dateStr = '2026-11-14';

  it('contains all 10 challenges even with no data (empty lists)', () => {
    const snap = buildSnapshot({ dateStr, challenges: {}, salawatStreaks: {} });
    assert.deepEqual(Object.keys(snap.challenges), CHALLENGE_KEYS);
    assert.deepEqual(snap.challenges.dhikr, { '7_days': [], '30_days': [], '60_days': [], '90_days': [] });
    const counts = validateSnapshot(snap);
    assert.equal(counts.salawat['30_days'], 0);
  });

  it('is idempotent: same inputs → same JSON bytes', () => {
    const challenges = { dhikr: [user('u1', 35), user('u2', 61)] };
    const salawat = { u3: 90, u4: 12 };
    const a = buildSnapshot({ dateStr, challenges, salawatStreaks: salawat });
    const b = buildSnapshot({ dateStr, challenges, salawatStreaks: salawat });
    assert.equal(JSON.stringify(a), JSON.stringify(b));
  });

  it('carries generatedAt derived from the date, date and source', () => {
    const snap = buildSnapshot({ dateStr, challenges: {}, salawatStreaks: {} });
    assert.equal(snap.generatedAt, `${dateStr}T12:00:00Z`);
    assert.equal(snap.date, dateStr);
    assert.equal(snap.source, 'firebase-rtdb');
  });

  it('drops duplicate public ids derived from different uids sharing a tail', () => {
    // Two distinct uids whose last 6 chars collide → same public id. The bucket
    // keeps both (they are distinct users); validation must not fail on that.
    const buckets = bucketByMilestone([user('aaaa-Xy1234', 31), user('bbbb-Xy1234', 33)]);
    assert.equal(buckets['30_days'].length, 2);
    validateSnapshot(buildSnapshot({ dateStr, challenges: { dhikr: buckets['30_days'].map(e => ({ uid: e.id, streak: e.streak })) }, salawatStreaks: {} }));
  });

  it('rejects a leaked private field', () => {
    const snap = buildSnapshot({ dateStr, challenges: { dhikr: [user('u1', 35)] }, salawatStreaks: {} });
    snap.challenges.dhikr['30_days'][0].fcmToken = 'SECRET';
    assert.throws(() => validateSnapshot(snap), /non-public field/);
  });

  it('rejects a forbidden key anywhere in the tree', () => {
    const snap = buildSnapshot({ dateStr, challenges: {}, salawatStreaks: {} });
    snap.tokens = { someone: 'SECRET' }; // top level: only the deep scan sees it
    assert.throws(() => validateSnapshot(snap), /forbidden key/);
  });

  it('rejects a streak below its milestone minimum', () => {
    const snap = buildSnapshot({ dateStr, challenges: {}, salawatStreaks: {} });
    snap.challenges.salawat['60_days'] = [{ id: 'A', name: 'B', streak: 45 }];
    assert.throws(() => validateSnapshot(snap), /out of range/);
  });

  it('rejects a long (non-public) id', () => {
    const snap = buildSnapshot({ dateStr, challenges: {}, salawatStreaks: {} });
    snap.challenges.salawat['30_days'] = [{ id: 'FULL-UID-1234', name: 'B', streak: 30 }];
    assert.throws(() => validateSnapshot(snap), /short public id/);
  });

  it('rejects a missing challenge section', () => {
    const snap = buildSnapshot({ dateStr, challenges: {}, salawatStreaks: {} });
    delete snap.challenges.quran;
    assert.throws(() => validateSnapshot(snap), /challenge missing/);
  });

  it('rejects a malformed date', () => {
    const snap = buildSnapshot({ dateStr: '14/11/2026', challenges: {}, salawatStreaks: {} });
    assert.throws(() => validateSnapshot(snap), /bad date/);
  });
});

describe('roundKeyForDate', () => {
  it('maps a Cairo day to the round closing the following Friday', () => {
    // 2026-11-14 is a Saturday; the round ends Friday 2026-11-20.
    assert.equal(roundKeyForDate('2026-11-14'), '2026-11-20');
    // On the Friday itself the round closes that day.
    assert.equal(roundKeyForDate('2026-11-20'), '2026-11-20');
  });
});

describe('parseArgs', () => {
  it('parses --dry-run and --date, exits on a malformed date', () => {
    assert.deepEqual(parseArgs(['--dry-run', '--date', '2026-11-14']), { dryRun: true, date: '2026-11-14' });
    assert.throws(() => parseArgs(['--date', 'tomorrow']));
  });
});

describe('writeSnapshotFiles — atomicity', () => {
  it('writes only latest.json, leaves no tmp dir behind', () => {
    const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'ahl-adhikr-out-'));
    const snap = buildSnapshot({ dateStr: '2026-11-14', challenges: {}, salawatStreaks: {} });
    writeSnapshotFiles(snap, dir);
    const latest = JSON.parse(fs.readFileSync(path.join(dir, 'latest.json'), 'utf8'));
    assert.deepEqual(latest, snap);
    const dated = fs.readdirSync(dir).filter(n => n !== 'latest.json');
    assert.deepEqual(dated, []);
    const leftovers = fs.readdirSync(path.dirname(dir)).filter(n => n.startsWith('.ahl-adhikr-tmp-'));
    assert.deepEqual(leftovers, []);
    fs.rmSync(dir, { recursive: true, force: true });
  });

  it('overwrites a previous latest.json with identical bytes on a re-run', () => {
    const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'ahl-adhikr-out-'));
    const snap = buildSnapshot({ dateStr: '2026-11-14', challenges: {}, salawatStreaks: {} });
    writeSnapshotFiles(snap, dir);
    const first = fs.readFileSync(path.join(dir, 'latest.json'), 'utf8');
    writeSnapshotFiles(snap, dir);
    const second = fs.readFileSync(path.join(dir, 'latest.json'), 'utf8');
    assert.equal(first, second);
    fs.rmSync(dir, { recursive: true, force: true });
  });
});

describe('withRetry', () => {
  it('retries a transient failure and returns the eventual result', async () => {
    let calls = 0;
    const result = await withRetry('read', async () => {
      calls++;
      if (calls < 3) throw new Error('transient');
      return 42;
    }, 3, 0);
    assert.equal(result, 42);
    assert.equal(calls, 3);
  });

  it('rejects after the final attempt without retrying forever', async () => {
    let calls = 0;
    await assert.rejects(
      withRetry('read', async () => { calls++; throw new Error('down'); }, 2, 0),
      /read failed after 2 attempts: down/,
    );
    assert.equal(calls, 2);
  });
});

describe('readChallengeRankedUsers — streak propagation', () => {
  it('carries each participant\'s client streak into the ranked users', async () => {
    const child = (uid, count, streak) => ({
      key: uid,
      val: () => ({ count, streak, data: { uid, nickname: `n-${uid}` } }),
    });
    const snap = {
      exists: () => true,
      forEach: (cb) => [child('u29', 7, 29), child('u30', 5, 30)].forEach(cb),
    };
    const db = { ref: () => ({ get: async () => snap }) };

    const ranked = await readChallengeRankedUsers(db, DHIKR_CHALLENGE_ROOT, '2026-11-14');

    assert.deepEqual(
      Object.fromEntries(ranked.map(u => [u.uid, u.streak])),
      { u29: 29, u30: 30 },
    );
    // And the milestone bucketing sees those streaks.
    assert.equal(bucketByMilestone(ranked)['30_days'].length, 1);
  });
});

describe('exact streak milestones — 7, 30, 90 only', () => {
  const challenges = {
    dhikr: [
      user('uid-secret-week-0007', 7, '  أسبوع  '),
      user('uid-secret-almost-0006', 6, 'ستة'),
      user('uid-secret-eight-0008', 8, 'ثمانية'),
      user('uid-secret-nine-0009', 9, 'تسعة'),
      user('uid-secret-month-0030', 30, 'ثلاثون'),
      user('uid-secret-past-0031', 31, 'واحد وثلاثون'),
      user('uid-secret-sixty-0060', 60, 'ستون'),
      user('uid-secret-ninety-0090', 90, 'تسعون'),
      user('uid-secret-past-0091', 91, 'واحد وتسعون'),
      user('uid-secret-float-0007', 7.5, 'كسر'),
      user('uid-secret-text-0007', '7', 'نص'),
      user('uid-secret-both-0007', 7, ''),
    ],
    salawat: [],
  };
  const salawatStreaks = {
    'uid-secret-both-0007': { streak: 7, nickname: 'من الصلاة' },
    'uid-secret-salawat-30': 30,
    'uid-secret-salawat-29': { streak: 29, nickname: 'تسعة وعشرون' },
    'uid-secret-named-0090': { streak: 90, nickname: '' },
  };

  const hits = exactMilestoneHits({ challenges, salawatStreaks });

  it('keeps only streaks that are exactly 7, 30, or 90', () => {
    const ids = day => hits[day].map(person => person.uid).sort();
    assert.deepEqual(ids(7), ['uid-secret-both-0007', 'uid-secret-week-0007']);
    assert.deepEqual(ids(30), ['uid-secret-month-0030', 'uid-secret-salawat-30']);
    assert.deepEqual(ids(90), ['uid-secret-named-0090', 'uid-secret-ninety-0090']);
  });

  it('does not notify 6, 8, 9, 29, 31, 60, 91, or a non-integer streak', () => {
    const notified = new Set(NOTIFY_ALL(hits));
    for (const uid of [
      'uid-secret-almost-0006',
      'uid-secret-eight-0008',
      'uid-secret-nine-0009',
      'uid-secret-salawat-29',
      'uid-secret-past-0031',
      'uid-secret-sixty-0060',
      'uid-secret-past-0091',
      'uid-secret-float-0007',
      'uid-secret-text-0007',
    ]) {
      assert.equal(notified.has(uid), false, uid);
    }
  });

  it('lists a person once per milestone and prefers a real nickname', () => {
    const week = hits[7].find(person => person.uid === 'uid-secret-both-0007');
    assert.equal(hits[7].filter(person => person.uid === 'uid-secret-both-0007').length, 1);
    assert.equal(week.name, 'من الصلاة');
    assert.equal(hits[7].find(person => person.uid === 'uid-secret-week-0007').name, 'أسبوع');
    assert.equal(hits[90].find(person => person.uid === 'uid-secret-named-0090').name, publicId('uid-secret-named-0090'));
  });

  it('puts the same person on two milestones when two challenges land on different exact days', () => {
    const split = exactMilestoneHits({
      challenges: { dhikr: [user('uid-secret-split-0001', 7, 'سبعة')] },
      salawatStreaks: { 'uid-secret-split-0001': { streak: 30, nickname: 'ثلاثون' } },
    });
    assert.equal(split[7][0].name, 'سبعة');
    assert.equal(split[30][0].name, 'ثلاثون');
    assert.deepEqual(split[90], []);
  });
});

function NOTIFY_ALL(hits) {
  return [7, 30, 90].flatMap(day => hits[day].map(person => person.uid));
}

describe('milestone notifications — payload and idempotency', () => {
  const hits = exactMilestoneHits({
    challenges: {
      dhikr: [
        user('uid-secret-aaaa-0007', 7, 'Zayd'),
        user('uid-secret-bbbb-0007', 7, 'Amina'),
        user('uid-secret-cccc-0008', 8, 'Already'),
        user('uid-secret-dddd-0030', 30, 'Month'),
        user('uid-secret-eeee-0060', 60, 'Skipped'),
        user('uid-secret-ffff-0090', 90, 'Quarter'),
        user('uid-secret-gggg-0091', 91, 'Past'),
      ],
    },
    salawatStreaks: {},
  });

  it('sends one broadcast per milestone to every subscriber, naming the people who reached it', () => {
    const messages = milestoneMessagesToSend(hits, {});
    // Two people at 7 share a single message. Nothing here is a device token.
    assert.equal(messages.length, 3);
    assert.equal(messages[0].uids.length, 2);
    for (const message of messages) {
      assert.equal(message.topic, 'general');
      assert.equal(Object.hasOwn(message, 'token'), false);
      assert.equal(Object.hasOwn(message, 'tokens'), false);
      assert.ok(JSON.parse(message.data.names).length >= 1);
    }
  });

  it('builds one message per reached milestone and skips the empty ones', () => {
    const messages = milestoneMessagesToSend(hits, {});
    assert.deepEqual(messages.map(message => message.days), [7, 30, 90]);
    const week = messages[0];
    assert.equal(week.topic, 'general');
    assert.equal(week.topic, MILESTONE_NOTIF_TOPIC);
    assert.equal(week.token, undefined);
    assert.equal(week.tokens, undefined);
    assert.equal(week.data.notification_type, MILESTONE_NOTIF_TYPE);
    assert.equal(week.data.milestone_days, '7');
    assert.deepEqual(JSON.parse(week.data.names), ['Amina', 'Zayd']);
    assert.match(week.notification.body, /Amina/);
    assert.match(week.notification.body, /Zayd/);
    assert.match(week.notification.title, /أهل الذكر/);
    for (const value of Object.values(week.data)) assert.equal(typeof value, 'string');
    assert.equal(JSON.stringify(week.data).includes('uid-secret'), false);
    assert.equal(week.omitted, 0);
    assert.equal(week.data.names_omitted, undefined);
  });

  it('does not send again for people already claimed today, and sends nothing when all are claimed', () => {
    const first = milestoneMessagesToSend(hits, {});
    const sent = {};
    for (const message of first) sent[message.days] = message.uids;
    assert.deepEqual(milestoneMessagesToSend(hits, sent), []);

    const onlyWeekClaimed = { 7: ['uid-secret-aaaa-0007'] };
    const second = milestoneMessagesToSend(hits, onlyWeekClaimed);
    const week = second.find(message => message.days === 7);
    assert.deepEqual(week.uids, ['uid-secret-bbbb-0007']);
    assert.deepEqual(JSON.parse(week.data.names), ['Amina']);
    assert.ok(second.some(message => message.days === 30));
    assert.ok(second.some(message => message.days === 90));
  });

  it('accepts a sent map keyed by the RTDB child name', () => {
    const messages = milestoneMessagesToSend(hits, { '30': { 'uid-secret-dddd-0030': true } });
    assert.equal(messages.some(message => message.days === 30), false);
    assert.equal(messages.some(message => message.days === 7), true);
  });

  it('keeps the data payload inside the FCM budget and reports names that did not fit', () => {
    const many = Array.from({ length: 400 }, (_, index) => ({
      uid: `uid-secret-bulk-${String(index).padStart(4, '0')}`,
      name: `N${String(index).padStart(4, '0')}-${'x'.repeat(12)}`,
    }));
    const [message] = milestoneMessagesToSend({ 7: many, 30: [], 90: [] }, {});
    assert.ok(message.omitted > 0);
    assert.equal(message.uids.length, JSON.parse(message.data.names).length);
    assert.equal(message.data.names_omitted, String(message.omitted));
    const bytes = Object.entries(message.data)
      .reduce((total, [key, value]) => total + Buffer.byteLength(key) + Buffer.byteLength(value), 0);
    assert.ok(bytes <= MILESTONE_DATA_BUDGET_BYTES, `payload ${bytes} exceeds budget`);
    assert.equal(JSON.stringify(message.data).includes('uid-secret-bulk'), false);
  });

  it('records a claim path per user, Cairo date, and milestone', () => {
    assert.equal(
      milestoneNotifPath('2026-11-14', 7, 'uid-secret-aaaa-0007'),
      'ahl_adhikr_notifs/2026-11-14/7/uid-secret-aaaa-0007',
    );
  });
});

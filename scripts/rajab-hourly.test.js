'use strict';

const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const {
  RAJAB_NAME_CAP,
  ledgerKeyKhatma,
  ledgerKeyBaqara,
  pruneRajabLedger,
  formatRajabBatchBody,
  dedupeNamesInHour,
  planRajabHourlyRun,
  flattenRajabCompletions,
  countCompletionsForDate,
  canonicalDailyType,
  buildFinishersSnapshot,
  buildSadaqaCommunityTotals,
  KHATMA_SEASON_TYPE,
} = require('./rajab-hourly-utils');

describe('rajab hourly utils', () => {
  it('canonicalDaily maps legacy khatma+date to khatmaWird', () => {
    assert.equal(canonicalDailyType(KHATMA_SEASON_TYPE, '2026-12-14'), 'khatmaWird');
    assert.equal(canonicalDailyType(KHATMA_SEASON_TYPE, '1:2026-11-01:2026-12-10'), null);
    assert.equal(canonicalDailyType('albaqara', '2026-12-14'), 'baqara');
  });

  it('buildFinishersSnapshot dedupes by uid newest first', () => {
    const uid = 'u'.repeat(64);
    const rows = [
      {
        type: 'khatmaWird',
        periodKey: '2026-12-14',
        uid,
        name: 'قديم',
        country: 'eg',
        at: 1,
      },
      {
        type: KHATMA_SEASON_TYPE,
        periodKey: '2026-12-14',
        uid: 'v'.repeat(64),
        name: 'من قديم',
        country: 'SA',
        at: 2,
      },
      {
        type: 'khatmaWird',
        periodKey: '2026-12-14',
        uid,
        name: 'جديد',
        country: 'EG',
        at: 99,
      },
    ];
    const { finishers, khatmaFinishers } = buildFinishersSnapshot(rows, '2026-12-14');
    assert.equal(finishers.khatmaWird.length, 2);
    assert.equal(finishers.khatmaWird[0].name, 'جديد');
    assert.deepEqual(khatmaFinishers, finishers.khatmaWird);
  });

  it('flattenRajabCompletions reads nested tree', () => {
    const rows = flattenRajabCompletions({
      baqara: {
        '2026-12-13': {
          u1: { name: 'أحمد', country: 'EG', at: 1 },
        },
      },
    });
    assert.equal(rows.length, 1);
    assert.equal(rows[0].type, 'baqara');
  });

  it('counts today completions per type', () => {
    const rows = [
      { type: 'baqara', periodKey: '2026-12-13', uid: 'a', name: 'x', country: 'EG', at: 1 },
      { type: 'baqara', periodKey: '2026-12-13', uid: 'b', name: 'y', country: 'EG', at: 1 },
      { type: 'salawat1000', periodKey: '2026-12-12', uid: 'c', name: 'z', country: 'EG', at: 1 },
    ];
    const counts = countCompletionsForDate(rows, '2026-12-13');
    assert.equal(counts.baqara, 2);
    assert.equal(counts.salawat1000, 0);
  });

  it('counts deed types (sadaqah/silatRahim) per date and ignores stale dates', () => {
    const rows = [
      { type: 'sadaqah', periodKey: '2026-12-13', uid: 'a', name: 'x', country: 'EG', at: 1 },
      { type: 'sadaqah', periodKey: '2026-12-14', uid: 'b', name: 'y', country: 'EG', at: 1 },
      { type: 'silatRahim', periodKey: '2026-12-13', uid: 'c', name: 'z', country: 'SA', at: 2 },
    ];
    const counts = countCompletionsForDate(rows, '2026-12-13');
    assert.equal(counts.sadaqah, 1);
    assert.equal(counts.silatRahim, 1);
    const { finishers } = buildFinishersSnapshot(rows, '2026-12-13');
    assert.equal(finishers.sadaqah.length, 1);
    const { publicId } = require('./ahl-adhikr-utils');
    assert.equal(finishers.sadaqah[0].name, publicId('a'));
    assert.notEqual(finishers.sadaqah[0].name, 'x');
    assert.equal(finishers.silatRahim[0].country, 'SA');
  });

  it('buildSadaqaCommunityTotals sums today and hijri month without exposing per-person amounts', () => {
    const date = '2026-12-13';
    const rows = [
      { type: 'sadaqah', periodKey: date, uid: 'a', name: 'A1', country: 'EG', at: 1, amount: 100 },
      { type: 'sadaqah', periodKey: date, uid: 'b', name: 'B2', country: 'SA', at: 2, amount: 250 },
      { type: 'sadaqah', periodKey: '2026-12-10', uid: 'a', name: 'A1', country: 'EG', at: 1, amount: 50 },
      { type: 'sadaqah', periodKey: date, uid: 'c', name: 'C3', country: 'EG', at: 3, amount: 0 },
    ];
    const totals = buildSadaqaCommunityTotals(rows, date);
    assert.equal(totals.todayAmount, 350);
    assert.equal(totals.todayDonors, 2);
    assert.equal(totals.monthAmount, 400);
    assert.equal(totals.monthDonors, 2);
    assert.deepEqual(Object.keys(totals), ['todayAmount', 'monthAmount', 'todayDonors', 'monthDonors']);
  });

  it('plan announces deed wirds with deep-link wire', () => {
    const uid = 's'.repeat(64);
    const date = '2026-12-13';
    const rows = [
      { type: 'sadaqah', periodKey: date, uid, name: 'نور', country: 'EG', at: 1 },
      { type: 'silatRahim', periodKey: date, uid: 't'.repeat(64), name: 'منى', country: 'SA', at: 1 },
    ];
    const plan = planRajabHourlyRun({
      lastFcmHourKey: null,
      ledger: {},
      namesSentThisHour: [],
      rows,
      hourKey: '2026-12-13T10',
      cairoDate: date,
    });
    assert.equal(plan.sendFcm, true);
    const wires = plan.messages.map((m) => m.rajabWirdWire);
    assert.ok(wires.includes('sadaqah'));
    assert.ok(wires.includes('silat_rahim'));
    const keys = Object.keys(plan.ledger);
    assert.ok(keys.includes(`${'sadaqah'}:${uid}:${date}`));
    assert.match(plan.messages.find((m) => m.rajabWirdWire === 'sadaqah').title, /ورد الصدقة/);
  });

  it('formatRajabBatchBody caps names and adds وN آخرين', () => {
    const names = ['أ', 'ب', 'ج', 'د', 'ه', 'و'];
    const { body, omitted } = formatRajabBatchBody(names, RAJAB_NAME_CAP);
    assert.equal(omitted, 1);
    assert.match(body, /و1 آخرين/);
  });

  it('dedupeNamesInHour skips names already sent this hour', () => {
    const out = dedupeNamesInHour(['أحمد', 'فاطمة', 'أحمد'], ['فاطمة']);
    assert.deepEqual(out, ['أحمد']);
  });

  it('plan announces khatma once per uid+khatmaId', () => {
    const uid = 'a'.repeat(64);
    const khatmaId = '1:2026-11-01:2026-12-10';
    const key = ledgerKeyKhatma(uid, khatmaId);
    const rows = [
      { type: 'khatma', periodKey: khatmaId, uid, name: 'خالد', country: 'EG', at: 1 },
    ];
    const first = planRajabHourlyRun({
      lastFcmHourKey: null,
      ledger: {},
      namesSentThisHour: [],
      rows,
      hourKey: '2026-12-13T14',
      cairoDate: '2026-12-13',
    });
    assert.equal(first.sendFcm, true);
    const second = planRajabHourlyRun({
      lastFcmHourKey: '2026-12-13T15',
      ledger: first.ledger,
      namesSentThisHour: [],
      rows,
      hourKey: '2026-12-13T15',
      cairoDate: '2026-12-13',
    });
    assert.equal(second.sendFcm, false);
    assert.equal(second.ledger[key], first.ledger[key]);
  });

  it('plan announces baqara at most once per person per day', () => {
    const uid = 'b'.repeat(64);
    const date = '2026-12-13';
    const key = ledgerKeyBaqara(uid, date);
    const rows = [
      { type: 'baqara', periodKey: date, uid, name: 'سارة', country: 'EG', at: 1 },
    ];
    const first = planRajabHourlyRun({
      lastFcmHourKey: null,
      ledger: {},
      namesSentThisHour: [],
      rows,
      hourKey: '2026-12-13T10',
      cairoDate: date,
    });
    assert.equal(first.sendFcm, true);
    const second = planRajabHourlyRun({
      lastFcmHourKey: '2026-12-13T11',
      ledger: first.ledger,
      namesSentThisHour: [],
      rows,
      hourKey: '2026-12-13T11',
      cairoDate: date,
    });
    assert.equal(second.sendFcm, false);
    assert.ok(second.ledger[key]);
  });

  it('plan is idempotent within the same hour per wird', () => {
    const rows = [
      {
        type: 'baqara',
        periodKey: '2026-12-13',
        uid: 'c'.repeat(64),
        name: 'نور',
        country: 'EG',
        at: 1,
      },
    ];
    const hour = '2026-12-13T09';
    const first = planRajabHourlyRun({
      lastFcmHourKey: null,
      ledger: {},
      namesSentThisHour: [],
      rows,
      hourKey: hour,
      cairoDate: '2026-12-13',
    });
    assert.equal(first.sendFcm, true);
    assert.equal(first.messages.length, 1);
    assert.match(first.messages[0].title, /ورد سورة البقرة/);
    assert.match(first.messages[0].body, /نور أتمّه\./);
    const rerun = planRajabHourlyRun({
      lastFcmHourKey: first.lastFcmHourKey,
      ledger: first.ledger,
      namesSentThisHour: first.namesSentThisHour,
      namesSentByWird: first.namesSentByWird,
      wirdFcmSentThisHour: first.wirdFcmSentThisHour,
      namesSentHourKey: first.namesSentHourKey,
      rows,
      hourKey: hour,
      cairoDate: '2026-12-13',
    });
    assert.equal(rerun.sendFcm, false);
    assert.equal(rerun.reason, 'already_sent_this_hour');
  });

  it('plan emits one message per wird in the same hour', () => {
    const date = '2026-12-13';
    const hour = '2026-12-13T12';
    const rows = [
      { type: 'baqara', periodKey: date, uid: 'a'.repeat(64), name: 'أحمد', country: 'EG', at: 1 },
      {
        type: 'salawat1000',
        periodKey: date,
        uid: 'b'.repeat(64),
        name: 'خالد',
        country: 'EG',
        at: 1,
      },
    ];
    const plan = planRajabHourlyRun({
      lastFcmHourKey: null,
      ledger: {},
      namesSentThisHour: [],
      rows,
      hourKey: hour,
      cairoDate: date,
    });
    assert.equal(plan.messages.length, 2);
    assert.equal(plan.messages[0].rajabWirdWire, 'albaqara');
    assert.equal(plan.messages[1].rajabWirdWire, 'salawat_1000');
  });

  it('pruneRajabLedger drops old baqara keys', () => {
    const ledger = {
      'baqara:u:2026-01-01': 1,
      'khatma:u:1:2026-11-01:2026-12-20': 1,
    };
    const pruned = pruneRajabLedger(ledger, '2026-12-13');
    assert.equal(pruned['baqara:u:2026-01-01'], undefined);
    assert.ok(pruned['khatma:u:1:2026-11-01:2026-12-20']);
  });
});
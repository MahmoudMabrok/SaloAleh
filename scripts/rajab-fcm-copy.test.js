'use strict';

const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const {
  formatOthersSuffix,
  formatRajabWirdFcm,
  toArabicDigits,
} = require('./rajab-fcm-copy');

describe('rajab FCM Arabic copy', () => {
  it('toArabicDigits maps western digits', () => {
    assert.equal(toArabicDigits(3), '٣');
    assert.equal(toArabicDigits(11), '١١');
  });

  it('formatOthersSuffix covers singular, dual, and 3+ with آخرين', () => {
    assert.equal(formatOthersSuffix(1), 'وآخر');
    assert.equal(formatOthersSuffix(2), 'وآخران');
    assert.equal(formatOthersSuffix(3), 'و٣ آخرين');
    assert.equal(formatOthersSuffix(10), 'و١٠ آخرين');
    assert.equal(formatOthersSuffix(11), 'و١١ آخرين');
    assert.equal(formatOthersSuffix(23), 'و٢٣ آخرين');
  });

  it('singular finisher names the wird and encourages joining', () => {
    const { title, body, rajabWirdWire } = formatRajabWirdFcm('khatmaWird', ['محمود']);
    assert.equal(title, 'أتمّ ورد الختمة اليوم 🌙');
    assert.equal(body, 'محمود أتمّ ورد الختمة. شاركه الأجر وابدأ وردك الآن');
    assert.equal(rajabWirdWire, 'khatma_wird');
  });

  it('dual finishers use أتمّا and شاركهما', () => {
    const { title, body } = formatRajabWirdFcm('baqara', ['أحمد', 'محمود']);
    assert.equal(title, 'أتمّا ورد سورة البقرة اليوم 🌙');
    assert.equal(body, 'أحمد ومحمود أتمّا ورد سورة البقرة. شاركهما الأجر وابدأ وردك الآن');
  });

  it('three finishers with two names shown uses وآخر', () => {
    const names = ['محمود', 'أحمد', 'فاطمة'];
    const { title, body } = formatRajabWirdFcm('khatmaWird', names);
    assert.equal(title, 'أتمّوا ورد الختمة اليوم 🌙');
    assert.equal(body, 'محمود، أحمد وآخر أتمّوا ورد الختمة. شاركهم الأجر وابدأ وردك الآن');
  });

  it('five finishers match the product example (Mahmoud scope)', () => {
    const names = ['محمود', 'أحمد', 'خالد', 'سارة', 'نور'];
    const { title, body } = formatRajabWirdFcm('khatmaWird', names);
    assert.equal(title, 'أتمّوا ورد الختمة اليوم 🌙');
    assert.equal(
      body,
      'محمود، أحمد و٣ آخرين أتمّوا ورد الختمة. شاركهم الأجر وابدأ وردك الآن',
    );
  });

  it('four finishers with two names uses وآخران', () => {
    const names = ['أ', 'ب', 'ج', 'د'];
    const { body } = formatRajabWirdFcm('salawat1000', names);
    assert.match(body, /وآخران أتمّوا ورد ألف صلاة على النبي ﷺ/);
  });

  it('thirteen finishers uses و١١ آخرًا', () => {
    const names = Array.from({ length: 13 }, (_, i) => `مستخدم${i}`);
    const { body } = formatRajabWirdFcm('adhkarSabah', names);
    assert.match(body, /و١١ آخرين أتمّوا ورد أذكار الصباح/);
  });

  it('season khatma uses distinct phrase', () => {
    const { title, body } = formatRajabWirdFcm('khatmaSeason', ['خالد']);
    assert.equal(title, 'أتمّ ختمة القرآن في رجب اليوم 🌙');
    assert.match(body, /ختمة القرآن في رجب/);
  });
});
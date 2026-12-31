'use strict';

/** Mirrors Arabic copy in app strings (badge/title wording for Rajab wirds). */
const WIRD_FCM_PHRASE = {
  khatmaWird: 'ورد الختمة',
  baqara: 'ورد سورة البقرة',
  salawat1000: 'ورد ألف صلاة على النبي ﷺ',
  adhkarSabah: 'ورد أذكار الصباح',
  adhkarMasa: 'ورد أذكار المساء',
  sadaqah: 'ورد الصدقة',
  silatRahim: 'ورد صلة الرحم',
  qiyamLayl: 'ورد قيام الليل',
  khatmaSeason: 'ختمة القرآن في رجب',
};

/** `RajabWirdId.wire` for deep-link data (`rajab_wird`). */
const ANNOUNCE_TO_RAJAB_WIRE = {
  khatmaWird: 'khatma_wird',
  baqara: 'albaqara',
  salawat1000: 'salawat_1000',
  adhkarSabah: 'adhkar_morning',
  adhkarMasa: 'adhkar_evening',
  sadaqah: 'sadaqah',
  silatRahim: 'silat_rahim',
  qiyamLayl: 'qiyam_layl',
  khatmaSeason: 'khatma_wird',
};

const ARABIC_DIGITS = '٠١٢٣٤٥٦٧٨٩';
const FCM_NAME_CAP = 2;

function toArabicDigits(value) {
  return String(value).replace(/\d/g, (d) => ARABIC_DIGITS[Number(d)]);
}

/** Hidden finishers after the first [FCM_NAME_CAP] names. */
function formatOthersSuffix(othersCount) {
  if (othersCount <= 0) return '';
  if (othersCount === 1) return 'وآخر';
  if (othersCount === 2) return 'وآخران';
  return `و${toArabicDigits(othersCount)} آخرين`;
}

function completVerb(total) {
  if (total === 1) return 'أتمّ';
  if (total === 2) return 'أتمّا';
  return 'أتمّوا';
}

function titleVerb(total) {
  return completVerb(total);
}

/**
 * Completion verb + object pronoun for the wird in the body; the title already
 * names it, so the body must not repeat the phrase. `khatmaSeason` is feminine
 * (ختمة القرآن), the daily phrases are masculine (ورد). In the plural the
 * alif fariqah after waw al-jama'ah drops before the pronoun (أتمّوه).
 */
function completionVerbWithObject(total, announceKey) {
  const pronoun = announceKey === 'khatmaSeason' ? 'ها' : 'ه';
  if (total === 1) return `أتمّ${pronoun}`;
  if (total === 2) return `أتمّا${pronoun}`;
  return `أتمّو${pronoun}`;
}

function shareRewardPhrase(total) {
  if (total === 1) return 'شاركه';
  if (total === 2) return 'شاركهما';
  return 'شاركهم';
}

function formatWhoClause(uniqueNames, nameCap = FCM_NAME_CAP) {
  const shown = uniqueNames.slice(0, nameCap);
  const total = uniqueNames.length;
  const others = Math.max(0, total - shown.length);
  if (total === 1) return shown[0];
  if (total === 2) return `${shown[0]} و${shown[1]}`;
  const suffix = formatOthersSuffix(others);
  const listed = shown.join('، ');
  return suffix ? `${listed} ${suffix}` : listed;
}

/**
 * @param {string} announceKey — daily type or `khatmaSeason`
 * @param {string[]} names
 */
function formatRajabWirdFcm(announceKey, names) {
  const phrase = WIRD_FCM_PHRASE[announceKey];
  if (!phrase) {
    return { title: '', body: '', rajabWirdWire: null };
  }
  const unique = [...new Set(names.map((n) => n.trim()).filter(Boolean))];
  const total = unique.length;
  if (total === 0) {
    return { title: '', body: '', rajabWirdWire: null };
  }
  const who = formatWhoClause(unique);
  const share = shareRewardPhrase(total);
  const title = `${titleVerb(total)} ${phrase} اليوم 🌙`;
  const body = `${who} ${completionVerbWithObject(total, announceKey)}. ${share} الأجر وابدأ وردك الآن`;
  return {
    title,
    body,
    rajabWirdWire: ANNOUNCE_TO_RAJAB_WIRE[announceKey] || null,
  };
}

module.exports = {
  WIRD_FCM_PHRASE,
  ANNOUNCE_TO_RAJAB_WIRE,
  FCM_NAME_CAP,
  toArabicDigits,
  formatOthersSuffix,
  formatRajabWirdFcm,
};
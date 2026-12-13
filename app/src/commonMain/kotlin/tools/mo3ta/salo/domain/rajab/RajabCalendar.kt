package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.ramadan.HijriParts
import tools.mo3ta.salo.platform.HijriCalendarPlatform

/** Rajab is the 7th hijri month; Shaʿbān is the 8th. */
const val HIJRI_MONTH_RAJAB = 7
const val HIJRI_MONTH_SHABAN = 8

/** Rajab and Shaʿbān prep months on the Ramadan-prep screen (separate sections). */
fun isRajabPrepSeason(hijri: HijriParts): Boolean =
    hijri.month == HIJRI_MONTH_RAJAB || hijri.month == HIJRI_MONTH_SHABAN

/** Challenges-hub teaser card — Rajab only. */
fun isRajabMonth(hijri: HijriParts): Boolean = hijri.month == HIJRI_MONTH_RAJAB

fun isShabanMonth(hijri: HijriParts): Boolean = hijri.month == HIJRI_MONTH_SHABAN

fun isShabanMonthOn(today: LocalDate): Boolean =
    isShabanMonth(HijriCalendarPlatform.gregorianToHijri(today))

fun isRajabPrepSeasonOn(today: LocalDate): Boolean =
    isRajabPrepSeason(HijriCalendarPlatform.gregorianToHijri(today))

fun isRajabMonthOn(today: LocalDate): Boolean =
    isRajabMonth(HijriCalendarPlatform.gregorianToHijri(today))

/**
 * Hijri year of the Rajab window that [today] belongs to for prep UX: current Rajab if we are in it,
 * otherwise the Rajab that just ended when we are in Shaʿbān.
 */
fun rajabHijriYearForPrep(today: LocalDate): Int? {
    val hijri = HijriCalendarPlatform.gregorianToHijri(today)
    return when (hijri.month) {
        HIJRI_MONTH_RAJAB -> hijri.year
        HIJRI_MONTH_SHABAN -> hijri.year
        else -> null
    }
}

/** Gregorian date of the last day of Rajab for [hijriYear]. */
fun lastDayOfRajabGregorian(hijriYear: Int): LocalDate {
    val days = HijriCalendarPlatform.daysInHijriMonth(hijriYear, HIJRI_MONTH_RAJAB)
    return HijriCalendarPlatform.hijriToGregorian(HijriParts(hijriYear, HIJRI_MONTH_RAJAB, days))
}

/** First day of Rajab (Gregorian). */
fun firstDayOfRajabGregorian(hijriYear: Int): LocalDate =
    HijriCalendarPlatform.hijriToGregorian(HijriParts(hijriYear, HIJRI_MONTH_RAJAB, 1))

/** First day of Shaʿbān (Gregorian). */
fun firstDayOfShabanGregorian(hijriYear: Int): LocalDate =
    HijriCalendarPlatform.hijriToGregorian(HijriParts(hijriYear, HIJRI_MONTH_SHABAN, 1))

/** Gregorian date of the last day of Shaʿbān for [hijriYear]. */
fun lastDayOfShabanGregorian(hijriYear: Int): LocalDate {
    val days = HijriCalendarPlatform.daysInHijriMonth(hijriYear, HIJRI_MONTH_SHABAN)
    return HijriCalendarPlatform.hijriToGregorian(HijriParts(hijriYear, HIJRI_MONTH_SHABAN, days))
}

/** Hijri year of the upcoming / current Shaʿbān while in Rajab or Shaʿbān prep window. */
fun shabanHijriYearForPrep(today: LocalDate): Int? {
    val hijri = HijriCalendarPlatform.gregorianToHijri(today)
    return when (hijri.month) {
        HIJRI_MONTH_RAJAB,
        HIJRI_MONTH_SHABAN,
        -> hijri.year
        else -> null
    }
}
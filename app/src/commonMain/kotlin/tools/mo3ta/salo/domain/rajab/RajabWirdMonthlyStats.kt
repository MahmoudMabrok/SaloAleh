package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.ramadan.HijriParts
import tools.mo3ta.salo.platform.HijriCalendarPlatform

fun hijriMonthKey(parts: HijriParts): String =
    "${parts.year}-${parts.month.toString().padStart(2, '0')}"

fun hijriMonthKey(year: Int, month: Int): String =
    "$year-${month.toString().padStart(2, '0')}"

fun parseHijriMonthKey(key: String): Pair<Int, Int>? {
    val m = Regex("^(\\d{4})-(\\d{2})$").matchEntire(key.trim()) ?: return null
    val year = m.groupValues[1].toIntOrNull() ?: return null
    val month = m.groupValues[2].toIntOrNull() ?: return null
    if (month !in 1..12) return null
    return year to month
}

fun cairoDateInHijriMonth(date: LocalDate, hijriYear: Int, hijriMonth: Int): Boolean {
    val h = HijriCalendarPlatform.gregorianToHijri(date)
    return h.year == hijriYear && h.month == hijriMonth
}

fun daysInHijriMonth(hijriYear: Int, hijriMonth: Int): Int =
    HijriCalendarPlatform.daysInHijriMonth(hijriYear, hijriMonth)

fun gregorianDatesForHijriMonth(hijriYear: Int, hijriMonth: Int): List<LocalDate> {
    val count = daysInHijriMonth(hijriYear, hijriMonth)
    return (1..count).map { day ->
        HijriCalendarPlatform.hijriToGregorian(HijriParts(hijriYear, hijriMonth, day))
    }
}

fun hijriMonthKeyForPrepMonth(prepMonth: RajabPrepMonth, today: LocalDate): String? {
    val hijri = HijriCalendarPlatform.gregorianToHijri(today)
    return when (prepMonth) {
        RajabPrepMonth.Rajab -> when (hijri.month) {
            HIJRI_MONTH_RAJAB -> hijriMonthKey(hijri.year, HIJRI_MONTH_RAJAB)
            HIJRI_MONTH_SHABAN -> hijriMonthKey(hijri.year, HIJRI_MONTH_RAJAB)
            else -> rajabHijriYearForPrep(today)?.let { hijriMonthKey(it, HIJRI_MONTH_RAJAB) }
        }
        RajabPrepMonth.Shaban -> when (hijri.month) {
            HIJRI_MONTH_SHABAN -> hijriMonthKey(hijri.year, HIJRI_MONTH_SHABAN)
            else -> shabanHijriYearForPrep(today)?.let { hijriMonthKey(it, HIJRI_MONTH_SHABAN) }
        }
    }
}

data class RajabWirdMonthLineStats(
    val wirdId: RajabWirdId,
    val completionDays: Int,
    val longestStreak: Int,
    /** Distinct Mushaf pages this Hijri month; meaningful for [RajabWirdId.KhatmaWird] only. */
    val distinctMushafPages: Int = 0,
)

data class RajabPrepMonthStatsSnapshot(
    val hijriMonthKey: String,
    val hijriYear: Int,
    val hijriMonth: Int,
    val monthDays: Int,
    val perWird: List<RajabWirdMonthLineStats>,
    val daysActive: Int,
    val longestStreakOverall: Int,
    val sadaqaMonthlyTotal: Long = 0L,
)

fun longestStreakInMonth(completedDates: Set<LocalDate>, hijriYear: Int, hijriMonth: Int): Int {
    if (completedDates.isEmpty()) return 0
    val inMonth = completedDates
        .filter { cairoDateInHijriMonth(it, hijriYear, hijriMonth) }
        .map { it.toEpochDays() }
        .sorted()
    if (inMonth.isEmpty()) return 0
    var best = 1
    var run = 1
    for (i in 1 until inMonth.size) {
        if (inMonth[i] == inMonth[i - 1] + 1) {
            run++
        } else {
            best = maxOf(best, run)
            run = 1
        }
    }
    return maxOf(best, run)
}

fun unionDaysActiveInMonth(
    perWirdDates: Map<RajabWirdId, Set<LocalDate>>,
    hijriYear: Int,
    hijriMonth: Int,
): Int =
    perWirdDates.values
        .flatten()
        .filter { cairoDateInHijriMonth(it, hijriYear, hijriMonth) }
        .toSet()
        .size

fun longestStreakOverallInMonth(
    perWirdDates: Map<RajabWirdId, Set<LocalDate>>,
    hijriYear: Int,
    hijriMonth: Int,
): Int {
  val union = perWirdDates.values
        .flatten()
        .filter { cairoDateInHijriMonth(it, hijriYear, hijriMonth) }
        .toSet()
    return longestStreakInMonth(union, hijriYear, hijriMonth)
}

/** Arabic copy for completed days on the month certificate (يوم واحد / يومان / ٣ أيام / ١١ يومًا). */
fun formatRajabWirdCompletionDaysLabel(n: Int): String {
    val mod100 = n % 100
    return when {
        n == 0 -> "${formatIntArabicIndicGrouped(0)} يومًا"
        mod100 in 3..10 -> "${formatIntArabicIndicGrouped(n)} أيام"
        mod100 == 1 && n != 11 -> "يوم واحد"
        mod100 == 2 && n != 12 -> "يومان"
        else -> "${formatIntArabicIndicGrouped(n)} يومًا"
    }
}

fun formatRajabDaysActiveInMonthLabel(active: Int, monthDays: Int): String =
    "${formatIntArabicIndicGrouped(active)} من ${formatIntArabicIndicGrouped(monthDays)} يومًا"

fun formatRajabMonthLongestStreakLabel(n: Int): String {
    val mod100 = n % 100
    return when {
        n <= 0 -> formatIntArabicIndicGrouped(0)
        mod100 == 1 && n != 11 -> "يوم واحد"
        mod100 == 2 && n != 12 -> "يومان متواصلان"
        mod100 in 3..10 -> "${formatIntArabicIndicGrouped(n)} أيام متواصلة"
        else -> "${formatIntArabicIndicGrouped(n)} يومًا متواصلًا"
    }
}

/** True on the last three Hijri days of [hijriYear]/[hijriMonth] (Cairo calendar day). */
fun isInLastThreeDaysOfHijriMonth(today: LocalDate, hijriYear: Int, hijriMonth: Int): Boolean {
    val h = HijriCalendarPlatform.gregorianToHijri(today)
    if (h.year != hijriYear || h.month != hijriMonth) return false
    val daysInMonth = daysInHijriMonth(hijriYear, hijriMonth)
    return h.day >= daysInMonth - 2
}

fun hasHijriMonthEnded(today: LocalDate, hijriYear: Int, hijriMonth: Int): Boolean {
    val h = HijriCalendarPlatform.gregorianToHijri(today)
    if (h.year > hijriYear) return true
    if (h.year == hijriYear && h.month > hijriMonth) return true
    return false
}

/** Unlocked in the last three Hijri days of the prep month, or after that month ends. */
fun isRajabPrepMonthCertificateUnlocked(prepMonth: RajabPrepMonth, today: LocalDate): Boolean {
    val monthKey = hijriMonthKeyForPrepMonth(prepMonth, today) ?: return false
    val (year, month) = parseHijriMonthKey(monthKey) ?: return false
    return isInLastThreeDaysOfHijriMonth(today, year, month) ||
        hasHijriMonthEnded(today, year, month)
}
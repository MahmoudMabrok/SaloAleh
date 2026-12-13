package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.platform.HijriCalendarPlatform

fun khatmaCompletionId(khatmaNumber: Int, start: LocalDate, end: LocalDate): String =
    "$khatmaNumber:${start}:${end}"

/**
 * A completion counts toward Rajab celebration when it happens during Rajab prep season and either
 * the user finished in Hijri Rajab or had targeted the last day of Rajab.
 */
fun qualifiesRajabKhatmaCompletion(
    completionDay: LocalDate,
    end: LocalDate,
    goalDate: LocalDate?,
): Boolean {
    if (!isRajabPrepSeasonOn(completionDay)) return false
    val hijriYear = rajabHijriYearForPrep(completionDay) ?: return false
    val rajabEnd = lastDayOfRajabGregorian(hijriYear)
    val hijriEnd = HijriCalendarPlatform.gregorianToHijri(end)
    val completedInRajab = hijriEnd.month == HIJRI_MONTH_RAJAB && hijriEnd.year == hijriYear
    val goalWasRajabEnd = goalDate == rajabEnd
    return completedInRajab || goalWasRajabEnd
}
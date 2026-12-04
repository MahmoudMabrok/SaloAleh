package tools.mo3ta.salo.platform

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.ramadan.HijriParts

/**
 * Umm al-Qura hijri conversion. Android uses [java.time.chrono.HijrahDate];
 * iOS uses the platform Islamic Umm al-Qura calendar.
 */
expect object HijriCalendarPlatform {
    fun gregorianToHijri(date: LocalDate): HijriParts
    fun hijriToGregorian(parts: HijriParts): LocalDate
    fun daysInHijriMonth(year: Int, month: Int): Int
}
package tools.mo3ta.salo.platform

import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.ramadan.HijriParts

actual object HijriCalendarPlatform {
    private val chronology = HijrahChronology.INSTANCE

    actual fun gregorianToHijri(date: LocalDate): HijriParts {
        val g = java.time.LocalDate.of(date.year, date.monthNumber, date.dayOfMonth)
        val h = chronology.date(g)
        return HijriParts(
            year = h.get(ChronoField.YEAR_OF_ERA),
            month = h.get(ChronoField.MONTH_OF_YEAR),
            day = h.get(ChronoField.DAY_OF_MONTH),
        )
    }

    actual fun hijriToGregorian(parts: HijriParts): LocalDate {
        val h: HijrahDate = chronology.date(parts.year, parts.month, parts.day)
        val g = java.time.LocalDate.from(h)
        return LocalDate(g.year, g.monthValue, g.dayOfMonth)
    }

    actual fun daysInHijriMonth(year: Int, month: Int): Int {
        return chronology.date(year, month, 1).lengthOfMonth()
    }
}
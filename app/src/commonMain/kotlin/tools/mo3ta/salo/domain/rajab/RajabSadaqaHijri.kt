package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.platform.HijriCalendarPlatform

fun rajabHijriMonthForCairoDate(date: LocalDate): RajabHijriMonth {
    val hijri = HijriCalendarPlatform.gregorianToHijri(date)
    return RajabHijriMonth(year = hijri.year, month = hijri.month)
}
package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/** First day index (1-based) of the last-ten section for this Ramadan length. */
fun ramadanLastTenFirstDay(monthLength: Int): Int =
    if (monthLength >= 30) 21 else (monthLength - 9).coerceAtLeast(1)

fun isRamadanLastTenDay(dayOfMonth: Int, monthLength: Int): Boolean =
    dayOfMonth >= ramadanLastTenFirstDay(monthLength)

/** Laylat al-Qadr emphasis: odd nights within the last ten (21, 23, …). */
fun isRamadanOddLastTenNight(dayOfMonth: Int, monthLength: Int): Boolean =
    isRamadanLastTenDay(dayOfMonth, monthLength) && dayOfMonth % 2 == 1

/** Zakat al-Fitr checklist + reminder window: final two Ramadan days. */
fun isRamadanZakatFitrWindow(dayOfMonth: Int, monthLength: Int): Boolean =
    dayOfMonth >= (monthLength - 1).coerceAtLeast(1)

/** Challenges countdown teaser: last [RAMADAN_TEASER_WINDOW_DAYS] days before adjusted Ramadan start. */
const val RAMADAN_TEASER_WINDOW_DAYS = 7

fun ramadanCountdownTeaserDaysUntil(start: LocalDate, today: LocalDate): Int? {
    val days = today.daysUntil(start)
    return days.takeIf { it in 1..RAMADAN_TEASER_WINDOW_DAYS }
}
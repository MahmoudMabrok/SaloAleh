package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalDate
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import tools.mo3ta.salo.platform.HijriCalendarPlatform

enum class RamadanDebugOverride {
    None,
    ForceHidden,
    ForceRamadanDay1,
    /** Fixed demo day for UI previews and screenshot tests. */
    ForceRamadanDay12,
    ForceRamadanDay21,
    ForceRamadanDay29,
    ForceRamadanMid,
    ForceEid,
    /** Challenges entry card in countdown teaser state (screenshots). */
    ForceTeaser,
}

sealed class RamadanSectionPhase {
    data object Hidden : RamadanSectionPhase()
    data class Ramadan(val dayOfMonth: Int, val length: Int, val hijriYear: Int) : RamadanSectionPhase()
    data class Eid(val dayOfShawwal: Int, val hijriYear: Int) : RamadanSectionPhase()
}

data class RamadanWindow(
    val hijriYear: Int,
    val officialStart: LocalDate,
    val adjustedStart: LocalDate,
    val length: Int,
    val adjustedEnd: LocalDate,
    val eidStart: LocalDate,
    val eidEnd: LocalDate,
)

fun officialRamadanStartForGregorianDay(today: LocalDate): HijriParts? {
    val hijri = HijriCalendarPlatform.gregorianToHijri(today)
    return when {
        hijri.month == HIJRI_MONTH_RAMADAN ->
            HijriParts(hijri.year, HIJRI_MONTH_RAMADAN, 1)
        hijri.month == HIJRI_MONTH_SHAWWAL ->
            HijriParts(hijri.year, HIJRI_MONTH_RAMADAN, 1)
        else -> {
            val nextRamadanYear = if (hijri.month < HIJRI_MONTH_RAMADAN) hijri.year else hijri.year + 1
            HijriParts(nextRamadanYear, HIJRI_MONTH_RAMADAN, 1)
        }
    }
}

fun resolveRamadanWindow(
    today: LocalDate,
    startOffsetDays: Int,
    explicitStart: LocalDate?,
): RamadanWindow? {
    val hijriToday = HijriCalendarPlatform.gregorianToHijri(today)
    val hijriYear = when (hijriToday.month) {
        HIJRI_MONTH_RAMADAN -> hijriToday.year
        HIJRI_MONTH_SHAWWAL -> hijriToday.year
        else -> if (hijriToday.month < HIJRI_MONTH_RAMADAN) hijriToday.year else hijriToday.year + 1
    }
    val officialStart = HijriCalendarPlatform.hijriToGregorian(
        HijriParts(hijriYear, HIJRI_MONTH_RAMADAN, 1),
    )
    val adjustedStart = explicitStart ?: officialStart.plus(DatePeriod(days = startOffsetDays))
    val length = HijriCalendarPlatform.daysInHijriMonth(hijriYear, HIJRI_MONTH_RAMADAN)
    val adjustedEnd = adjustedStart.plus(DatePeriod(days = length - 1))
    val eidStart = adjustedEnd.plus(DatePeriod(days = 1))
    val eidEnd = eidStart.plus(DatePeriod(days = 1))
    return RamadanWindow(
        hijriYear = hijriYear,
        officialStart = officialStart,
        adjustedStart = adjustedStart,
        length = length,
        adjustedEnd = adjustedEnd,
        eidStart = eidStart,
        eidEnd = eidEnd,
    )
}

fun ramadanSectionPhase(
    today: LocalDate,
    window: RamadanWindow?,
    debug: RamadanDebugOverride,
): RamadanSectionPhase {
    if (debug == RamadanDebugOverride.ForceHidden) return RamadanSectionPhase.Hidden
    if (debug == RamadanDebugOverride.ForceTeaser) return RamadanSectionPhase.Hidden
    val w = window ?: return RamadanSectionPhase.Hidden
    when (debug) {
        RamadanDebugOverride.ForceRamadanDay1 ->
            return RamadanSectionPhase.Ramadan(1, w.length, w.hijriYear)
        RamadanDebugOverride.ForceRamadanDay12 ->
            return RamadanSectionPhase.Ramadan(12.coerceAtMost(w.length), w.length, w.hijriYear)
        RamadanDebugOverride.ForceRamadanDay21 ->
            return RamadanSectionPhase.Ramadan(21.coerceAtMost(w.length), w.length, w.hijriYear)
        RamadanDebugOverride.ForceRamadanDay29 ->
            return RamadanSectionPhase.Ramadan((w.length - 1).coerceAtLeast(1), w.length, w.hijriYear)
        RamadanDebugOverride.ForceRamadanMid ->
            return RamadanSectionPhase.Ramadan((w.length / 2).coerceAtLeast(1), w.length, w.hijriYear)
        RamadanDebugOverride.ForceEid ->
            return RamadanSectionPhase.Eid(1, w.hijriYear)
        RamadanDebugOverride.None,
        RamadanDebugOverride.ForceHidden,
        RamadanDebugOverride.ForceTeaser,
        -> Unit
    }
    return when {
        today < w.adjustedStart && today < w.eidStart -> RamadanSectionPhase.Hidden
        today >= w.adjustedStart && today <= w.adjustedEnd -> {
            val day = w.adjustedStart.daysUntil(today) + 1
            RamadanSectionPhase.Ramadan(day, w.length, w.hijriYear)
        }
        today >= w.eidStart && today <= w.eidEnd -> {
            val day = w.eidStart.daysUntil(today) + 1
            RamadanSectionPhase.Eid(day.coerceAtLeast(1), w.hijriYear)
        }
        else -> RamadanSectionPhase.Hidden
    }
}

fun ramadanDayIndex(window: RamadanWindow, date: LocalDate): Int? {
    if (date < window.adjustedStart || date > window.adjustedEnd) return null
    return window.adjustedStart.daysUntil(date) + 1
}

/** Heatmap bucket 0..3 from score 0..10. */
fun ramadanHeatLevel(score: Int): Int = when {
    score <= 0 -> 0
    score <= 3 -> 1
    score <= 6 -> 2
    else -> 3
}
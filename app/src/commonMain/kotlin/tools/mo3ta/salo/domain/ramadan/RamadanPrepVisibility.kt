package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore
import tools.mo3ta.salo.platform.HijriCalendarPlatform

/** Days before adjusted Ramadan start when the prep teaser may appear (≈2–4 weeks). */
const val RAMADAN_PREP_TEASER_MAX_DAYS = 28

fun isInRamadanPrepTeaserWindow(today: LocalDate, window: RamadanWindow): Boolean {
    if (today >= window.adjustedStart) return false
    val hijri = HijriCalendarPlatform.gregorianToHijri(today)
    val inShaban = hijri.month == HIJRI_MONTH_SHABAN
    val daysUntilStart = today.daysUntil(window.adjustedStart)
    return inShaban || daysUntilStart in 1..RAMADAN_PREP_TEASER_MAX_DAYS
}

/**
 * Prep content is available in the Sha'ban / pre-Ramadan teaser, during Ramadan, and on Eid
 * (linked from يوميات رمضان). Hidden outside those windows unless [RamadanDebugOverride.ForcePrep].
 */
fun isRamadanPrepSectionReachable(today: LocalDate, store: RamadanDiaryStore): Boolean {
    if (store.debugOverride() == RamadanDebugOverride.ForcePrep) return true
    val window = resolveRamadanWindow(today, store.startOffsetDays(), store.explicitStart()) ?: return false
    val phase = ramadanSectionPhase(today, window, store.debugOverride())
    when (phase) {
        is RamadanSectionPhase.Ramadan, is RamadanSectionPhase.Eid -> return true
        is RamadanSectionPhase.Hidden -> Unit
    }
    return isInRamadanPrepTeaserWindow(today, window)
}

/** Challenges-screen teaser card — not shown once the diary itself is visible. */
fun isRamadanPrepChallengesTeaserVisible(today: LocalDate, store: RamadanDiaryStore): Boolean {
    if (store.debugOverride() == RamadanDebugOverride.ForcePrep) return true
    if (!isRamadanPrepSectionReachable(today, store)) return false
    return !isRamadanDiaryVisible(today, store)
}
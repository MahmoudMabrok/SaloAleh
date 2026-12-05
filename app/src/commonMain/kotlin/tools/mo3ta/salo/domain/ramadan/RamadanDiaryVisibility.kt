package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore

fun ramadanSectionPhaseForStore(
    today: LocalDate,
    store: RamadanDiaryStore,
): RamadanSectionPhase {
    val window = mergeRemoteRamadanWindow(
        resolveRamadanWindow(today, store.startOffsetDays(), store.explicitStart()),
        store.cachedRemoteConfig(),
    )
    return ramadanSectionPhase(today, window, store.debugOverride())
}

fun ramadanTeaserDaysForStore(today: LocalDate, store: RamadanDiaryStore): Int? {
    if (store.debugOverride() == RamadanDebugOverride.ForceTeaser) return 4
    val window = mergeRemoteRamadanWindow(
        resolveRamadanWindow(today, store.startOffsetDays(), store.explicitStart()),
        store.cachedRemoteConfig(),
    ) ?: return null
    if (ramadanSectionPhase(today, window, store.debugOverride()) !is RamadanSectionPhase.Hidden) return null
    return ramadanCountdownTeaserDaysUntil(window.adjustedStart, today)
}

fun opensRamadanPrepOnEntryTap(phase: RamadanSectionPhase): Boolean =
    phase is RamadanSectionPhase.Hidden

fun opensRamadanDiaryOnEntryTap(phase: RamadanSectionPhase): Boolean =
    phase is RamadanSectionPhase.Ramadan || phase is RamadanSectionPhase.Eid

fun isRamadanDiaryVisible(today: LocalDate, store: RamadanDiaryStore): Boolean {
    val phase = ramadanSectionPhaseForStore(today, store)
    return phase !is RamadanSectionPhase.Hidden
}
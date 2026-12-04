package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore

fun isRamadanDiaryVisible(today: LocalDate, store: RamadanDiaryStore): Boolean {
    val window = resolveRamadanWindow(today, store.startOffsetDays(), store.explicitStart())
    val phase = ramadanSectionPhase(today, window, store.debugOverride())
    return phase !is RamadanSectionPhase.Hidden
}
package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore

fun isRamadanDiaryVisible(today: LocalDate, store: RamadanDiaryStore): Boolean {
    val phase = ramadanSectionPhaseForStore(today, store)
    return phase !is RamadanSectionPhase.Hidden
}
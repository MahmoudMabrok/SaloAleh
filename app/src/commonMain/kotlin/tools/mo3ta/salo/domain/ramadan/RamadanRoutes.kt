package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore

/**
 * Navigation ids for Ramadan seasonal flows.
 *
 * **Prep videos (PR #281):** when merging `cursor/ramadan-prep-videos-1e74`, replace
 * [tools.mo3ta.salo.ui.ramadan.RamadanPrepPlaceholderScreen] in `App.kt` for overlay
 * [PREP_VIDEOS] with the real prep screen. Keep `onOpenRamadanPrep` on `ChallengesScreen`
 * unchanged — it should set the same overlay flag that currently shows the placeholder.
 */
object RamadanRoutes {
    const val PREP_VIDEOS = "ramadan_prep_videos"
}

fun ramadanSectionPhaseForStore(
    today: LocalDate,
    store: RamadanDiaryStore,
): RamadanSectionPhase {
    val window = resolveRamadanWindow(today, store.startOffsetDays(), store.explicitStart())
    return ramadanSectionPhase(today, window, store.debugOverride())
}

fun opensRamadanPrepOnEntryTap(phase: RamadanSectionPhase): Boolean =
    phase is RamadanSectionPhase.Hidden

fun opensRamadanDiaryOnEntryTap(phase: RamadanSectionPhase): Boolean =
    phase is RamadanSectionPhase.Ramadan || phase is RamadanSectionPhase.Eid
package tools.mo3ta.salo.rajab

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import tools.mo3ta.salo.data.rajab.RajabWorksIntroStore

enum class RajabWorksCoachPhase {
    Idle,
    HighlightChallengesTab,
    HighlightPrepEntry,
    HighlightRajabSection,
    ;

    companion object {
        const val STEP_COUNT = 3

        fun stepIndex(phase: RajabWorksCoachPhase): Int = when (phase) {
            HighlightChallengesTab -> 0
            HighlightPrepEntry -> 1
            HighlightRajabSection -> 2
            Idle -> 0
        }
    }
}

class RajabWorksCoachController(
    private val introStore: RajabWorksIntroStore,
) {
    private val _phase = MutableStateFlow(RajabWorksCoachPhase.Idle)
    val phase: StateFlow<RajabWorksCoachPhase> = _phase.asStateFlow()

    fun tryBeginOnHome(rajabPrepSeasonVisible: Boolean) {
        if (introStore.coachMarkSeen || !rajabPrepSeasonVisible) return
        if (_phase.value == RajabWorksCoachPhase.Idle) {
            _phase.value = RajabWorksCoachPhase.HighlightChallengesTab
        }
    }

    fun advanceFromChallengesTab(selectChallengesTab: () -> Unit) {
        if (_phase.value != RajabWorksCoachPhase.HighlightChallengesTab) return
        _phase.value = RajabWorksCoachPhase.HighlightPrepEntry
        selectChallengesTab()
    }

    fun advanceFromPrepEntry(openPrep: () -> Unit) {
        if (_phase.value != RajabWorksCoachPhase.HighlightPrepEntry) return
        _phase.value = RajabWorksCoachPhase.HighlightRajabSection
        openPrep()
    }

    fun finishCoach() {
        introStore.coachMarkSeen = true
        _phase.value = RajabWorksCoachPhase.Idle
    }
}

object RajabWorksCoachTags {
    const val OVERLAY = "rajab_works_coach_overlay"
    const val ENTRY_CARD = "ramadan_challenges_entry_card"
    const val CHALLENGES_TAB = "bottom_nav_challenges_tab"
}
package tools.mo3ta.salo.rajab

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import tools.mo3ta.salo.data.rajab.RajabWorksIntroStore

enum class RajabWorksCoachPhase {
    Idle,
    HighlightEntryCard,
    HighlightRajabSection,
}

class RajabWorksCoachController(
    private val introStore: RajabWorksIntroStore,
) {
    private val _phase = MutableStateFlow(RajabWorksCoachPhase.Idle)
    val phase: StateFlow<RajabWorksCoachPhase> = _phase.asStateFlow()

    fun tryBeginOnChallenges(rajabPrepSeasonVisible: Boolean) {
        if (introStore.coachMarkSeen || !rajabPrepSeasonVisible) return
        if (_phase.value == RajabWorksCoachPhase.Idle) {
            _phase.value = RajabWorksCoachPhase.HighlightEntryCard
        }
    }

    fun advanceToPrepSection(onOpenPrep: () -> Unit) {
        if (_phase.value != RajabWorksCoachPhase.HighlightEntryCard) return
        _phase.value = RajabWorksCoachPhase.HighlightRajabSection
        onOpenPrep()
    }

    fun finishCoach() {
        introStore.coachMarkSeen = true
        _phase.value = RajabWorksCoachPhase.Idle
    }
}

object RajabWorksCoachTags {
    const val OVERLAY = "rajab_works_coach_overlay"
    const val ENTRY_CARD = "ramadan_challenges_entry_card"
}
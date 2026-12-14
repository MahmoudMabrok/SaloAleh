package tools.mo3ta.salo.rajab

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import tools.mo3ta.salo.data.rajab.RajabWorksIntroStore

class RajabWorksCoachControllerTest {

    @Test
    fun tryBegin_showsEntryOnce_untilFinished() {
        val store = RajabWorksIntroStore(MapSettings())
        val controller = RajabWorksCoachController(store)

        controller.tryBeginOnChallenges(rajabPrepSeasonVisible = true)
        assertEquals(RajabWorksCoachPhase.HighlightEntryCard, controller.phase.value)

        controller.tryBeginOnChallenges(rajabPrepSeasonVisible = true)
        assertEquals(RajabWorksCoachPhase.HighlightEntryCard, controller.phase.value)

        controller.finishCoach()
        assertEquals(RajabWorksCoachPhase.Idle, controller.phase.value)
        assertTrue(store.coachMarkSeen)

        controller.tryBeginOnChallenges(rajabPrepSeasonVisible = true)
        assertEquals(RajabWorksCoachPhase.Idle, controller.phase.value)
    }

    @Test
    fun advanceToPrep_movesToRajabSection() {
        val controller = RajabWorksCoachController(RajabWorksIntroStore(MapSettings()))
        controller.tryBeginOnChallenges(true)
        var opened = false
        controller.advanceToPrepSection { opened = true }
        assertTrue(opened)
        assertEquals(RajabWorksCoachPhase.HighlightRajabSection, controller.phase.value)
    }
}
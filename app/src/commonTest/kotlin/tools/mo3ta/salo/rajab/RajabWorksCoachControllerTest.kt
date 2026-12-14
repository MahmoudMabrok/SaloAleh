package tools.mo3ta.salo.rajab

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import tools.mo3ta.salo.data.rajab.RajabWorksIntroStore

class RajabWorksCoachControllerTest {

    @Test
    fun tryBeginOnHome_showsTabStepOnce_untilFinished() {
        val store = RajabWorksIntroStore(MapSettings())
        val controller = RajabWorksCoachController(store)

        controller.tryBeginOnHome(rajabPrepSeasonVisible = true)
        assertEquals(RajabWorksCoachPhase.HighlightChallengesTab, controller.phase.value)

        controller.tryBeginOnHome(rajabPrepSeasonVisible = true)
        assertEquals(RajabWorksCoachPhase.HighlightChallengesTab, controller.phase.value)

        controller.finishCoach()
        assertEquals(RajabWorksCoachPhase.Idle, controller.phase.value)
        assertTrue(store.coachMarkSeen)

        controller.tryBeginOnHome(rajabPrepSeasonVisible = true)
        assertEquals(RajabWorksCoachPhase.Idle, controller.phase.value)
    }

    @Test
    fun advanceFlow_movesThroughAllSteps() {
        val controller = RajabWorksCoachController(RajabWorksIntroStore(MapSettings()))
        controller.tryBeginOnHome(true)
        var tabSelected = false
        controller.advanceFromChallengesTab { tabSelected = true }
        assertTrue(tabSelected)
        assertEquals(RajabWorksCoachPhase.HighlightPrepEntry, controller.phase.value)

        var prepOpened = false
        controller.advanceFromPrepEntry { prepOpened = true }
        assertTrue(prepOpened)
        assertEquals(RajabWorksCoachPhase.HighlightRajabSection, controller.phase.value)
    }
}
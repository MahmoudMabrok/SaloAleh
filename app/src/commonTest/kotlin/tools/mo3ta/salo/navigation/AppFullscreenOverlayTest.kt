package tools.mo3ta.salo.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class AppFullscreenOverlayTest {

    @Test
    fun rajabDetail_winsOverRamadanPrep() {
        val flags = RajabRelatedOverlayFlags(
            showRamadanPrep = true,
            showRajabKhatmaDetail = true,
        )
        assertEquals(
            RajabRelatedFullscreenRoute.RajabKhatmaDetail,
            resolveRajabRelatedFullscreenRoute(flags),
        )
    }

    @Test
    fun ramadanPrep_winsOverQuranChallenge_whenRajabDetailClosed() {
        val flags = RajabRelatedOverlayFlags(
            showRamadanPrep = true,
            showRajabKhatmaDetail = false,
            showQuranChallenge = true,
        )
        assertEquals(
            RajabRelatedFullscreenRoute.RamadanPrep,
            resolveRajabRelatedFullscreenRoute(flags),
        )
    }

    @Test
    fun openQuranFromRajabDetail_dismissesPrep_andShowsChallengeImmediately() {
        val flags = RajabRelatedOverlayFlags(
            showRamadanPrep = true,
            showRajabKhatmaDetail = true,
        )
        openQuranChallengeFromRajabKhatmaDetail(flags)
        assertEquals(
            RajabRelatedFullscreenRoute.QuranChallenge,
            resolveRajabRelatedFullscreenRoute(flags),
        )
    }

    @Test
    fun openAlBaqaraFromRajabDetail_dismissesPrep_andShowsChallengeImmediately() {
        val flags = RajabRelatedOverlayFlags(
            showRamadanPrep = true,
            showRajabAlBaqaraDetail = true,
        )
        openAlBaqaraChallengeFromRajabDetail(flags)
        assertEquals(
            RajabRelatedFullscreenRoute.AlBaqaraChallenge,
            resolveRajabRelatedFullscreenRoute(flags),
        )
    }

    @Test
    fun backFromRajabDetail_returnsToRamadanPrep_whenPrepStillOpen() {
        val flags = RajabRelatedOverlayFlags(
            showRamadanPrep = true,
            showRajabKhatmaDetail = true,
        )
        flags.showRajabKhatmaDetail = false
        assertEquals(
            RajabRelatedFullscreenRoute.RamadanPrep,
            resolveRajabRelatedFullscreenRoute(flags),
        )
    }
}
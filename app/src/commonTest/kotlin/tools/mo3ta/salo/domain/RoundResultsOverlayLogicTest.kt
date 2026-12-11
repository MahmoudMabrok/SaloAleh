package tools.mo3ta.salo.domain

import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RoundResultsOverlayLogicTest {

    @Test
    fun friday_1659_cairo_still_in_previous_round() {
        val now = Instant.parse("2026-11-06T14:59:00Z") // Fri 16:59 Cairo (UTC+2)
        assertFalse(RoundResultsOverlayLogic.shouldShowOverlay(now, seenRound = null, latestRound = "2026-11-06"))
    }

    @Test
    fun friday_before_close_does_not_show_last_weeks_published_results() {
        val now = Instant.parse("2026-12-11T14:35:00Z") // Fri 16:35 Cairo
        assertFalse(
            RoundResultsOverlayLogic.shouldShowOverlay(now, seenRound = null, latestRound = "2026-12-04"),
        )
        assertFalse(
            RoundResultsOverlayLogic.shouldPollForResults(now, seenRound = null, latestRound = "2026-12-04"),
        )
    }

    @Test
    fun friday_1701_new_round_active_results_not_published_yet() {
        val now = Instant.parse("2026-11-06T15:01:00Z") // Fri 17:01 Cairo
        assertTrue(RoundResultsOverlayLogic.shouldPollForResults(now, seenRound = null, latestRound = "2026-10-30"))
        assertFalse(RoundResultsOverlayLogic.shouldShowOverlay(now, seenRound = null, latestRound = "2026-10-30"))
    }

    @Test
    fun shows_within_48h_after_close_when_latest_matches() {
        val now = Instant.parse("2026-12-11T15:20:00Z") // Fri 17:20 Cairo, just after close
        assertTrue(
            RoundResultsOverlayLogic.shouldShowOverlay(now, seenRound = null, latestRound = "2026-12-11"),
        )
    }

    @Test
    fun hides_after_recap_window_expires() {
        val now = Instant.parse("2026-12-14T16:00:00Z") // Sun 18:00 Cairo, >48h after Fri 11 close
        assertFalse(
            RoundResultsOverlayLogic.shouldShowOverlay(now, seenRound = null, latestRound = "2026-12-11"),
        )
        assertFalse(
            RoundResultsOverlayLogic.shouldPollForResults(now, seenRound = null, latestRound = "2026-12-11"),
        )
    }

    @Test
    fun shows_once_when_latest_matches_closed_round() {
        val now = Instant.parse("2026-11-06T16:30:00Z") // Fri 18:30 Cairo, 90m after close
        assertTrue(RoundResultsOverlayLogic.shouldShowOverlay(now, seenRound = null, latestRound = "2026-11-06"))
    }

    @Test
    fun does_not_show_again_after_seen() {
        val now = Instant.parse("2026-11-06T16:30:00Z")
        assertFalse(RoundResultsOverlayLogic.shouldShowOverlay(now, seenRound = "2026-11-06", latestRound = "2026-11-06"))
        assertFalse(RoundResultsOverlayLogic.shouldPollForResults(now, seenRound = "2026-11-06", latestRound = "2026-11-06"))
    }
}
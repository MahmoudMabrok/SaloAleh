package tools.mo3ta.salo.data.time

import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CompetitionWindowUtilsTest {

    @Test
    fun roundKey_is_next_friday_date_string() {
        // Monday 2026-04-27 10:00 Cairo (UTC+2)
        val instant = Instant.parse("2026-04-27T08:00:00Z")
        val window = buildCompetitionWindow(instant)
        assertEquals("2026-05-01", window.roundKey)
    }

    @Test
    fun friday_before_17h_same_day_round() {
        // Friday 2026-05-01 11:00 Cairo (UTC 08:00)
        val instant = Instant.parse("2026-05-01T08:00:00Z")
        val window = buildCompetitionWindow(instant)
        assertEquals("2026-05-01", window.roundKey)
    }

    @Test
    fun friday_after_17h_next_week_round() {
        // Friday 2026-05-01 20:00 Cairo (UTC 17:00)
        val instant = Instant.parse("2026-05-01T17:00:00Z")
        val window = buildCompetitionWindow(instant)
        assertEquals("2026-05-08", window.roundKey)
    }

    @Test
    fun winter_friday_round_ends_at_17h_cairo() {
        // Friday 2026-11-06, Cairo is UTC+2: 16:59 Cairo = 14:59Z still this round.
        assertEquals("2026-11-06", buildCompetitionWindow(Instant.parse("2026-11-06T14:59:00Z")).roundKey)
        // 17:00 Cairo = 15:00Z belongs to the next round.
        val atClose = buildCompetitionWindow(Instant.parse("2026-11-06T15:00:00Z"))
        assertEquals("2026-11-13", atClose.roundKey)
        assertEquals(Instant.parse("2026-11-13T15:00:00Z"), atClose.roundEnd)
    }

    @Test
    fun friday_round_rollover_closed_key_at_1700_cairo() {
        val beforeClose = Instant.parse("2026-11-06T14:59:00Z")
        val at1701 = Instant.parse("2026-11-06T15:01:00Z")
        assertEquals("2026-11-06", buildCompetitionWindow(beforeClose).roundKey)
        assertEquals("2026-11-13", buildCompetitionWindow(at1701).roundKey)
        assertEquals("2026-11-06", closedCompetitionRoundKey(at1701))
        assertEquals("2026-10-30", priorCompetitionRoundKey("2026-11-06"))
    }

    @Test
    fun round_close_instant_is_friday_17h_cairo_on_round_key_date() {
        assertEquals(
            Instant.parse("2026-12-04T15:00:00Z"),
            competitionRoundCloseInstant("2026-12-04"),
        )
    }

    @Test
    fun recap_window_spans_48_hours_after_close() {
        val close = competitionRoundCloseInstant("2026-12-11")
        assertTrue(isWithinRoundResultsRecapWindow(close, "2026-12-11"))
        assertTrue(isWithinRoundResultsRecapWindow(Instant.parse("2026-12-11T15:20:00Z"), "2026-12-11"))
        assertFalse(isWithinRoundResultsRecapWindow(Instant.parse("2026-12-14T16:00:00Z"), "2026-12-11"))
    }

    @Test
    fun dec_11_2026_friday_rollover_at_17h_cairo() {
        val at1701 = Instant.parse("2026-12-11T15:01:00Z") // Fri 17:01 Cairo (UTC+2)
        val window = buildCompetitionWindow(at1701)
        assertEquals("2026-12-18", window.roundKey)
        assertEquals(Instant.parse("2026-12-18T15:00:00Z"), window.roundEnd)
        assertEquals("2026-12-11", closedCompetitionRoundKey(at1701))
    }

    @Test
    fun summer_friday_round_ends_at_17h_cairo() {
        // Friday 2026-07-03, Cairo is UTC+3 (DST): 17:00 Cairo = 14:00Z.
        assertEquals("2026-07-03", buildCompetitionWindow(Instant.parse("2026-07-03T13:59:00Z")).roundKey)
        assertEquals("2026-07-10", buildCompetitionWindow(Instant.parse("2026-07-03T14:00:00Z")).roundKey)
        assertEquals(
            Instant.parse("2026-07-03T14:00:00Z"),
            buildCompetitionWindow(Instant.parse("2026-07-01T08:00:00Z")).roundEnd,
        )
    }
}

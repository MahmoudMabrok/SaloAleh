package tools.mo3ta.salo.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant

class ChallengesDayCountdownTest {

    @Test
    fun format_is_zero_padded_hh_mm_ss() {
        assertEquals("00:00:00", formatDayCountdown(0))
        assertEquals("00:00:09", formatDayCountdown(9))
        assertEquals("01:01:01", formatDayCountdown(3661))
        assertEquals("15:29:05", formatDayCountdown(15 * 3600L + 29 * 60 + 5))
        assertEquals("23:59:59", formatDayCountdown(24 * 3600L - 1))
    }

    @Test
    fun format_clamps_negative_to_zero() {
        assertEquals("00:00:00", formatDayCountdown(-5))
    }

    @Test
    fun seconds_until_cairo_midnight_counts_the_current_day() {
        val zone = TimeZone.of("Africa/Cairo")
        val midnight = LocalDate(2026, 12, 2).atTime(0, 0).toInstant(zone)
        // Midnight is the start of the new Cairo day, so the clock runs until the next one.
        val nextMidnight = LocalDate(2026, 12, 3).atTime(0, 0).toInstant(zone)
        assertEquals((nextMidnight - midnight).inWholeSeconds, secondsUntilCairoMidnight(zone, midnight))
        assertEquals(1, secondsUntilCairoMidnight(zone, midnight - 1.seconds))
        val afternoon = LocalDate(2026, 12, 2).atTime(15, 29, 5).toInstant(zone)
        val end = LocalDate(2026, 12, 3).atTime(0, 0).toInstant(zone)
        assertEquals(
            (end - afternoon).inWholeSeconds,
            secondsUntilCairoMidnight(zone, afternoon),
        )
    }
}

package tools.mo3ta.salo.data.time

import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RoundScoreMaskTest {

  private fun maskAt(instant: Instant, roundEnd: Instant, enabled: Boolean = true): Boolean =
      isRoundScoreMaskActive(instant, roundEnd, enabled)

    @Test
    fun winter_friday_mask_window_boundaries() {
        // Round closes Friday 2026-11-06 17:00 Cairo (UTC+2) = 15:00Z
        val roundEnd = Instant.parse("2026-11-06T15:00:00Z")
        assertFalse(maskAt(Instant.parse("2026-11-06T02:59:00Z"), roundEnd))
        assertTrue(maskAt(Instant.parse("2026-11-06T03:00:00Z"), roundEnd))
        assertTrue(maskAt(Instant.parse("2026-11-06T14:59:00Z"), roundEnd))
        assertFalse(maskAt(Instant.parse("2026-11-06T15:00:00Z"), roundEnd))
    }

    @Test
    fun summer_friday_mask_window_boundaries() {
        // Round closes Friday 2026-07-03 17:00 Cairo (UTC+3) = 14:00Z
        val roundEnd = Instant.parse("2026-07-03T14:00:00Z")
        assertFalse(maskAt(Instant.parse("2026-07-03T01:59:00Z"), roundEnd))
        assertTrue(maskAt(Instant.parse("2026-07-03T02:00:00Z"), roundEnd))
        assertTrue(maskAt(Instant.parse("2026-07-03T13:59:00Z"), roundEnd))
        assertFalse(maskAt(Instant.parse("2026-07-03T14:00:00Z"), roundEnd))
    }

    @Test
    fun thursday_before_window_is_not_masked() {
        val roundEnd = Instant.parse("2026-11-06T15:00:00Z")
        assertFalse(maskAt(Instant.parse("2026-11-05T20:00:00Z"), roundEnd))
    }

    @Test
    fun remote_flag_off_disables_mask() {
        val roundEnd = Instant.parse("2026-11-06T15:00:00Z")
        assertFalse(maskAt(Instant.parse("2026-11-06T10:00:00Z"), roundEnd, enabled = false))
    }
}
package tools.mo3ta.salo.domain.ramadan

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RamadanScoringTest {
    @Test
    fun scoreCountsBits() {
        val mask = RamadanCoreDeed.Fajr.bit or RamadanCoreDeed.Charity.bit
        assertEquals(2, ramadanScoreFromMask(mask))
    }

    @Test
    fun streakThresholdIsSeven() {
        assertFalse(ramadanCountsForStreak(6))
        assertTrue(ramadanCountsForStreak(7))
        assertTrue(ramadanCountsForStreak(10))
    }

    @Test
    fun heatLevels() {
        assertEquals(0, ramadanHeatLevel(0))
        assertEquals(1, ramadanHeatLevel(2))
        assertEquals(2, ramadanHeatLevel(5))
        assertEquals(3, ramadanHeatLevel(9))
    }
}
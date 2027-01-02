package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DailyGoalHapticTest {

    @Test
    fun noPulseBelowFirstCompletion() {
        assertNull(dailyGoalCompletionPulseCount(0, 99, 100))
        assertNull(dailyGoalCompletionPulseCount(50, 51, 100))
    }

    @Test
    fun onePulseOnFirstCrossing() {
        assertEquals(1, dailyGoalCompletionPulseCount(99, 100, 100))
        assertEquals(1, dailyGoalCompletionPulseCount(0, 100, 100))
    }

    @Test
    fun twoPulsesOnSecondCompletion() {
        assertEquals(2, dailyGoalCompletionPulseCount(199, 200, 100))
    }

    @Test
    fun pulseCountMatchesCompletionOrdinalNotDelta() {
        assertEquals(3, dailyGoalCompletionPulseCount(299, 301, 100))
        assertNull(dailyGoalCompletionPulseCount(300, 301, 100))
    }

    @Test
    fun capAtFivePulses() {
        assertEquals(5, dailyGoalCompletionPulseCount(0, 600, 100))
        assertEquals(5, dailyGoalCompletionPulseCount(490, 550, 100))
    }

    @Test
    fun bulkSkipCrossesHighestCompletionOnce() {
        assertEquals(2, dailyGoalCompletionPulseCount(95, 210, 100))
        assertEquals(5, dailyGoalCompletionPulseCount(10, 10_000, 100))
    }

    @Test
    fun noPulseOnDecrementOrEqual() {
        assertNull(dailyGoalCompletionPulseCount(200, 150, 100))
        assertNull(dailyGoalCompletionPulseCount(100, 100, 100))
    }

    @Test
    fun invalidTargetNeverPulses() {
        assertNull(dailyGoalCompletionPulseCount(0, 50, 0))
        assertNull(dailyGoalCompletionPulseCount(0, 50, -1))
    }

    @Test
    fun mergedTakesMaxAcrossTargets() {
        assertEquals(
            2,
            dailyGoalCompletionPulseCountMerged(150, 250, listOf(100, 200)),
        )
        assertEquals(
            5,
            dailyGoalCompletionPulseCountMerged(950, 1_050, listOf(100, 1_000)),
        )
    }
}
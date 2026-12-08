package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KhatmaDurationPresetsTest {

    private val today = LocalDate(2026, 12, 4)

    @Test
    fun presetSevenDays_splitsRemaining604Pages() {
        val plan = khatmaPlanFromInclusiveDays(today, 7, KHATMA_PAGE_COUNT)!!
        assertEquals(LocalDate(2026, 12, 10), plan.goalDate)
        assertEquals(7, plan.inclusiveDays)
        assertEquals(ceilDiv(KHATMA_PAGE_COUNT, 7), plan.pagesPerDay)
        assertEquals(
            plan.pagesPerDay,
            dailyWirdTarget(0, 0, today, plan.goalDate),
        )
    }

    @Test
    fun presetThirtyDays_matchesMonthGuidanceSpan() {
        val remaining = 400
        val plan = khatmaPlanFromInclusiveDays(today, 30, remaining)!!
        assertEquals(LocalDate(2027, 1, 2), plan.goalDate)
        assertEquals(14, plan.pagesPerDay)
        assertEquals(30, matchingDurationPreset(today, plan.goalDate))
    }

    @Test
    fun matchingPresetNullForCustomPlan() {
        val goal = LocalDate(2026, 12, 20)
        assertNull(matchingDurationPreset(today, goal))
        assertEquals(17, daysUntilGoalInclusive(today, goal))
    }

    @Test
    fun longPlanFlagOnlyAboveThirtyDays() {
        assertFalse(isLongerThanRecommendedKhatmaPlan(30))
        assertFalse(isLongerThanRecommendedKhatmaPlan(7))
        assertTrue(isLongerThanRecommendedKhatmaPlan(31))
    }

    @Test
    fun presetRespectsPartialProgress() {
        val read = 100
        val remaining = remainingPagesAtDayStart(read, 0)
        val plan = khatmaPlanFromInclusiveDays(today, 3, remaining)!!
        assertEquals(ceilDiv(remaining, 3), plan.pagesPerDay)
        assertEquals(3, matchingDurationPreset(today, plan.goalDate))
    }
}
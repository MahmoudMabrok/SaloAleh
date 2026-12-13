package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RajabKhatmaPlanTest {

    @Test
    fun khatmaPlanUsesRajabEndAndDailyPages() {
        val today = LocalDate(2026, 12, 13)
        val plan = khatmaPlanForRajabEnd(
            today = today,
            hijriYear = 1448,
            uniquePagesRead = 0,
            newUniquePagesToday = 0,
        )
        assertNotNull(plan)
        assertEquals(lastDayOfRajabGregorian(1448), plan.goalDate)
        assertTrue(plan.pagesPerDay > 0)
        val remaining = KHATMA_PAGE_COUNT
        val daysLeft = daysUntilRajabEndInclusive(today, 1448)
        assertEquals((remaining + daysLeft - 1) / daysLeft, plan.pagesPerDay)
    }

    @Test
    fun khatmaPlanNullAfterRajabEnds() {
        val afterRajab = lastDayOfRajabGregorian(1448).let {
            LocalDate.fromEpochDays(it.toEpochDays() + 1)
        }
        assertNull(
            khatmaPlanForRajabEnd(
                today = afterRajab,
                hijriYear = 1448,
                uniquePagesRead = 10,
                newUniquePagesToday = 0,
            ),
        )
    }

    @Test
    fun previewPagesPerDayMatchesPlanWhenNoPagesReadToday() {
        val today = LocalDate(2026, 12, 13)
        val preview = previewRajabKhatmaPagesPerDay(today, 1448, uniquePagesRead = 100)
        val plan = khatmaPlanForRajabEnd(today, 1448, 100, 0)
        assertNotNull(preview)
        assertNotNull(plan)
        assertEquals(plan.pagesPerDay, preview)
    }

    private fun daysUntilRajabEndInclusive(today: LocalDate, hijriYear: Int): Int {
        val goal = lastDayOfRajabGregorian(hijriYear)
        return today.toEpochDays().let { goal.toEpochDays() - it + 1 }
    }
}
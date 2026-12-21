package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KhatmaDailyPagesLogTest {

    private val today = LocalDate(2026, 12, 20)
    private val start = LocalDate(2026, 12, 10)

    @Test
    fun emptyLog_isEmptyWithZeroStats() {
        val model = buildKhatmaDailyPagesLog(emptyMap(), today, start, windowDays = 7)
        assertTrue(model.isEmpty)
        assertTrue(model.entries.isEmpty())
        assertEquals(7, model.pulseBars.size)
        assertEquals("٠", model.summary.averagePagesLabel)
        assertEquals(0, model.summary.bestDayPages)
    }

    @Test
    fun pulseBars_newestFirstAndIncludeGaps() {
        val log = mapOf(
            LocalDate(2026, 12, 18) to 5,
            today to 10,
        )
        val model = buildKhatmaDailyPagesLog(log, today, start, windowDays = 5)
        assertEquals(today, model.pulseBars.first().date)
        assertEquals(10, model.pulseBars.first().pages)
        assertTrue(model.pulseBars.first().isToday)
        assertEquals(0, model.pulseBars[1].pages)
        assertFalse(model.isEmpty)
    }

    @Test
    fun entries_sortedNewestFirstWithArabicLabels() {
        val log = mapOf(
            LocalDate(2026, 12, 19) to 1,
            today to 3,
            LocalDate(2026, 12, 17) to 11,
        )
        val model = buildKhatmaDailyPagesLog(log, today, start)
        assertEquals(listOf(today, LocalDate(2026, 12, 19), LocalDate(2026, 12, 17)), model.entries.map { it.date })
        assertEquals("اليوم", model.entries.first().dateLabel)
        assertEquals("٣ صفحات", model.entries.first().pagesLabel)
        assertEquals("صفحة واحدة", model.entries[1].pagesLabel)
        assertEquals("١١ صفحة", model.entries[2].pagesLabel)
    }

    @Test
    fun summary_countsActiveDaysAverageAndBest() {
        val log = mapOf(
            LocalDate(2026, 12, 18) to 4,
            LocalDate(2026, 12, 19) to 6,
            today to 10,
        )
        val model = buildKhatmaDailyPagesLog(log, today, start, windowDays = 7)
        assertEquals(3, model.summary.activeDaysInWindow)
        assertEquals("٣ أيام", model.summary.activeDaysLabel)
        assertEquals("٦٫٧", model.summary.averagePagesLabel)
        assertEquals(10, model.summary.bestDayPages)
        assertEquals("١٠ صفحات", model.summary.bestDayLabel)
    }

    @Test
    fun pulseMax_includesDailyGoalForScale() {
        val log = mapOf(today to 2)
        val model = buildKhatmaDailyPagesLog(log, today, start, windowDays = 3, dailyGoal = 15)
        assertEquals(15, model.pulseMaxPages)
        assertEquals(15, model.dailyGoal)
    }

    @Test
    fun pageAndDayGrammar() {
        assertEquals("صفحة واحدة", formatKhatmaNewPagesCountLabel(1))
        assertEquals("صفحتان", formatKhatmaNewPagesCountLabel(2))
        assertEquals("٥ صفحات", formatKhatmaNewPagesCountLabel(5))
        assertEquals("١١ صفحة", formatKhatmaNewPagesCountLabel(11))
        assertEquals("يوم واحد", formatKhatmaActiveDaysLabel(1))
        assertEquals("يومان", formatKhatmaActiveDaysLabel(2))
        assertEquals("٥ أيام", formatKhatmaActiveDaysLabel(5))
        assertEquals("١١ يومًا", formatKhatmaActiveDaysLabel(11))
    }

    @Test
    fun window_clampedToKhatmaAge() {
        val youngStart = LocalDate(2026, 12, 19)
        val model = buildKhatmaDailyPagesLog(mapOf(today to 3), today, youngStart, windowDays = 21)
        assertEquals(2, model.windowDays)
        assertEquals(2, model.pulseBars.size)
    }
}
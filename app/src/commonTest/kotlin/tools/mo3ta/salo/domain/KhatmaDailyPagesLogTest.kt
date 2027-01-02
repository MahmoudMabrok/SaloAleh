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
        val shortStart = LocalDate(2026, 12, 14)
        val model = buildKhatmaDailyPagesLog(emptyMap(), today, shortStart, windowDays = 7)
        assertTrue(model.isEmpty)
        assertEquals(7, model.entries.size)
        assertTrue(model.entries.all { it.isMissed })
        assertEquals(7, model.pulseBars.size)
        assertEquals("٠", model.summary.averagePagesLabel)
        assertEquals(0, model.summary.bestDayPages)
        assertEquals(7, model.summary.missedDaysInWindow)
    }

    @Test
    fun pulseBars_oldestFirstThroughTodayWithGaps() {
        val log = mapOf(
            LocalDate(2026, 12, 18) to 5,
            today to 10,
        )
        val model = buildKhatmaDailyPagesLog(log, today, start, windowDays = 5)
        assertEquals(today, model.pulseBars.last().date)
        assertEquals(10, model.pulseBars.last().pages)
        assertTrue(model.pulseBars.last().isToday)
        assertEquals(0, model.pulseBars[model.pulseBars.size - 2].pages)
        assertEquals("اليوم", model.pulseBars.last().label)
        assertFalse(model.isEmpty)
    }

    @Test
    fun entries_includePageRangesWhenProvided() {
        val log = mapOf(today to 3)
        val pages = mapOf(today to setOf(10, 11, 20))
        val model = buildKhatmaDailyPagesLog(
            log,
            today,
            start,
            windowDays = 3,
            dailyPageNumbers = pages,
        )
        val row = model.entries.first { it.isToday }
        assertTrue(row.hasPageDetail)
        assertEquals("من ١٠ إلى ١١، وصفحة ٢٠", row.pageDetailFull)
        assertFalse(row.pageDetailLegacy)
    }

    @Test
    fun entries_markLegacyWhenPagesButNoStoredPageList() {
        val day = LocalDate(2026, 12, 19)
        val model = buildKhatmaDailyPagesLog(
            mapOf(day to 4),
            today,
            start,
            windowDays = 3,
            dailyPageNumbers = emptyMap(),
        )
        val row = model.entries.first { it.date == day }
        assertFalse(row.hasPageDetail)
        assertTrue(row.pageDetailLegacy)
        assertEquals(null, row.pageDetailFull)
    }

    @Test
    fun entries_includeMissedDaysNewestFirst() {
        val log = mapOf(
            LocalDate(2026, 12, 19) to 1,
            today to 3,
            LocalDate(2026, 12, 17) to 11,
        )
        val model = buildKhatmaDailyPagesLog(log, today, start, windowDays = 5)
        assertEquals(today, model.entries.first().date)
        assertFalse(model.entries.first().isMissed)
        assertEquals("٣ صفحات", model.entries.first().pagesLabel)
        assertEquals(LocalDate(2026, 12, 19), model.entries[1].date)
        assertEquals("صفحة واحدة", model.entries[1].pagesLabel)
        assertTrue(model.entries.first { it.date == LocalDate(2026, 12, 18) }.isMissed)
        assertEquals(LocalDate(2026, 12, 17), model.entries[3].date)
    }

    @Test
    fun summary_countsActiveDaysAverageBestAndMissed() {
        val log = mapOf(
            LocalDate(2026, 12, 18) to 4,
            LocalDate(2026, 12, 19) to 6,
            today to 10,
        )
        val model = buildKhatmaDailyPagesLog(log, today, start, windowDays = 7)
        assertEquals(3, model.summary.activeDaysInWindow)
        assertEquals(4, model.summary.missedDaysInWindow)
        assertEquals("٦٫٧", model.summary.averagePagesLabel)
        assertEquals(10, model.summary.bestDayPages)
        assertEquals("١٠ صفحات", model.summary.bestDayLabel)
    }

    @Test
    fun streaks_currentLongestAndConsistency() {
        val log = mapOf(
            LocalDate(2026, 12, 16) to 2,
            LocalDate(2026, 12, 17) to 2,
            LocalDate(2026, 12, 18) to 2,
            LocalDate(2026, 12, 19) to 2,
            today to 2,
        )
        val model = buildKhatmaDailyPagesLog(log, today, start, windowDays = 7)
        assertEquals(5, model.consistency.currentStreakDays)
        assertEquals(5, model.consistency.longestStreakDays)
        assertFalse(model.consistency.streakAtRiskToday)
    }

    @Test
    fun streakAtRisk_whenTodayUnreadButYesterdayActive() {
        val log = mapOf(
            LocalDate(2026, 12, 18) to 1,
            LocalDate(2026, 12, 19) to 1,
        )
        val model = buildKhatmaDailyPagesLog(log, today, start, windowDays = 5)
        assertEquals(2, model.consistency.currentStreakDays)
        assertTrue(model.consistency.streakAtRiskToday)
        assertEquals(KhatmaDailyLogEncouragement.KeepTodayAlive, model.encouragement)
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
        assertEquals("يوم واحد", formatKhatmaConsecutiveDaysLabel(1))
        assertEquals("يومان متواصلان", formatKhatmaConsecutiveDaysLabel(2))
        assertEquals("٣ أيام متواصلة", formatKhatmaConsecutiveDaysLabel(3))
        assertEquals("١١ يومًا متواصلًا", formatKhatmaConsecutiveDaysLabel(11))
        assertEquals("٠ يوم", formatKhatmaConsecutiveDaysLabel(0))
        assertEquals("لم تُسجَّل قراءة", formatKhatmaMissedReadingLabel(isToday = false))
    }

    @Test
    fun window_clampedToKhatmaAge() {
        val youngStart = LocalDate(2026, 12, 19)
        val model = buildKhatmaDailyPagesLog(mapOf(today to 3), today, youngStart, windowDays = 21)
        assertEquals(2, model.windowDays)
        assertEquals(2, model.pulseBars.size)
    }

    @Test
    fun dailyPageListFormatting_scatteredRangesAndSingles() {
        assertEquals(
            "من ١٠ إلى ١١، وصفحة ٢٠",
            formatKhatmaDailyPageRanges(setOf(10, 11, 20)),
        )
        assertEquals(
            "صفحة ١٥٠",
            formatKhatmaDailyPageRanges(setOf(150)),
        )
        assertEquals(
            "صفحات ١٥٠، ١٥٢، ١٥٤",
            formatKhatmaDailyPageRanges(setOf(150, 152, 154)),
        )
        assertEquals(
            "من ١٧٩ إلى ١٨٥، وصفحة ٢٠٠",
            formatKhatmaDailyPageRanges(setOf(179, 180, 181, 182, 183, 184, 185, 200)),
        )
        assertEquals(
            "من ١ إلى ٢، وصفحة ٥٠ …",
            formatKhatmaDailyPageRanges(setOf(1, 2, 50, 100, 101, 200), maxParts = 2),
        )
    }

    @Test
    fun longestStreak_acrossGap() {
        val log = mapOf(
            start to 1,
            LocalDate(2026, 12, 11) to 1,
            LocalDate(2026, 12, 12) to 1,
            LocalDate(2026, 12, 14) to 1,
            today to 1,
        )
        assertEquals(3, longestReadingStreak(log, start, today))
        assertEquals(1, currentReadingStreak(log, today, start, includeToday = true))
    }
}
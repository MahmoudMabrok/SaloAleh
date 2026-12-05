package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KhatmaPhase2Test {

    private val today = LocalDate(2026, 12, 4)
    private val goal = LocalDate(2026, 12, 14)

    @Test
    fun goalDateFromDailyWird_staysInSyncWithDailyWirdTarget() {
        val read = 100
        val newToday = 0
        val pagesPerDay = 46
        val goal = goalDateForDailyWird(read, newToday, today, pagesPerDay)
        assertEquals(goal, LocalDate(2026, 12, 14))
        assertEquals(
            pagesPerDay,
            dailyWirdTarget(read, newToday, today, goal!!),
        )
    }

    @Test
    fun validWirdPagesRejectsOutOfRange() {
        val remaining = 50
        assertEquals(10, validWirdPagesPerDay(10, remaining))
        assertEquals(null, validWirdPagesPerDay(0, remaining))
        assertEquals(null, validWirdPagesPerDay(51, remaining))
    }

    @Test
    fun dailyWirdCeilsRemainingOverDaysLeft() {
        val daysLeft = daysUntilGoalInclusive(today, goal)
        val remaining = KHATMA_PAGE_COUNT - 100
        assertEquals(ceilDiv(remaining, daysLeft), dailyWirdTarget(100, 0, today, goal))
        assertEquals(2, dailyWirdTarget(603, 1, today, today))
    }

    @Test
    fun averageUsesShorterWindowWhenKhatmaIsYoung() {
        val start = LocalDate(2026, 12, 2)
        val log = mapOf(
            LocalDate(2026, 12, 2) to 4,
            LocalDate(2026, 12, 3) to 6,
            today to 10,
        )
        assertEquals(20.0 / 3, averageNewPagesPerDay(log, today, start, windowDays = 7)!!, 0.001)
    }

    @Test
    fun forecastHiddenWithoutPace() {
        assertNull(averageNewPagesPerDay(emptyMap(), today, today))
        assertNull(
            khatmaFinishForecast(200, today, 0.0, goal),
        )
    }

    @Test
    fun forecastComparesToGoal() {
        val forecast = khatmaFinishForecast(
            remainingPages = 100,
            today = today,
            averagePagesPerDay = 10.0,
            goalDate = goal,
        )!!
        assertEquals(LocalDate(2026, 12, 14), forecast.projectedFinishDate)
        assertTrue(forecast.onTrack == true)
    }

    @Test
    fun reminderSkipsWhenWirdDoneOrDisabled() {
        assertFalse(
            shouldSendKhatmaWirdReminder(
                reminderEnabled = false,
                hasUnreadPages = true,
                goalDate = goal,
                today = today,
                todayWirdTarget = 5,
                newUniquePagesToday = 0,
            ),
        )
        assertFalse(
            shouldSendKhatmaWirdReminder(
                reminderEnabled = true,
                hasUnreadPages = true,
                goalDate = goal,
                today = today,
                todayWirdTarget = 5,
                newUniquePagesToday = 5,
            ),
        )
        assertTrue(
            shouldSendKhatmaWirdReminder(
                reminderEnabled = true,
                hasUnreadPages = true,
                goalDate = null,
                today = today,
                todayWirdTarget = 0,
                newUniquePagesToday = 0,
            ),
        )
    }

    @Test
    fun dailyLogEncodeRoundTrip() {
        val map = mapOf(
            LocalDate(2026, 12, 1) to 3,
            LocalDate(2026, 12, 2) to 7,
        )
        val encoded = tools.mo3ta.salo.data.quran.encodeDailyLog(map)
        assertEquals(map, tools.mo3ta.salo.data.quran.decodeDailyLog(encoded))
    }
}
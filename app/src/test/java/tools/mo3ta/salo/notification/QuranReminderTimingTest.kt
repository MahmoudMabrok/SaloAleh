package tools.mo3ta.salo.notification

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class QuranReminderTimingTest {
    private val cairo = ZoneId.of("Africa/Cairo")
    private val dubai = ZoneId.of("Asia/Dubai")
    private val date = LocalDate.of(2026, 12, 8)

    @Test
    fun eveningSetupTargetsEveningThenNextDayNotEightAm() {
        val setupTime = date.atTime(20, 0).atZone(cairo)
        assertEquals(setupTime, nextQuranReminderCheck(setupTime, null))
        assertEquals(setupTime.plusDays(1), nextQuranReminderCheck(setupTime, null, skipToday = true))
        assertEquals(setupTime, nextQuranReminderCheck(date.atTime(8, 0).atZone(cairo), null))
    }

    @Test
    fun thresholdReachedLaterInTheSameWindowIsNotDeferredByADay() {
        val firstCheck = date.atTime(20, 0).atZone(cairo)
        val eligibleAt = firstCheck.plusMinutes(30)
        assertEquals(eligibleAt, nextQuranReminderCheck(firstCheck, null, true, eligibleAt.toInstant()))
    }

    @Test
    fun lateExecutionIsNotInWindowAndNextCheckIsTomorrowEvening() {
        val late = date.atTime(22, 30).atZone(cairo)
        assertFalse(late in checkNotNull(quranReminderWindow(date, cairo, null)))
        assertEquals(date.plusDays(1).atTime(20, 0).atZone(cairo), nextQuranReminderCheck(late, null))
    }

    @Test
    fun dubaiDoesNotGetAnEarlyNudgeBeforeTheCairoWird() {
        assertNull(quranReminderWindow(date, dubai, LocalTime.of(21, 0)))
        val now = date.atTime(21, 15).atZone(dubai)
        assertEquals(date.plusDays(1).atTime(20, 0).atZone(dubai), nextQuranReminderCheck(now, LocalTime.of(21, 0)))
        val window = checkNotNull(quranReminderWindow(date, dubai, LocalTime.of(19, 0)))
        assertEquals(date.atTime(21, 0).atZone(dubai), window.start)
        assertFalse(date.atTime(20, 59).atZone(dubai) in window)
        assertTrue(date.atTime(21, 0).atZone(dubai) in window)
    }

    @Test
    fun cairoOccurrenceCanBelongToTheNextDeviceDay() {
        val window = checkNotNull(quranReminderWindow(date, dubai, LocalTime.of(23, 30)))
        assertEquals(date.atTime(7, 0).atZone(dubai), window.start)
    }
}

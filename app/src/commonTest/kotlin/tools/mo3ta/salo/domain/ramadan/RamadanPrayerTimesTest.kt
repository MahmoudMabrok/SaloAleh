package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RamadanPrayerTimesTest {

    @Test
    fun cairoPrayerTimesAreOrderedThroughTheDay() {
        val times = computeRamadanPrayerTimes(ramadanCityById("cairo"), LocalDate(2026, 3, 1))
        assertTrue(times.fajr < times.sunrise)
        assertTrue(times.sunrise < times.dhuhr)
        assertTrue(times.dhuhr < times.asr)
        assertTrue(times.asr < times.maghrib)
        assertTrue(times.maghrib < times.isha)
        assertTrue(times.suhoor(20) < times.fajr)
    }

    @Test
    fun formatPrayerClockPadsMinutes() {
        assertEquals("04:05", formatPrayerClock(kotlinx.datetime.LocalTime(4, 5)))
    }
}
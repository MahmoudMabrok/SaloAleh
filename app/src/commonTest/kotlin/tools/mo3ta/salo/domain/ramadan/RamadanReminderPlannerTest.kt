package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import tools.mo3ta.salo.data.ramadan.RamadanReminderType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RamadanReminderPlannerTest {

    private val cairo = ramadanCityById("cairo")
    private val times = computeRamadanPrayerTimes(cairo, LocalDate(2026, 3, 1))

    @Test
    fun suhoorAndIftarFollowPrayerTimes() {
        val suhoor = plannedRamadanReminderTime(
            RamadanReminderType.Suhoor, times, 20, 4, 0, 5, 30,
        )
        assertEquals(times.suhoor(20), suhoor)
        val iftar = plannedRamadanReminderTime(
            RamadanReminderType.Iftar, times, 20, 4, 0, 5, 30,
        )
        assertEquals(times.maghrib, iftar)
    }

    @Test
    fun zakatReminderOnlyLastTwoDays() {
        assertNull(
            plannedRamadanReminderTime(
                RamadanReminderType.ZakatFitr, times, 20, 10, 0, 20, 30,
            ),
        )
        val ok = plannedRamadanReminderTime(
            RamadanReminderType.ZakatFitr, times, 20, 10, 0, 29, 30,
        )
        assertEquals(LocalTime(10, 0), ok)
    }
}
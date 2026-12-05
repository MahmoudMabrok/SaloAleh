package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RamadanLastTenTest {

    @Test
    fun lastTenStartsAt21For30DayMonth() {
        assertEquals(21, ramadanLastTenFirstDay(30))
        assertTrue(isRamadanLastTenDay(21, 30))
        assertFalse(isRamadanLastTenDay(20, 30))
    }

    @Test
    fun lastTenUsesFinalTenDaysFor29DayMonth() {
        assertEquals(20, ramadanLastTenFirstDay(29))
        assertTrue(isRamadanZakatFitrWindow(28, 29))
        assertTrue(isRamadanZakatFitrWindow(29, 29))
        assertFalse(isRamadanZakatFitrWindow(27, 29))
    }

    @Test
    fun teaserWindowIsOneToSevenDays() {
        val start = LocalDate(2027, 2, 8)
        assertEquals(null, ramadanCountdownTeaserDaysUntil(start, LocalDate(2027, 1, 31)))
        assertEquals(7, ramadanCountdownTeaserDaysUntil(start, LocalDate(2027, 2, 1)))
        assertEquals(3, ramadanCountdownTeaserDaysUntil(start, LocalDate(2027, 2, 5)))
        assertEquals(1, ramadanCountdownTeaserDaysUntil(start, LocalDate(2027, 2, 7)))
        assertEquals(null, ramadanCountdownTeaserDaysUntil(start, LocalDate(2027, 2, 8)))
        assertEquals(null, ramadanCountdownTeaserDaysUntil(start, LocalDate(2027, 1, 20)))
    }
}
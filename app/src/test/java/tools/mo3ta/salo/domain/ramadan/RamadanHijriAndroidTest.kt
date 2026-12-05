package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.junit.Assert.assertEquals
import org.junit.Test
import tools.mo3ta.salo.platform.HijriCalendarPlatform

class RamadanHijriAndroidTest {
    @Test
    fun ummAlQuraRamadan1447StartsFebruary2026() {
        val hijri = HijriCalendarPlatform.gregorianToHijri(LocalDate(2026, 2, 18))
        assertEquals(HIJRI_MONTH_RAMADAN, hijri.month)
        assertEquals(1, hijri.day)
    }

    @Test
    fun startOffsetShiftsWindow() {
        val today = LocalDate(2026, 2, 20)
        val base = resolveRamadanWindow(today, startOffsetDays = 0, explicitStart = null)!!
        val shifted = resolveRamadanWindow(today, startOffsetDays = 1, explicitStart = null)!!
        assertEquals(
            base.officialStart.plus(DatePeriod(days = 1)),
            shifted.adjustedStart,
        )
        val dayIndex = ramadanDayIndex(shifted, today)
        val baseIndex = ramadanDayIndex(base, today)!!
        assertEquals(baseIndex - 1, dayIndex!!)
    }
}
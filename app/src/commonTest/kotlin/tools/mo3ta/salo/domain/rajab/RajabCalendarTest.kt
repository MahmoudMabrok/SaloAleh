package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.ramadan.HIJRI_MONTH_RAMADAN
import tools.mo3ta.salo.platform.HijriCalendarPlatform
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RajabCalendarTest {

    @Test
    fun dec132026IsFourthRajab1448() {
        val hijri = HijriCalendarPlatform.gregorianToHijri(LocalDate(2026, 12, 13))
        assertEquals(1448, hijri.year)
        assertEquals(HIJRI_MONTH_RAJAB, hijri.month)
        assertEquals(4, hijri.day)
    }

    @Test
    fun prepSeasonRajabAndShabanOnly() {
        val rajab = HijriCalendarPlatform.gregorianToHijri(LocalDate(2026, 12, 13))
        assertTrue(isRajabPrepSeason(rajab))
        assertTrue(isRajabMonth(rajab))

        val shaban = HijriCalendarPlatform.gregorianToHijri(LocalDate(2027, 1, 20))
        assertEquals(HIJRI_MONTH_SHABAN, shaban.month)
        assertTrue(isRajabPrepSeason(shaban))
        assertFalse(isRajabMonth(shaban))
    }

    @Test
    fun firstShaban1448Gregorian() {
        val start = firstDayOfShabanGregorian(1448)
        val hijri = HijriCalendarPlatform.gregorianToHijri(start)
        assertEquals(1448, hijri.year)
        assertEquals(HIJRI_MONTH_SHABAN, hijri.month)
        assertEquals(1, hijri.day)
    }

    @Test
    fun lastDayOfRajab1448Gregorian() {
        val end = lastDayOfRajabGregorian(1448)
        val hijri = HijriCalendarPlatform.gregorianToHijri(end)
        assertEquals(1448, hijri.year)
        assertEquals(HIJRI_MONTH_RAJAB, hijri.month)
        val daysInMonth = HijriCalendarPlatform.daysInHijriMonth(1448, HIJRI_MONTH_RAJAB)
        assertEquals(daysInMonth, hijri.day)
        assertTrue(end >= LocalDate(2026, 12, 13))
    }
}
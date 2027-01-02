package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import tools.mo3ta.salo.domain.ramadan.HIJRI_MONTH_RAMADAN
import tools.mo3ta.salo.domain.ramadan.HijriParts
import tools.mo3ta.salo.domain.rajab.HIJRI_MONTH_RAJAB
import tools.mo3ta.salo.domain.rajab.HIJRI_MONTH_SHABAN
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
        // Same chronology as «٤ رجب ١٤٤٨» on 2026-12-13 (see dec132026IsFourthRajab1448).
        assertEquals(LocalDate(2027, 1, 9), start)
        assertEquals(
            start,
            HijriCalendarPlatform.hijriToGregorian(HijriParts(1448, HIJRI_MONTH_SHABAN, 1)),
        )
    }

    @Test
    fun shabanUnlockExactlyOnFirstGregorianDay1448() {
        val unlockDay = firstDayOfShabanGregorian(1448)
        assertFalse(isShabanMonthOn(unlockDay.minus(DatePeriod(days = 1))))
        assertTrue(isShabanMonthOn(unlockDay))
        assertEquals(1448, shabanHijriYearForPrep(unlockDay))
        assertFalse(isShabanMonthOn(LocalDate(2026, 12, 13)))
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

    @Test
    fun monthCertificate_unlockedOnlyInLastThreeRajabDaysOrAfter() {
        val year = 1448
        val lastDay = lastDayOfRajabGregorian(year)
        val daysInRajab = HijriCalendarPlatform.daysInHijriMonth(year, HIJRI_MONTH_RAJAB)
        val firstOfLastThree = HijriCalendarPlatform.hijriToGregorian(
            HijriParts(year, HIJRI_MONTH_RAJAB, daysInRajab - 2),
        )
        val midRajab = LocalDate(2026, 12, 20)
        assertFalse(isRajabPrepMonthCertificateUnlocked(RajabPrepMonth.Rajab, midRajab))
        assertFalse(
            isRajabPrepMonthCertificateUnlocked(
                RajabPrepMonth.Rajab,
                firstOfLastThree.minus(DatePeriod(days = 1)),
            ),
        )
        assertTrue(isRajabPrepMonthCertificateUnlocked(RajabPrepMonth.Rajab, firstOfLastThree))
        assertTrue(isRajabPrepMonthCertificateUnlocked(RajabPrepMonth.Rajab, lastDay))
        assertTrue(
            isRajabPrepMonthCertificateUnlocked(
                RajabPrepMonth.Rajab,
                firstDayOfShabanGregorian(year),
            ),
        )
    }

    @Test
    fun monthCertificate_shabanLockedDuringRajab() {
        val rajabDay = LocalDate(2026, 12, 13)
        assertFalse(isRajabPrepMonthCertificateUnlocked(RajabPrepMonth.Shaban, rajabDay))
        val shabanMid = LocalDate(2027, 1, 20)
        assertFalse(isRajabPrepMonthCertificateUnlocked(RajabPrepMonth.Shaban, shabanMid))
    }
}
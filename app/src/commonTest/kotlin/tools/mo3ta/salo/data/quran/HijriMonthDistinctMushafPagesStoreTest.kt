package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.rajab.firstDayOfRajabGregorian
import tools.mo3ta.salo.domain.rajab.firstDayOfShabanGregorian
import tools.mo3ta.salo.domain.rajab.hijriMonthKey
import tools.mo3ta.salo.platform.HijriCalendarPlatform

class HijriMonthDistinctMushafPagesStoreTest {

  @Test
    fun repeatPageInSameMonth_countsOnce() {
        val settings = MapSettings()
        val distinct = HijriMonthDistinctMushafPagesStore(settings)
        val khatma = KhatmaStore(settings, distinct)
        val day = LocalDate(2026, 12, 13)
        val monthKey = hijriMonthKey(HijriCalendarPlatform.gregorianToHijri(day))

        assertTrue(khatma.markPages(day, listOf(5, 6)).khatma.pages.contains(5))
        assertFalse(distinct.recordNewPages(day, listOf(5)))
        khatma.markPages(day, listOf(5, 7))
        assertEquals(3, distinct.distinctCount(monthKey))
    }

    @Test
    fun monthRollover_startsFreshCount() {
        val settings = MapSettings()
        val distinct = HijriMonthDistinctMushafPagesStore(settings)
        val khatma = KhatmaStore(settings, distinct)
        val hijriYear = 1448
        val rajabDay = firstDayOfRajabGregorian(hijriYear)
        val shabanDay = firstDayOfShabanGregorian(hijriYear)
        val rajabKey = hijriMonthKey(HijriCalendarPlatform.gregorianToHijri(rajabDay))
        val shabanKey = hijriMonthKey(HijriCalendarPlatform.gregorianToHijri(shabanDay))

        khatma.markPages(rajabDay, listOf(1, 2, 3))
        assertEquals(3, distinct.distinctCount(rajabKey))

        khatma.markPages(shabanDay, listOf(2, 4))
        assertEquals(3, distinct.distinctCount(rajabKey))
        assertEquals(2, distinct.distinctCount(shabanKey))
    }
}
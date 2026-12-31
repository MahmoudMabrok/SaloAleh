package tools.mo3ta.salo.domain.rajab

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.quran.HijriMonthDistinctMushafPagesStore
import tools.mo3ta.salo.data.rajab.RajabSadaqaAmountStore
import tools.mo3ta.salo.data.rajab.RajabSadaqaPrivateMonthTotals
import tools.mo3ta.salo.data.rajab.RajabSadaqaRepository
import tools.mo3ta.salo.data.rajab.RajabWirdAttestationStore
import tools.mo3ta.salo.data.rajab.RajabWirdMonthlyStatsStore
import tools.mo3ta.salo.platform.HijriCalendarPlatform

class RajabWirdMonthlyStatsTest {

    @Test
    fun formatRajabDistinctMushafPagesPhrase_arabicAgreement() {
        assertEquals("صفحة واحدة دون تكرار", formatRajabDistinctMushafPagesPhrase(1))
        assertEquals("٢ صفحتان دون تكرار", formatRajabDistinctMushafPagesPhrase(2))
        assertEquals("٥ صفحات دون تكرار", formatRajabDistinctMushafPagesPhrase(5))
        assertEquals("١١ صفحة دون تكرار", formatRajabDistinctMushafPagesPhrase(11))
        assertEquals("٤٥ صفحة دون تكرار", formatRajabDistinctMushafPagesPhrase(45))
    }

    @Test
    fun formatRajabWirdCompletionDaysLabel_arabicAgreement() {
        assertEquals("يوم واحد", formatRajabWirdCompletionDaysLabel(1))
        assertEquals("يومان", formatRajabWirdCompletionDaysLabel(2))
        assertEquals("٥ أيام", formatRajabWirdCompletionDaysLabel(5))
        assertEquals("١١ يومًا", formatRajabWirdCompletionDaysLabel(11))
    }

    @Test
    fun recordCompletion_isIdempotentPerDay() {
        val settings = MapSettings()
        val store = RajabWirdMonthlyStatsStore(
            settings,
            RajabWirdAttestationStore(settings),
            RajabSadaqaPrivateMonthTotals(RajabSadaqaRepository(RajabSadaqaAmountStore(settings))),
            HijriMonthDistinctMushafPagesStore(settings),
        )
        val day = LocalDate(2026, 12, 13)
        assertTrue(store.recordCompletion(day, RajabWirdId.KhatmaWird))
        assertFalse(store.recordCompletion(day, RajabWirdId.KhatmaWird))
        val hijri = HijriCalendarPlatform.gregorianToHijri(day)
        val snapshot = store.snapshot(hijriMonthKey(hijri))!!
        val line = snapshot.perWird.first { it.wirdId == RajabWirdId.KhatmaWird }
        assertEquals(1, line.completionDays)
    }

    @Test
    fun longestStreak_countsContiguousDaysOnly() {
        val year = 1448
        val month = HIJRI_MONTH_RAJAB
        val start = firstDayOfRajabGregorian(year)
        val dates = setOf(
            start,
            LocalDate.fromEpochDays(start.toEpochDays() + 1),
            LocalDate.fromEpochDays(start.toEpochDays() + 3),
        )
        assertEquals(2, longestStreakInMonth(dates, year, month))
        assertEquals(2, longestStreakOverallInMonth(mapOf(RajabWirdId.KhatmaWird to dates), year, month))
    }

    @Test
    fun unionDaysActive_countsDistinctDaysAcrossWirds() {
        val year = 1448
        val month = HIJRI_MONTH_RAJAB
        val d0 = firstDayOfRajabGregorian(year)
        val d1 = LocalDate.fromEpochDays(d0.toEpochDays() + 1)
        val active = unionDaysActiveInMonth(
            mapOf(
                RajabWirdId.KhatmaWird to setOf(d0),
                RajabWirdId.AlBaqara to setOf(d0, d1),
            ),
            year,
            month,
        )
        assertEquals(2, active)
    }
}
package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RajabSadaqaPrepDisplayTest {

    private val rajabDay = LocalDate(2026, 12, 13)
    private val shabanDay = LocalDate(2027, 2, 5)

    @Test
    fun formatHijriMonthLabelArabic_rajabAndShaban() {
        assertEquals("شهر رجب", formatHijriMonthLabelArabic(HIJRI_MONTH_RAJAB))
        assertEquals("شهر شعبان", formatHijriMonthLabelArabic(HIJRI_MONTH_SHABAN))
    }

    @Test
    fun rajabHijriMonthForPrepMonth_matchesPrepWindow() {
        val rajabInRajab = checkNotNull(rajabHijriMonthForPrepMonth(RajabPrepMonth.Rajab, rajabDay))
        assertEquals(HIJRI_MONTH_RAJAB, rajabInRajab.month)

        val shabanInRajab = checkNotNull(rajabHijriMonthForPrepMonth(RajabPrepMonth.Shaban, rajabDay))
        assertEquals(HIJRI_MONTH_SHABAN, shabanInRajab.month)

        val shabanInShaban = checkNotNull(rajabHijriMonthForPrepMonth(RajabPrepMonth.Shaban, shabanDay))
        assertEquals(HIJRI_MONTH_SHABAN, shabanInShaban.month)
    }

    @Test
    fun communitySadaqaMonth_onlyWhenPrepMonthIsCurrentCairoHijriMonth() {
        val serverMonth = 890_000L
        assertEquals(
            serverMonth,
            communitySadaqaMonthForPrepMonth(RajabPrepMonth.Rajab, rajabDay, serverMonth),
        )
        assertEquals(
            0L,
            communitySadaqaMonthForPrepMonth(RajabPrepMonth.Shaban, rajabDay, serverMonth),
        )
        assertEquals(
            serverMonth,
            communitySadaqaMonthForPrepMonth(RajabPrepMonth.Shaban, shabanDay, serverMonth),
        )
        assertEquals(
            0L,
            communitySadaqaMonthForPrepMonth(RajabPrepMonth.Rajab, shabanDay, serverMonth),
        )
    }

    @Test
    fun rajabSadaqaCardSnapshot_labelsFollowPrepMonth() {
        val rajabCard = rajabSadaqaCardSnapshot(
            prepMonth = RajabPrepMonth.Rajab,
            today = rajabDay,
            personalMonthTotal = 4_200,
            communityMonthFromServer = 890_000,
        )
        assertEquals("شهر رجب", rajabCard.hijriMonthLabel)
        assertEquals(4_200, rajabCard.personalMonthTotal)
        assertEquals(890_000, rajabCard.communityMonthTotal)

        val shabanCardDuringRajab = rajabSadaqaCardSnapshot(
            prepMonth = RajabPrepMonth.Shaban,
            today = rajabDay,
            personalMonthTotal = 100,
            communityMonthFromServer = 890_000,
        )
        assertEquals("شهر شعبان", shabanCardDuringRajab.hijriMonthLabel)
        assertEquals(100, shabanCardDuringRajab.personalMonthTotal)
        assertEquals(0, shabanCardDuringRajab.communityMonthTotal)

        val shabanCard = rajabSadaqaCardSnapshot(
            prepMonth = RajabPrepMonth.Shaban,
            today = shabanDay,
            personalMonthTotal = 4_200,
            communityMonthFromServer = 890_000,
        )
        assertEquals("شهر شعبان", shabanCard.hijriMonthLabel)
        assertTrue(shabanCard.hijriMonthLabel.contains("شعبان"))
        assertFalse(shabanCard.hijriMonthLabel.contains("رجب"))
        assertEquals(890_000, shabanCard.communityMonthTotal)
    }
}
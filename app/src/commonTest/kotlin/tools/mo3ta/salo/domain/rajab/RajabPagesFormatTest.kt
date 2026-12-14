package tools.mo3ta.salo.domain.rajab

import kotlin.test.Test
import kotlin.test.assertEquals

class RajabPagesFormatTest {

    @Test
    fun pagesPerDay_pluralBetweenThreeAndTen() {
        assertEquals("٥ صفحات يوميًا", formatRajabPagesPerDay(5))
    }

    @Test
    fun pagesPerDay_singularElevenPlus() {
        assertEquals("١١ صفحة يوميًا", formatRajabPagesPerDay(11))
    }

    @Test
    fun khatmaDailyProgress_usesTargetNounAgreement() {
        assertEquals("٦ من ١٠ صفحات اليوم", formatRajabKhatmaDailyProgress(6, 10))
        assertEquals("٦ من ١٥ صفحة اليوم", formatRajabKhatmaDailyProgress(6, 15))
    }

    @Test
    fun salawatProgress_usesMin() {
        assertEquals("٦٢٠ من ١٠٠٠", formatRajabSalawatDailyProgress(620, 1000))
    }
}
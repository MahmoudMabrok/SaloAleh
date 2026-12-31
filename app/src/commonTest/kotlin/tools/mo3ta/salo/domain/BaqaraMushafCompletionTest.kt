package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import tools.mo3ta.salo.data.quran.MushafPageIndex
import tools.mo3ta.salo.data.quran.PageDwellCounter

class BaqaraMushafCompletionTest {

    @Test
    fun endPage_isLastMadinahPageOfSurahAlBaqara() {
        val surah = MushafPageIndex.surahs.first { it.number == 2 }
        assertEquals(49, surah.endPage)
        assertEquals(surah.endPage, ALBAQARA_MUSHAF_END_PAGE)
    }

    @Test
    fun shouldAutoRecord_onlyOnEndPageWithOpenSession() {
        assertTrue(
            BaqaraMushafCompletion.shouldAutoRecord(
                qualifiedPage = ALBAQARA_MUSHAF_END_PAGE,
                mushafSessionOpen = true,
                suppressAutoBecauseCountedSinceLastMushafClose = false,
                alreadyRecordedThisMushafSession = false,
            ),
        )
        assertFalse(
            BaqaraMushafCompletion.shouldAutoRecord(
                qualifiedPage = ALBAQARA_MUSHAF_END_PAGE - 1,
                mushafSessionOpen = true,
                suppressAutoBecauseCountedSinceLastMushafClose = false,
                alreadyRecordedThisMushafSession = false,
            ),
        )
        assertFalse(
            BaqaraMushafCompletion.shouldAutoRecord(
                qualifiedPage = ALBAQARA_MUSHAF_END_PAGE,
                mushafSessionOpen = false,
                suppressAutoBecauseCountedSinceLastMushafClose = false,
                alreadyRecordedThisMushafSession = false,
            ),
        )
    }

    @Test
    fun shouldAutoRecord_respectsManualBeforeMushafAndSessionCap() {
        assertFalse(
            BaqaraMushafCompletion.shouldAutoRecord(
                qualifiedPage = ALBAQARA_MUSHAF_END_PAGE,
                mushafSessionOpen = true,
                suppressAutoBecauseCountedSinceLastMushafClose = true,
                alreadyRecordedThisMushafSession = false,
            ),
        )
        assertFalse(
            BaqaraMushafCompletion.shouldAutoRecord(
                qualifiedPage = ALBAQARA_MUSHAF_END_PAGE,
                mushafSessionOpen = true,
                suppressAutoBecauseCountedSinceLastMushafClose = false,
                alreadyRecordedThisMushafSession = true,
            ),
        )
    }

    @Test
    fun endPage_requiresMushafDwell_likeOtherPages() {
        val counter = PageDwellCounter()
        counter.onPageRendered(ALBAQARA_MUSHAF_END_PAGE, nowMs = 0L)
        assertNull(
            counter.onPageRendered(ALBAQARA_MUSHAF_END_PAGE, nowMs = PageDwellCounter.MIN_VISIBLE_MS - 1),
        )
        assertEquals(
            ALBAQARA_MUSHAF_END_PAGE,
            counter.onPageRendered(ALBAQARA_MUSHAF_END_PAGE, nowMs = PageDwellCounter.MIN_VISIBLE_MS + 1),
        )
    }
}
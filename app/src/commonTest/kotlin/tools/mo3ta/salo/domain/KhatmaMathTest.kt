package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KhatmaMathTest {

    @Test
    fun uniquePagesAdvanceAndRepeatsDoNot() {
        val first = applyUniquePages(emptySet(), listOf(1, 2, 3))
        assertEquals(setOf(1, 2, 3), first)
        val again = applyUniquePages(first, listOf(2, 3, 4))
        assertEquals(setOf(1, 2, 3, 4), again)
        assertEquals(1, again.size - first.size)
    }

    @Test
    fun planCountsEveryPageForTheChallengeAndOnlyNewPagesForTheKhatma() {
        val plan = planKhatmaLog(listOf(1, 2, 3, 4), already = setOf(2, 3), capRemaining = 100)
        assertEquals(4, plan.challengeCount)
        assertEquals(2, plan.newForKhatma)
        assertEquals(2, plan.alreadyRead)
        assertEquals(listOf(1, 2, 3, 4), plan.pages)
    }

    @Test
    fun planDropsTheTailPastTheDailyCap() {
        val plan = planKhatmaLog((1..10).toList(), already = emptySet(), capRemaining = 4)
        assertEquals(listOf(1, 2, 3, 4), plan.pages)
        assertEquals(4, plan.challengeCount)
        assertEquals(4, plan.newForKhatma)
    }

    @Test
    fun rangeIsInclusiveAndRejectsAReversedOrIllegalBound() {
        assertEquals(listOf(40, 41, 42), pagesForRange(40, 42))
        assertEquals(listOf(7), pagesForRange(7, 7))
        assertNull(pagesForRange(42, 40))
        assertNull(pagesForRange(0, 3))
        assertNull(pagesForRange(600, 605))
    }

    @Test
    fun countContinuesFromTheLastPageAndStopsAt604() {
        assertEquals(listOf(1, 2), pagesForCount(lastPage = null, count = 2))
        assertEquals(listOf(11, 12, 13), pagesForCount(lastPage = 10, count = 3))
        assertEquals(listOf(604), pagesForCount(lastPage = 603, count = 5))
        assertEquals(emptyList(), pagesForCount(lastPage = 604, count = 5))
        assertEquals(emptyList(), pagesForCount(lastPage = 10, count = 0))
    }

    @Test
    fun repeatingARangeDoesNotAddKhatmaPagesButStillCountsForTheChallenge() {
        val already = (1..10).toSet()
        val plan = planKhatmaLog(pagesForRange(8, 12)!!, already, capRemaining = 100)
        assertEquals(5, plan.challengeCount)
        assertEquals(2, plan.newForKhatma)
        assertEquals(3, plan.alreadyRead)
        assertEquals(setOf(11, 12), applyUniquePages(already, plan.pages) - already)
    }

    @Test
    fun unreadRangesMergeAcrossSurahs() {
        val read = (1..49).toSet() + (300..340).toSet()
        val ranges = unreadRanges(read)
        assertEquals(listOf(50 to 299, 341 to 604), ranges.map { it.fromPage to it.toPage })
        assertEquals(250, ranges[0].pageCount)
        assertEquals(264, ranges[1].pageCount)
        assertEquals("آل عمران", ranges[0].startSurah)
        assertEquals("الكهف", ranges[0].endSurah)
        assertEquals("الحج", ranges[1].startSurah)
        assertEquals("الناس", ranges[1].endSurah)
    }

    @Test
    fun aSingleUnreadPageIsOneRange() {
        val read = (1..KHATMA_PAGE_COUNT).toSet() - 106
        val range = unreadRanges(read).single()
        assertEquals(106, range.fromPage)
        assertEquals(106, range.toPage)
        assertEquals(1, range.pageCount)
        assertEquals("النساء", range.startSurah)
        assertEquals("المائدة", range.endSurah)
    }

    @Test
    fun noRangesWhenEveryPageIsRead() {
        assertEquals(emptyList(), unreadRanges((1..KHATMA_PAGE_COUNT).toSet()))
    }

    @Test
    fun nothingReadIsOneRangeCoveringTheMushaf() {
        val range = unreadRanges(emptySet()).single()
        assertEquals(1, range.fromPage)
        assertEquals(KHATMA_PAGE_COUNT, range.toPage)
        assertEquals("الفاتحة", range.startSurah)
        assertEquals("الناس", range.endSurah)
    }

    @Test
    fun daysAreInclusive() {
        val start = LocalDate(2026, 1, 1)
        assertEquals(1, khatmaDays(start, start))
        assertEquals(3, khatmaDays(start, LocalDate(2026, 1, 3)))
        assertEquals(32, khatmaDays(start, LocalDate(2026, 2, 1)))
    }

    @Test
    fun firstUnreadIsTheLowestMissingPage() {
        assertEquals(1, firstUnreadPage(emptySet()))
        assertEquals(3, firstUnreadPage(setOf(1, 2, 4)))
        assertNull(firstUnreadPage((1..KHATMA_PAGE_COUNT).toSet()))
    }

    @Test
    fun mushafPageValidationCoversTheFullMushaf() {
        assertFalse(isValidMushafPage(0))
        assertTrue(isValidMushafPage(1))
        assertTrue(isValidMushafPage(604))
        assertFalse(isValidMushafPage(605))
    }

    @Test
    fun surahStartPagesMatchTheMushafIndex() {
        assertNull(startPageForSurah(0))
        assertEquals(1, startPageForSurah(1))
        assertEquals(2, startPageForSurah(2))
        assertEquals(50, startPageForSurah(3))
        assertEquals(604, startPageForSurah(114))
        assertNull(startPageForSurah(115))
    }

    @Test
    fun paceUsesCompletedKhatmasOnly() {
        assertNull(khatmaPace(emptyList()).fastestDays)
        val pace = khatmaPace(listOf(30, 10, 20))
        assertEquals(10, pace.fastestDays)
        assertEquals("20", pace.averageDaysLabel)
    }

    @Test
    fun unreadBehindLastCountsGapsBeforeLastPage() {
        val read = (50..241).toSet() + (293..304).toSet()
        assertEquals(19, unreadBehindLast(read, 241))
        assertEquals(0, unreadBehindLast(read, null))
    }
}

package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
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
    fun unreadGapsCollapseRunsPerSurah() {
        val read = (1..39).toSet() + (50..KHATMA_PAGE_COUNT).toSet()
        val baqara = unreadGaps(read).filter { it.surahName == "البقرة" }
        assertEquals(listOf(KhatmaGap("البقرة", 2, 40, 49)), baqara)
    }

    @Test
    fun aHoleInsideASurahIsItsOwnGap() {
        val read = (2..39).toSet() + (45..49).toSet()
        val baqara = unreadGaps(read).filter { it.surahNumber == 2 }
        assertEquals(40, baqara.single().fromPage)
        assertEquals(44, baqara.single().toPage)
    }

    @Test
    fun aSharedPageIsListedForBothSurahs() {
        val read = (1..KHATMA_PAGE_COUNT).toSet() - 106
        val gaps = unreadGaps(read).filter { it.fromPage == 106 }
        assertEquals(setOf(4, 5), gaps.map { it.surahNumber }.toSet())
        assertTrue(gaps.all { it.toPage == 106 })
    }

    @Test
    fun noGapsWhenEveryPageIsRead() {
        assertEquals(emptyList(), unreadGaps((1..KHATMA_PAGE_COUNT).toSet()))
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
    fun paceUsesCompletedKhatmasOnly() {
        assertNull(khatmaPace(emptyList()).fastestDays)
        val pace = khatmaPace(listOf(30, 10, 20))
        assertEquals(10, pace.fastestDays)
        assertEquals("20", pace.averageDaysLabel)
    }
}

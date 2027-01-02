package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.MapSettings
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.presentation.toKhatmaUi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KhatmaStoreTest {

    private val today = LocalDate(2026, 12, 1)
    private val later = LocalDate(2026, 12, 10)

    @Test
    fun firstOpenStartsKhatmaOneTodayWithAnEmptySet() {
        val store = KhatmaStore(MapSettings())
        val khatma = store.current(today)
        assertEquals(1, khatma.number)
        assertEquals(today, khatma.start)
        assertNull(khatma.end)
        assertEquals(emptySet(), khatma.pages)
        assertNull(khatma.lastPage)
        assertEquals(1, khatma.daysOn(today))
    }

    @Test
    fun aRepeatDoesNotAdvanceKhatmaOrMoveLastPage() {
        val store = KhatmaStore(MapSettings())
        store.markPages(today, listOf(4, 5))
        val again = store.markPages(today, listOf(5))
        assertEquals(setOf(4, 5), again.khatma.pages)
        assertEquals(5, again.khatma.lastPage)
        assertFalse(again.newlyCompleted)
        assertEquals(setOf(4, 5), store.readToday(today))
    }

    @Test
    fun rereadPagesLeaveLastPageUnchanged() {
        val store = KhatmaStore(MapSettings())
        store.markPages(today, listOf(1, 2, 100))
        assertEquals(100, store.current(today).lastPage)
        store.markPages(today, listOf(293, 294, 295, 296, 297, 298, 299, 300))
        assertEquals(300, store.current(today).lastPage)
        val afterKahf = store.markPages(today, listOf(293, 294, 295))
        assertEquals(300, afterKahf.khatma.lastPage)
        assertEquals(11, store.newUniquePagesOn(1, today))
    }

    @Test
    fun newPageAheadOfLastPageUpdatesResume() {
        val store = KhatmaStore(MapSettings())
        store.markPages(today, listOf(10, 11, 50))
        assertEquals(50, store.current(today).lastPage)
        store.markPages(today, listOf(10, 11))
        assertEquals(50, store.current(today).lastPage)
        val ahead = store.markPages(today, listOf(55))
        assertEquals(55, ahead.khatma.lastPage)
    }

    @Test
    fun dailyLogPagesRecordsNewUniquePagesPerDay() {
        val store = KhatmaStore(MapSettings())
        store.markPages(today, listOf(3, 4, 5))
        store.markPages(today, listOf(5, 6))
        assertEquals(setOf(3, 4, 5, 6), store.dailyLogPages(1)[today])
        store.markPages(later, listOf(7))
        assertEquals(setOf(7), store.dailyLogPages(1)[later])
    }

    @Test
    fun countLoggingContinuesFromTheLastPage() {
        val store = KhatmaStore(MapSettings())
        store.markPages(today, listOf(10))
        val last = store.current(today).lastPage
        val next = tools.mo3ta.salo.domain.pagesForCount(last, 3)
        val marked = store.markPages(today, next)
        assertEquals(setOf(10, 11, 12, 13), marked.khatma.pages)
        assertEquals(13, marked.khatma.lastPage)
    }

    @Test
    fun completingOpensTheNextKhatmaEmpty() {
        val store = KhatmaStore(MapSettings())
        val done = store.markPages(today, (1..KHATMA_PAGE_COUNT).toList())
        assertTrue(done.newlyCompleted)
        assertTrue(done.khatma.isComplete)
        assertEquals(today, done.khatma.end)
        assertEquals(1, done.khatma.daysOn(later))
        val finished = store.toKhatmaUi(today)
        assertEquals(1, finished.fastestDays)
        assertEquals("1", finished.averageDaysLabel)
        assertFalse(finished.history.single().inProgress)

        val next = store.startNext(later)
        assertEquals(2, next.number)
        assertEquals(later, next.start)
        assertEquals(emptySet(), next.pages)
        assertNull(next.end)
        assertEquals(1, store.archived().size)
        assertEquals(1, store.archived().single().number)
        assertEquals(today, store.archived().single().end)
        assertEquals(emptySet(), store.readToday(later))
    }

    @Test
    fun startNextDoesNothingUntilTheKhatmaIsComplete() {
        val store = KhatmaStore(MapSettings())
        store.markPages(today, listOf(1))
        val same = store.startNext(later)
        assertEquals(1, same.number)
        assertEquals(setOf(1), same.pages)
        assertTrue(store.archived().isEmpty())
    }

    @Test
    fun seedMarksOneThroughNWithoutCallingThemReadToday() {
        val store = KhatmaStore(MapSettings())
        val seeded = store.seedThrough(today, 40)
        assertEquals((1..40).toSet(), seeded.khatma.pages)
        assertEquals(40, seeded.khatma.lastPage)
        assertEquals(emptySet(), store.readToday(today))
        assertTrue(store.seedResolved())
        assertFalse(seeded.newlyCompleted)
    }

    @Test
    fun seedDoesNotOverwritePagesAlreadyLogged() {
        val store = KhatmaStore(MapSettings())
        store.markPages(today, listOf(600))
        val seeded = store.seedThrough(today, 10)
        assertEquals(setOf(600), seeded.khatma.pages)
    }

    @Test
    fun dailyLogRecordsOnlyNewUniquePagesPerDay() {
        val store = KhatmaStore(MapSettings())
        store.markPages(today, listOf(1, 2, 3))
        assertEquals(3, store.newUniquePagesOn(1, today))
        store.markPages(today, listOf(2, 3, 4))
        assertEquals(4, store.newUniquePagesOn(1, today))
        store.markPages(later, listOf(5))
        assertEquals(1, store.newUniquePagesOn(1, later))
    }

    @Test
    fun goalClearsWhenStartingNextKhatma() {
        val store = KhatmaStore(MapSettings())
        store.setGoal(1, later)
        assertEquals(later, store.goalDate(1))
        store.markPages(today, (1..KHATMA_PAGE_COUNT).toList())
        store.startNext(later)
        assertNull(store.goalDate(2))
    }

    @Test
    fun readTodayResetsOnTheNextDayWhileTheKhatmaKeepsItsPages() {
        val store = KhatmaStore(MapSettings())
        store.markPages(today, listOf(3))
        assertEquals(emptySet(), store.readToday(later))
        assertEquals(setOf(3), store.current(later).pages)
        assertEquals(10, store.current(later).daysOn(later))
    }
}

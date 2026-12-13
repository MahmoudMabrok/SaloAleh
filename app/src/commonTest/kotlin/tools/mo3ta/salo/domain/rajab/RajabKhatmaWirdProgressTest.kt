package tools.mo3ta.salo.domain.rajab

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT

class RajabKhatmaWirdProgressTest {

    @Test
    fun mushafPagesAdvanceRajabKhatmaViaKhatmaStore() {
        val store = KhatmaStore(MapSettings())
        val today = LocalDate(2026, 12, 13)
        val goal = LocalDate(2026, 12, 20)
        val khatma = store.current(today)
        store.setGoal(khatma.number, goal)

        store.markPages(today, listOf(1, 2, 3))
        val after = store.current(today)
        val progress = rajabKhatmaWirdProgress(
            uniquePagesRead = after.pages.size,
            todayNew = store.todayNewCount(today),
            today = today,
            goalDate = store.goalDate(khatma.number),
            khatmaComplete = after.isComplete,
        )
        assertEquals(3, progress.todayNew)
        assertTrue(progress.target > 0)
        assertFalse(progress.objectiveMet)

        val target = progress.target
        val pages = (4..(3 + target)).toList()
        store.markPages(today, pages)
        val done = rajabKhatmaWirdProgress(
            uniquePagesRead = store.current(today).pages.size,
            todayNew = store.todayNewCount(today),
            today = today,
            goalDate = goal,
            khatmaComplete = store.current(today).isComplete,
        )
        assertTrue(done.objectiveMet)
        assertTrue(done.todayNew >= target)
        assertTrue(store.current(today).pages.size <= KHATMA_PAGE_COUNT)
    }
}
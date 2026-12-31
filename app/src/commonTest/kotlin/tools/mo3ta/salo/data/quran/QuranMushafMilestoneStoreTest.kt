package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.datetime.LocalDate

class QuranMushafMilestoneStoreTest {

    private val day = LocalDate(2026, 5, 1)
    private val nextDay = LocalDate(2026, 5, 2)

    @Test
    fun returnsThresholdOnlyOnExactCount() {
        val store = QuranMushafMilestoneStore(MapSettings())
        assertNull(store.consumeThresholdIfDue(day, 4))
        assertEquals(5, store.consumeThresholdIfDue(day, 5))
        assertNull(store.consumeThresholdIfDue(day, 6))
        assertNull(store.consumeThresholdIfDue(day, 9))
        assertEquals(10, store.consumeThresholdIfDue(day, 10))
    }

    @Test
    fun eachThresholdShownOncePerDay() {
        val store = QuranMushafMilestoneStore(MapSettings())
        assertEquals(5, store.consumeThresholdIfDue(day, 5))
        assertNull(store.consumeThresholdIfDue(day, 5))
        assertEquals(setOf(5), store.milestonesShownToday(day))
    }

    @Test
    fun revisitingSameCountDoesNotReconsumeAfterPagesPersist() {
        val quran = QuranChallengeStore(MapSettings())
        val milestones = QuranMushafMilestoneStore(MapSettings())
        repeat(5) { page ->
            quran.countRenderedPage(day, page + 1)
        }
        val counted = quran.countedPages(day).size
        assertEquals(5, counted)
        assertEquals(5, milestones.consumeThresholdIfDue(day, counted))
        assertNull(milestones.consumeThresholdIfDue(day, counted))
    }

    @Test
    fun dayRolloverResetsShownMilestones() {
        val store = QuranMushafMilestoneStore(MapSettings())
        assertEquals(5, store.consumeThresholdIfDue(day, 5))
        assertEquals(5, store.consumeThresholdIfDue(nextDay, 5))
    }
}
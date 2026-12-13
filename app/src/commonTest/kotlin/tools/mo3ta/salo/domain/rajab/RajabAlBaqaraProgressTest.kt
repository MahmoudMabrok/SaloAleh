package tools.mo3ta.salo.domain.rajab

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore

class RajabAlBaqaraProgressTest {

    @Test
    fun alBaqaraChallengeIncrementMarksRajabDeedDone() {
        val store = AlBaqaraChallengeStore(MapSettings())
        val today = LocalDate(2026, 12, 13)

        val before = rajabAlBaqaraDayProgress(store.todayCount(today))
        assertEquals(0, before.count)
        assertFalse(before.objectiveMet)

        store.incrementToday(today)
        val after = rajabAlBaqaraDayProgress(store.todayCount(today))
        assertEquals(1, after.count)
        assertTrue(after.objectiveMet)
    }
}
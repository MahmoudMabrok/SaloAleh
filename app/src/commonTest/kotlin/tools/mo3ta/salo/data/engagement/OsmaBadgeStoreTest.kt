package tools.mo3ta.salo.data.engagement

import com.russhwolf.settings.MapSettings
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import tools.mo3ta.salo.domain.OsmaBadgeId
import tools.mo3ta.salo.domain.OsmaBadgeUnlock

class OsmaBadgeStoreTest {

    private val store = OsmaBadgeStore(MapSettings())

    @Test
    fun recordUnlock_and_peekUnannounced() {
        val today = LocalDate(2026, 6, 1)
        store.recordUnlocks(listOf(OsmaBadgeUnlock(OsmaBadgeId.STREAK_SALAWAT_7, today)))
        assertEquals(today, store.unlockedDates()[OsmaBadgeId.STREAK_SALAWAT_7])
        assertEquals(OsmaBadgeId.STREAK_SALAWAT_7, store.peekUnannouncedUnlock())
        store.markAnnounced(OsmaBadgeId.STREAK_SALAWAT_7)
        assertNull(store.peekUnannouncedUnlock())
    }

    @Test
    fun lifetime_salawat_tracks_max_hint() {
        store.noteLifetimeSalawat(500)
        store.noteLifetimeSalawat(300)
        assertEquals(500L, store.lifetimeSalawat())
        store.addLocalSalawat(10)
        assertEquals(510L, store.lifetimeSalawat())
    }
}
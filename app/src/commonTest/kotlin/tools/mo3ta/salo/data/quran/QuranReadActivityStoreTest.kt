package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QuranReadActivityStoreTest {

    @Test
    fun recordsReadAndNotificationTimestamps() {
        val store = QuranReadActivityStore(MapSettings())
        assertEquals(0L, store.lastQuranReadAtMs())
        store.recordQuranRead(1_000L)
        assertEquals(1_000L, store.lastQuranReadAtMs())
        store.recordAbandonmentNotified(2_000L)
        assertEquals(2_000L, store.lastAbandonmentNotifiedAtMs())
    }

    @Test
    fun abandonmentReminderDefaultsOn() {
        val store = QuranReadActivityStore(MapSettings())
        assertTrue(store.abandonmentReminderEnabled())
        store.setAbandonmentReminderEnabled(false)
        assertFalse(store.abandonmentReminderEnabled())
    }
}
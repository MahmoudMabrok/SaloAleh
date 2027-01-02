package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MushafPageLettersIntroStoreTest {

    @Test
    fun showsOnce() {
        val settings = MapSettings()
        val store = MushafPageLettersIntroStore(settings)
        assertTrue(store.shouldShow())
        store.markSeen()
        assertFalse(store.shouldShow())
        assertTrue(settings.getBoolean(MushafPageLettersIntroStore.KEY_SEEN, false))
    }
}
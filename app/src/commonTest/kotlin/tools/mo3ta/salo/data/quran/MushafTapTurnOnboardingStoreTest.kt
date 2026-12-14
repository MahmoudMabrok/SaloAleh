package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MushafTapTurnOnboardingStoreTest {

    @Test
    fun showsUntilMarkedSeen() {
        val settings = MapSettings()
        val store = MushafTapTurnOnboardingStore(settings)
        assertTrue(store.shouldShow())
        store.markSeen()
        assertFalse(store.shouldShow())
        assertTrue(settings.getBoolean(MushafTapTurnOnboardingStore.KEY_SEEN, false))
    }

    @Test
    fun freshInstallKeyAbsentMeansShow() {
        val store = MushafTapTurnOnboardingStore(MapSettings())
        assertTrue(store.shouldShow())
    }
}
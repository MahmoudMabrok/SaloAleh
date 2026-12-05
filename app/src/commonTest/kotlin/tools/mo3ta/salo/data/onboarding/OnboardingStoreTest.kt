package tools.mo3ta.salo.data.onboarding

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OnboardingStoreTest {

    @Test
    fun returningUserSeesBumpOnce() {
        val store = OnboardingStore(MapSettings())
        assertTrue(store.shouldShowForReturningUser())
        store.markSeen()
        assertFalse(store.shouldShowForReturningUser())
        assertTrue(store.seenVersion() >= OnboardingStore.CURRENT_ONBOARDING_VERSION)
    }
}
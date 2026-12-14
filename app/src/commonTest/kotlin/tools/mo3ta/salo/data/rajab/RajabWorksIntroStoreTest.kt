package tools.mo3ta.salo.data.rajab

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RajabWorksIntroStoreTest {

    @Test
    fun coachMarkSeen_defaultsFalse_andPersistsOnFinish() {
        val settings = MapSettings()
        val store = RajabWorksIntroStore(settings)
        assertFalse(store.coachMarkSeen)

        store.coachMarkSeen = true
        assertTrue(RajabWorksIntroStore(settings).coachMarkSeen)
    }
}
package tools.mo3ta.salo.data.rajab

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RajabMonthCertificateDisplayStoreTest {

    @Test
    fun show_sadaqa_defaults_false() {
        val store = RajabMonthCertificateDisplayStore(MapSettings())
        assertFalse(store.showSadaqaTotalOnCertificate())
    }

    @Test
    fun show_sadaqa_persists() {
        val settings = MapSettings()
        val store = RajabMonthCertificateDisplayStore(settings)
        store.setShowSadaqaTotalOnCertificate(true)
        assertTrue(RajabMonthCertificateDisplayStore(settings).showSadaqaTotalOnCertificate())
    }
}
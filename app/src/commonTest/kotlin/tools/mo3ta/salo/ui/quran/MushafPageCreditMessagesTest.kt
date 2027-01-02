package tools.mo3ta.salo.ui.quran

import kotlin.test.Test
import kotlin.test.assertEquals

class MushafPageCreditMessagesTest {

    @Test
    fun harfAgreement() {
        assertEquals("١ حرف واحد", mushafHarfCountPhrase(1))
        assertEquals("٢ حرفان", mushafHarfCountPhrase(2))
        assertEquals("٥ أحرف", mushafHarfCountPhrase(5))
        assertEquals("١٣٩ حرفًا", mushafHarfCountPhrase(139))
        assertEquals("٣٬٢١٠ حرفًا", mushafHarfCountPhrase(3210))
    }
}
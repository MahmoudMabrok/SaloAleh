package tools.mo3ta.salo.domain.rajab

import kotlin.test.Test
import kotlin.test.assertEquals

class RajabParticipantCodeTest {

    @Test
    fun uses_last_six_of_uid_uppercased() {
        assertEquals("456789", rajabPublicParticipantCode("abcdef0123456789"))
    }
}
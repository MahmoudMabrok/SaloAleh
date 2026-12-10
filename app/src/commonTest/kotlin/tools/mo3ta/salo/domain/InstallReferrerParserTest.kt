package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class InstallReferrerParserTest {

    @Test
    fun extractGroupInviteCode_fromPlayReferrerValue() {
        assertEquals(
            "ABCDEFGH",
            InstallReferrerParser.extractGroupInviteCode("group_ABCDEFGH"),
        )
    }

    @Test
    fun extractGroupInviteCode_urlEncoded() {
        assertEquals(
            "ABCDEFGH",
            InstallReferrerParser.extractGroupInviteCode("group%5FABCDEFGH"),
        )
    }

    @Test
    fun extractReferralCode_unchanged() {
        assertEquals(
            "FRIEND01",
            InstallReferrerParser.extractReferralCode("referral_code=FRIEND01"),
        )
        assertEquals(
            "FRIEND01",
            InstallReferrerParser.extractReferralCode("utm_source=gp&referral_code=FRIEND01"),
        )
    }

    @Test
    fun groupTakesPrecedenceInHelperLogic() {
        assertNull(InstallReferrerParser.extractGroupInviteCode("referral_code=FRIEND01"))
        assertNull(InstallReferrerParser.extractReferralCode("group_ABCDEFGH"))
    }

    @Test
    fun playStoreReferrerValue_format() {
        assertEquals("group_ABCDEFGH", InstallReferrerParser.playStoreReferrerValue("abcdefgh"))
    }
}
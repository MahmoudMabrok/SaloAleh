package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GroupInviteLinkTest {

    @Test
    fun parseInviteCode_fromWebDeepLink() {
        val code = GroupInviteLink.parseInviteCode(
            "https://kamapp-3b3ac.web.app/group?code=ABCDEFGH",
        )
        assertEquals("ABCDEFGH", code)
    }

    @Test
    fun parseInviteCode_fromCustomScheme() {
        val code = GroupInviteLink.parseInviteCode("saloaleh://group?code=ABCDEFGH")
        assertEquals("ABCDEFGH", code)
    }

    @Test
    fun parseInviteCode_ignoresPlayStoreUrls() {
        assertNull(
            GroupInviteLink.parseInviteCode(
                "https://play.google.com/store/apps/details?id=tools.mo3ta.salo&referrer=group_ABCDEFGH",
            ),
        )
    }

    @Test
    fun parseInviteCode_ignoresReferralLinks() {
        assertNull(
            GroupInviteLink.parseInviteCode("https://kamapp-3b3ac.web.app/refer?code=ABCDEFGH"),
        )
    }

    @Test
    fun webAndPlayStoreUrls_includeCode() {
        assertEquals(
            "https://kamapp-3b3ac.web.app/group?code=ABCDEFGH",
            GroupInviteLink.webUrl("abcdefgh"),
        )
        assertEquals(
            "https://play.google.com/store/apps/details?id=tools.mo3ta.salo&referrer=group_ABCDEFGH",
            GroupInviteLink.playStoreUrl("abcdefgh"),
        )
    }
}
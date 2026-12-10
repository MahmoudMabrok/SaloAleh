package tools.mo3ta.salo.notification

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlayReleaseNotificationGateTest {

    @Test
    fun shouldShowNotification_whenCurrentCodeIsOlder() {
        assertTrue(PlayReleaseNotificationGate.shouldShowNotification(currentVersionCode = 100, pushedVersionCode = 101))
    }

    @Test
    fun shouldNotShowNotification_whenAlreadyOnOrAbovePushedCode() {
        assertFalse(PlayReleaseNotificationGate.shouldShowNotification(currentVersionCode = 101, pushedVersionCode = 101))
        assertFalse(PlayReleaseNotificationGate.shouldShowNotification(currentVersionCode = 102, pushedVersionCode = 101))
    }

    @Test
    fun parsePushedVersionCode_rejectsInvalidValues() {
        assert(PlayReleaseNotificationGate.parsePushedVersionCode("125") == 125)
        assert(PlayReleaseNotificationGate.parsePushedVersionCode("0") == null)
        assert(PlayReleaseNotificationGate.parsePushedVersionCode("abc") == null)
        assert(PlayReleaseNotificationGate.parsePushedVersionCode(null) == null)
    }
}
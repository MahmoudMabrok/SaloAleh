package tools.mo3ta.salo.data.referral

import com.russhwolf.settings.MapSettings
import tools.mo3ta.salo.domain.ReferralLink
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReferralStoreTest {

    private lateinit var settings: MapSettings
    private lateinit var store: ReferralStore

    @BeforeTest
    fun setup() {
        settings = MapSettings()
        store = ReferralStore(settings)
    }

    @Test
    fun shouldApplyReferral_freshInstallNotYetApplied_isEligible() {
        assertTrue(store.shouldApplyReferral(existingUserBeforeLaunch = false))
    }

    @Test
    fun shouldApplyReferral_existingUserBeforeLaunch_isNotEligible() {
        // Already a user before this launch (e.g. tapping a referral link after
        // installing earlier) must never be counted as referred, even on the
        // first launch that has the referral gate.
        assertFalse(store.shouldApplyReferral(existingUserBeforeLaunch = true))
    }

    @Test
    fun shouldApplyReferral_alreadyApplied_isNotEligible() {
        store.markReferralApplied()
        assertFalse(store.shouldApplyReferral(existingUserBeforeLaunch = false))
    }

    @Test
    fun shouldApplyReferral_afterFirstLaunch_isNotEligible() {
        store.markFirstLaunchDone()
        assertFalse(store.shouldApplyReferral(existingUserBeforeLaunch = false))
    }

    @Test
    fun shouldDeferFirstLaunchDone_freshInstallBeforeReferrerCheck_defers() {
        // The Play install-referrer callback is async: marking first-launch-done
        // before it returns strands a legitimate fresh-install referral code.
        assertTrue(store.shouldDeferFirstLaunchDone(existingUserBeforeLaunch = false))
    }

    @Test
    fun shouldDeferFirstLaunchDone_afterReferrerCheck_doesNotDefer() {
        store.markInstallReferrerChecked()
        assertFalse(store.shouldDeferFirstLaunchDone(existingUserBeforeLaunch = false))
    }

    @Test
    fun shouldDeferFirstLaunchDone_existingUser_doesNotDefer() {
        // Existing users are ineligible by snapshot regardless; no deferral needed.
        assertFalse(store.shouldDeferFirstLaunchDone(existingUserBeforeLaunch = true))
    }

    @Test
    fun freshInstallVerdict_freshFirstDecision_survivesLaterExistingSnapshot() {
        assertTrue(store.freshInstallVerdict(existingUserBeforeLaunch = false))
        // Plumbing (uid/FCM token) landing later must not flip the verdict,
        // and a new store over the same settings (process death) keeps it.
        assertTrue(store.freshInstallVerdict(existingUserBeforeLaunch = true))
        assertTrue(ReferralStore(settings).freshInstallVerdict(existingUserBeforeLaunch = true))
    }

    @Test
    fun freshInstallVerdict_existingFirstDecision_staysExisting() {
        assertFalse(store.freshInstallVerdict(existingUserBeforeLaunch = true))
        assertFalse(ReferralStore(settings).freshInstallVerdict(existingUserBeforeLaunch = false))
    }

    @Test
    fun referralLink_webUrl_carriesNormalizedCode() {
        assertEquals(
            "https://kamapp-3b3ac.web.app/refer?code=ABC12345",
            ReferralLink.webUrl(" abc12345 "),
        )
    }

    @Test
    fun referralLink_webUrl_blankCode_fallsBackToBase() {
        assertEquals("https://kamapp-3b3ac.web.app/refer", ReferralLink.webUrl("  "))
    }

    @Test
    fun getOrCreateReferralCode_stableAcrossCalls() {
        val uid = "a".repeat(64)
        val first = store.getOrCreateReferralCode(uid)
        assertEquals("AAAAAAAA", first)
        assertEquals(first, store.getOrCreateReferralCode(uid))
    }
}

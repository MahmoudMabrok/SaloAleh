package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.Settings

/** One-time tap-to-turn coach for the in-app mushaf reader (device-local, not account-scoped). */
class MushafTapTurnOnboardingStore(private val settings: Settings) {
    fun shouldShow(): Boolean = !settings.getBoolean(KEY_SEEN, false)

    fun markSeen() {
        settings.putBoolean(KEY_SEEN, true)
    }

    internal companion object {
        const val KEY_SEEN = "mushaf_tap_turn_onboarding_seen"
    }
}
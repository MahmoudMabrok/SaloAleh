package tools.mo3ta.salo.data.onboarding

import com.russhwolf.settings.Settings

/**
 * Tracks which onboarding carousel version the user has completed.
 *
 * Fresh installs see onboarding via [tools.mo3ta.salo.data.session.MohamedLoversSessionStore.hasExistingUserState].
 * Returning users only see it again when [CURRENT_ONBOARDING_VERSION] is bumped.
 */
class OnboardingStore(private val settings: Settings) {

    fun seenVersion(): Int = settings.getInt(KEY_SEEN_VERSION, 0)

    fun markSeen() {
        settings.putInt(KEY_SEEN_VERSION, CURRENT_ONBOARDING_VERSION)
    }

    fun shouldShowForReturningUser(): Boolean = seenVersion() < CURRENT_ONBOARDING_VERSION

    companion object {
        const val KEY_SEEN_VERSION = "onboarding_seen_version"
        const val CURRENT_ONBOARDING_VERSION = 2
    }
}
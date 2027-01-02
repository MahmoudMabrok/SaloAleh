package tools.mo3ta.salo.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

expect fun showPlatformToast(message: String)
expect fun copyToClipboard(text: String)
expect fun shareText(text: String)

/** Light success tap — attest, dhikr completion, etc. No-op when unavailable. */
expect fun performSuccessHaptic()

/**
 * Distinct pattern for daily-goal completion: [pulseCount] short pulses (120ms on / 120ms off each).
 * No-op when unavailable or pulseCount is below 1.
 */
expect fun performDailyGoalCompletionHaptic(pulseCount: Int)
expect fun getStoreUrl(): String
expect fun canScheduleExactAlarms(): Boolean
expect fun areNotificationsEnabled(): Boolean
expect fun openNotificationSettings()
expect fun requestExactAlarmPermission()
expect fun openStorePage()

/** Opens a Play/App Store listing for [packageId], using [playUrl] as https fallback. */
expect fun openPlayStoreListing(packageId: String, playUrl: String)
expect fun getAppVersion(): String

/**
 * The running build's integer version code (Android `versionCode` / iOS `CFBundleVersion`).
 * Monotonic and unambiguous across internal builds that may share the same [getAppVersion]
 * name, so it drives the force-update floor. Returns `0` when unavailable.
 */
expect fun getAppVersionCode(): Int
expect fun shareBitmap(imageBitmap: ImageBitmap, text: String? = null)
expect fun startProtectionNotificationService()

expect fun setAppLocale(languageTag: String)

expect fun setLeaderboardTopicSubscription(enabled: Boolean)

expect fun setRajabKhatmaCelebrationTopicSubscription(enabled: Boolean)

expect fun launchQrScanner(onResult: (String?) -> Unit)

@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)

@Composable
expect fun FloatingBubbleButton(roundKey: String?)

@Composable
expect fun BubbleFeaturePromo(roundKey: String?)

/**
 * Toggle for a challenge-specific floating bubble (Android overlay). [challengeType] is a
 * [tools.mo3ta.salo.domain.ChallengeType] id such as "dhikr" or "istighfar". No-op on iOS.
 */
@Composable
expect fun ChallengeBubbleButton(challengeType: String)

@Composable
expect fun TakbeerOverlayButton(autoRemind: Boolean, intervalMinutes: Int, repeatCount: Int)

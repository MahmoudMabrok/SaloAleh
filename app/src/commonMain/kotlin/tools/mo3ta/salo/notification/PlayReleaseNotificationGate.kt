package tools.mo3ta.salo.notification

/**
 * FCM data broadcast sent when a production build is confirmed live on Google Play.
 */
object PlayReleaseNotificationGate {
    const val NOTIFICATION_TYPE = "play_release_live"
    const val DATA_VERSION_CODE = "version_code"
    const val DATA_VERSION_NAME = "version_name"
    const val DATA_PLAY_URL = "play_url"

    fun parsePushedVersionCode(raw: String?): Int? =
        raw?.trim()?.toIntOrNull()?.takeIf { it > 0 }

    /** Show the tray notification only when this install is older than the pushed code. */
    fun shouldShowNotification(currentVersionCode: Int, pushedVersionCode: Int): Boolean =
        currentVersionCode < pushedVersionCode
}
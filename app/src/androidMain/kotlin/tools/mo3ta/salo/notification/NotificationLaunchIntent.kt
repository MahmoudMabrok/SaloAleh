package tools.mo3ta.salo.notification

import android.content.Context
import android.content.Intent
import tools.mo3ta.salo.MainActivity
import tools.mo3ta.salo.domain.StreakMilestoneNotice
import tools.mo3ta.salo.domain.parseStreakMilestoneNotice

/**
 * Builds and parses the launch [Intent] extras for local reminder tray notifications
 * and FCM notification taps.
 */
object NotificationLaunchIntent {

    fun openAppIntent(
        context: Context,
        title: String,
        body: String,
        action: NotificationAction,
    ): Intent =
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_NOTIF_TITLE, title)
            putExtra(MainActivity.EXTRA_NOTIF_BODY, body)
            putExtra(MainActivity.EXTRA_NOTIF_ACTION, action.wireValue())
        }

    fun parseStreakMilestone(intent: Intent?): StreakMilestoneNotice? {
        if (intent == null) return null
        return parseStreakMilestoneNotice(
            type = intent.getStringExtra(MainActivity.EXTRA_NOTIFICATION_TYPE),
            milestoneDays = intent.getStringExtra(MainActivity.EXTRA_MILESTONE_DAYS),
            namesJson = intent.getStringExtra(MainActivity.EXTRA_MILESTONE_NAMES),
            namesOmitted = intent.getStringExtra(MainActivity.EXTRA_MILESTONE_NAMES_OMITTED),
        )
    }

    fun parseNotificationMessage(intent: Intent?): NotificationMessage? {
        if (intent?.getStringExtra(MainActivity.EXTRA_NOTIFICATION_TYPE) == PlayReleaseNotificationGate.NOTIFICATION_TYPE) {
            return null
        }
        val title = intent?.getStringExtra(MainActivity.EXTRA_NOTIF_TITLE)
            ?: intent?.getStringExtra(FCM_DATA_TITLE) ?: return null
        val body = intent?.getStringExtra(MainActivity.EXTRA_NOTIF_BODY)
            ?: intent?.getStringExtra(FCM_DATA_BODY) ?: return null
        val action = NotificationAction.from(
            intent?.getStringExtra(MainActivity.EXTRA_NOTIF_ACTION)
                ?: intent?.getStringExtra(FCM_DATA_ACTION),
        )
        val rajabWirdWire = intent?.getStringExtra(MainActivity.EXTRA_RAJAB_WIRD)
            ?: intent?.getStringExtra(FCM_DATA_RAJAB_WIRD)
        return NotificationMessage(title, body, action, rajabWirdWire)
    }

    private const val FCM_DATA_TITLE = "title"
    private const val FCM_DATA_BODY = "body"
    private const val FCM_DATA_ACTION = "notification_action"
    private const val FCM_DATA_RAJAB_WIRD = "rajab_wird"
}
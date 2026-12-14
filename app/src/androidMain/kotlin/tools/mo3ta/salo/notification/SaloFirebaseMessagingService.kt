package tools.mo3ta.salo.notification

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.russhwolf.settings.SharedPreferencesSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import tools.mo3ta.salo.BuildConfig
import tools.mo3ta.salo.MainActivity
import tools.mo3ta.salo.R
import tools.mo3ta.salo.domain.STREAK_MILESTONE_NOTIFICATION_TYPE
import tools.mo3ta.salo.analytics.FirebaseAnalyticsManager
import tools.mo3ta.salo.data.firebase.FirestoreMirror
import tools.mo3ta.salo.data.firebase.MohamedLoversFirebaseClient
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore

class SaloFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            val settings = SharedPreferencesSettings(
                getSharedPreferences("ml_session", Context.MODE_PRIVATE)
            )
            val store = MohamedLoversSessionStore(settings)
            store.saveLocalFcmToken(token)
            store.setFcmTokenSynced(false)
            val uid = store.getOrCreateUid()
            MohamedLoversFirebaseClient(store, FirestoreMirror(), FirebaseAnalyticsManager(this@SaloFirebaseMessagingService)).writeFcmToken(uid, token).onSuccess {
                store.setFcmTokenSynced(true)
            }
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.data["title"] ?: message.notification?.title ?: return
        val body = message.data["body"] ?: message.notification?.body ?: return
        if (!NotificationManagerCompat.from(this).areNotificationsEnabled()) return

        if (message.data[MainActivity.EXTRA_NOTIFICATION_TYPE] == PlayReleaseNotificationGate.NOTIFICATION_TYPE) {
            val pushed = PlayReleaseNotificationGate.parsePushedVersionCode(
                message.data[PlayReleaseNotificationGate.DATA_VERSION_CODE],
            ) ?: return
            if (!PlayReleaseNotificationGate.shouldShowNotification(BuildConfig.VERSION_CODE, pushed)) {
                return
            }
        }

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            message.data[MainActivity.EXTRA_NOTIFICATION_TYPE]?.let {
                putExtra(MainActivity.EXTRA_NOTIFICATION_TYPE, it)
            }
            message.data[PlayReleaseNotificationGate.DATA_VERSION_CODE]?.let {
                putExtra(PlayReleaseNotificationGate.DATA_VERSION_CODE, it)
            }
            message.data[PlayReleaseNotificationGate.DATA_PLAY_URL]?.let {
                putExtra(PlayReleaseNotificationGate.DATA_PLAY_URL, it)
            }
            putExtra(MainActivity.EXTRA_NOTIF_TITLE, title)
            putExtra(MainActivity.EXTRA_NOTIF_BODY, body)
            message.data["notification_action"]?.let {
                putExtra(MainActivity.EXTRA_NOTIF_ACTION, it)
            }
            message.data[MainActivity.EXTRA_RAJAB_WIRD]?.let {
                putExtra(MainActivity.EXTRA_RAJAB_WIRD, it)
            }
            message.data[MainActivity.EXTRA_MILESTONE_DAYS]?.let {
                putExtra(MainActivity.EXTRA_MILESTONE_DAYS, it)
            }
            message.data[MainActivity.EXTRA_MILESTONE_NAMES]?.let {
                putExtra(MainActivity.EXTRA_MILESTONE_NAMES, it)
            }
            message.data[MainActivity.EXTRA_MILESTONE_NAMES_OMITTED]?.let {
                putExtra(MainActivity.EXTRA_MILESTONE_NAMES_OMITTED, it)
            }
        }
        // The three milestone pushes can arrive together. A shared id would
        // keep only the last one, and a shared request code would point every
        // tap at the latest extras.
        val milestoneDays = message.data[MainActivity.EXTRA_MILESTONE_DAYS]?.toIntOrNull()
        val rajabWirdWire = message.data[MainActivity.EXTRA_RAJAB_WIRD]
        val notifId = if (
            message.data[MainActivity.EXTRA_NOTIFICATION_TYPE] == STREAK_MILESTONE_NOTIFICATION_TYPE &&
            milestoneDays != null
        ) {
            NotificationChannels.NOTIF_ID_PUSH + milestoneDays
        } else if (!rajabWirdWire.isNullOrBlank()) {
            NotificationChannels.NOTIF_ID_PUSH + (rajabWirdWire.hashCode() and 0x7fff)
        } else {
            NotificationChannels.NOTIF_ID_PUSH
        }
        val pendingIntent = PendingIntent.getActivity(
            this, notifId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        NotificationManagerCompat.from(this).notify(
            notifId,
            NotificationCompat.Builder(this, NotificationChannels.CHANNEL_PUSH)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()
        )
    }
}

package tools.mo3ta.salo.notification

import android.app.PendingIntent
import android.content.Intent
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.Shadows.shadowOf
import tools.mo3ta.salo.MainActivity
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NotificationLaunchIntentTest {

    private val context get() = RuntimeEnvironment.getApplication()

    @Test
    fun khatmaWirdLaunchIntent_carriesQuranKhatmaAction() {
        val intent = NotificationLaunchIntent.openAppIntent(
            context,
            title = "ورد الختمة 📖",
            body = "حان وقت القراءة",
            action = NotificationAction.OPEN_QURAN_KHATMA,
        )

        val message = NotificationLaunchIntent.parseNotificationMessage(intent)
        assertNotNull(message)
        assertEquals(NotificationAction.OPEN_QURAN_KHATMA, message.action)
    }

    @Test
    fun dailyReminderPendingIntent_usesDistinctRequestCodeAndLeaderboardAction() {
        val pending = PendingIntent.getActivity(
            context,
            NotificationChannels.NOTIF_ID_DAILY,
            NotificationLaunchIntent.openAppIntent(
                context,
                title = "daily",
                body = "body",
                action = NotificationAction.OPEN_LEADERBOARD,
            ),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val khatmaPending = PendingIntent.getActivity(
            context,
            NotificationChannels.NOTIF_ID_KHATMA_WIRD,
            NotificationLaunchIntent.openAppIntent(
                context,
                title = "wird",
                body = "body",
                action = NotificationAction.OPEN_QURAN_KHATMA,
            ),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val dailyIntent = shadowOf(pending).savedIntent
        val khatmaIntent = shadowOf(khatmaPending).savedIntent
        assertEquals(
            NotificationAction.OPEN_LEADERBOARD,
            NotificationLaunchIntent.parseNotificationMessage(dailyIntent)?.action,
        )
        assertEquals(
            NotificationAction.OPEN_QURAN_KHATMA,
            NotificationLaunchIntent.parseNotificationMessage(khatmaIntent)?.action,
        )
    }

    @Test
    fun parseNotificationMessage_readsFcmDataKeysWhenAppExtrasAbsent() {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("title", "FCM title")
            putExtra("body", "FCM body")
            putExtra("notification_action", NotificationAction.OPEN_DHIKR_CHALLENGE.wireValue())
        }

        val message = NotificationLaunchIntent.parseNotificationMessage(intent)
        assertNotNull(message)
        assertEquals("FCM title", message.title)
        assertEquals(NotificationAction.OPEN_DHIKR_CHALLENGE, message.action)
    }

    @Test
    fun parseNotificationMessage_readsRajabWirdWire() {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_NOTIF_TITLE, "t")
            putExtra(MainActivity.EXTRA_NOTIF_BODY, "b")
            putExtra(
                MainActivity.EXTRA_NOTIF_ACTION,
                NotificationAction.OPEN_RAMADAN_PREP_RAJAB.wireValue(),
            )
            putExtra(MainActivity.EXTRA_RAJAB_WIRD, "albaqara")
        }

        val message = NotificationLaunchIntent.parseNotificationMessage(intent)
        assertNotNull(message)
        assertEquals("albaqara", message.rajabWirdWire)
    }

    @Test
    fun playReleaseLiveIntent_doesNotProduceNotificationMessage() {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_NOTIFICATION_TYPE, PlayReleaseNotificationGate.NOTIFICATION_TYPE)
            putExtra(MainActivity.EXTRA_NOTIF_TITLE, "ignored")
            putExtra(MainActivity.EXTRA_NOTIF_BODY, "ignored")
        }
        assertNull(NotificationLaunchIntent.parseNotificationMessage(intent))
    }
}
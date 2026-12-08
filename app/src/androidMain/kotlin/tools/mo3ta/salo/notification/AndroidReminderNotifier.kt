package tools.mo3ta.salo.notification

import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import tools.mo3ta.salo.R
import tools.mo3ta.salo.domain.formatQuranAbandonmentNotificationBody
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.quran_abandonment_notif_nudge
import tools.mo3ta.salo.generated.resources.quran_abandonment_notif_title
import tools.mo3ta.salo.generated.resources.quran_abandonment_notif_verse
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString

object AndroidReminderNotifier {

    fun postDaily(context: Context) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        val title = "اللهم صلِّ على محمد ﷺ"
        val body = "تذكيرك اليومي — اضغط لتشارك الصلاة على النبي"
        NotificationManagerCompat.from(context).notify(
            NotificationChannels.NOTIF_ID_DAILY,
            NotificationCompat.Builder(context, NotificationChannels.CHANNEL_DAILY)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(
                    openAppPendingIntent(
                        context,
                        NotificationChannels.NOTIF_ID_DAILY,
                        title,
                        body,
                        NotificationAction.OPEN_LEADERBOARD,
                    ),
                )
                .build(),
        )
    }

    fun postEvening(context: Context) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        val title = "اختم يومك بالطاعة 🌙"
        val body = "هل صلّيت على النبي ﷺ اليوم؟ ولا تنسَ تحديات اليوم: تسبيح المئة، اغرس نخلة، وقراءة سورة البقرة"
        NotificationManagerCompat.from(context).notify(
            NotificationChannels.NOTIF_ID_EVENING,
            NotificationCompat.Builder(context, NotificationChannels.CHANNEL_EVENING)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setContentIntent(
                    openAppPendingIntent(
                        context,
                        NotificationChannels.NOTIF_ID_EVENING,
                        title,
                        body,
                        NotificationAction.OPEN_LEADERBOARD,
                    ),
                )
                .build(),
        )
    }

    fun postFriday(context: Context) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        val title = "اللهم صلِّ على محمد ﷺ"
        val body = "يوم الجمعة، هو يوم الصلاة علي النبي، عطر فمك بالصلاة ﷺ"
        NotificationManagerCompat.from(context).notify(
            NotificationChannels.NOTIF_ID_FRIDAY,
            NotificationCompat.Builder(context, NotificationChannels.CHANNEL_FRIDAY)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(
                    openAppPendingIntent(
                        context,
                        NotificationChannels.NOTIF_ID_FRIDAY,
                        title,
                        body,
                        NotificationAction.OPEN_LEADERBOARD,
                    ),
                )
                .build(),
        )
    }

    fun postKhatmaWird(context: Context, hasGoal: Boolean, wirdTarget: Int, newToday: Int) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        QuranAbandonmentCheckWorker.markKhatmaWirdPosted(context)
        val title = "ورد الختمة 📖"
        val body = if (hasGoal && wirdTarget > 0) {
            val left = (wirdTarget - newToday).coerceAtLeast(0)
            if (left == 0) "أحسنت! أكملت ورد اليوم — واصل بإذن الله"
            else "باقي $left صفحة لورد اليوم — افتح المصحف وواصل"
        } else {
            "حان وقت القراءة — افتح ختمتك واقرأ ولو صفحة"
        }
        NotificationManagerCompat.from(context).notify(
            NotificationChannels.NOTIF_ID_KHATMA_WIRD,
            NotificationCompat.Builder(context, NotificationChannels.CHANNEL_KHATMA_WIRD)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(
                    openAppPendingIntent(
                        context,
                        NotificationChannels.NOTIF_ID_KHATMA_WIRD,
                        title,
                        body,
                        NotificationAction.OPEN_QURAN_KHATMA,
                    ),
                )
                .build(),
        )
    }

    fun postQuranAbandonment(context: Context) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        val (title, body) = runBlocking {
            val title = getString(Res.string.quran_abandonment_notif_title)
            val body = formatQuranAbandonmentNotificationBody(
                getString(Res.string.quran_abandonment_notif_verse),
                getString(Res.string.quran_abandonment_notif_nudge),
            )
            title to body
        }
        NotificationManagerCompat.from(context).notify(
            NotificationChannels.NOTIF_ID_QURAN_ABANDONMENT,
            NotificationCompat.Builder(context, NotificationChannels.CHANNEL_QURAN_ABANDONMENT)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setContentIntent(
                    openAppPendingIntent(
                        context,
                        NotificationChannels.NOTIF_ID_QURAN_ABANDONMENT,
                        title,
                        body,
                        NotificationAction.OPEN_QURAN_KHATMA,
                    ),
                )
                .build(),
        )
    }

    fun postRetention(context: Context, missedDays: Int) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        val dayWord = if (missedDays == 1) "يوم" else "أيام"
        val title = "نفتقدك 🤍"
        val body = "مضى $missedDays $dayWord منذ آخر زيارة — لا تنسَ الصلاة على النبي ﷺ"
        NotificationManagerCompat.from(context).notify(
            NotificationChannels.NOTIF_ID_RETENTION,
            NotificationCompat.Builder(context, NotificationChannels.CHANNEL_RETENTION)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(
                    openAppPendingIntent(
                        context,
                        NotificationChannels.NOTIF_ID_RETENTION,
                        title,
                        body,
                        NotificationAction.OPEN_LEADERBOARD,
                    ),
                )
                .build(),
        )
    }

    private fun openAppPendingIntent(
        context: Context,
        requestCode: Int,
        title: String,
        body: String,
        action: NotificationAction,
    ): PendingIntent =
        PendingIntent.getActivity(
            context,
            requestCode,
            NotificationLaunchIntent.openAppIntent(context, title, body, action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}

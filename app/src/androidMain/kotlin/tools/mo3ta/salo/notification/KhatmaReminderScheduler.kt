package tools.mo3ta.salo.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.content.getSystemService
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.russhwolf.settings.SharedPreferencesSettings
import tools.mo3ta.salo.AndroidAppContext
import tools.mo3ta.salo.data.quran.KhatmaStore
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

actual object KhatmaReminderScheduler {

    private const val TAG = "KhatmaReminder"
    private const val TAG_WIRD = "khatma_wird_notification"
    internal const val ACTION_KHATMA_WIRD_EXACT = "tools.mo3ta.salo.notification.ACTION_KHATMA_WIRD_EXACT"
    private const val REQUEST_KHATMA_WIRD_EXACT = 2010
    private val cairoZone: ZoneId = ZoneId.of("Africa/Cairo")

    actual fun apply(enabled: Boolean, hourCairo: Int, minuteCairo: Int) {
        applyInternal(AndroidAppContext.get(), enabled, hourCairo, minuteCairo)
    }

    internal fun reapplyStored(context: Context) {
        val store = store(context)
        val (hour, minute) = store.wirdReminderTime()
        applyInternal(context, store.wirdReminderEnabled(), hour, minute)
    }

    internal fun onExactAlarmTriggered(context: Context, action: String?) {
        if (action == ACTION_KHATMA_WIRD_EXACT) {
            KhatmaWirdNotificationWorker.maybePost(context)
            rescheduleAfterTrigger(context)
        }
    }

    internal fun rescheduleAfterTrigger(context: Context) {
        val store = store(context)
        if (!store.wirdReminderEnabled()) {
            cancelExactAlarm(context)
            WorkManager.getInstance(context).cancelUniqueWork(TAG_WIRD)
            return
        }
        val (hour, minute) = store.wirdReminderTime()
        scheduleInternal(context, hour, minute)
    }

    private fun applyInternal(context: Context, enabled: Boolean, hourCairo: Int, minuteCairo: Int) {
        Log.d(TAG, "apply enabled=$enabled time=$hourCairo:$minuteCairo")
        cancelExactAlarm(context)
        WorkManager.getInstance(context).cancelUniqueWork(TAG_WIRD)
        if (!enabled) return
        scheduleInternal(context, hourCairo, minuteCairo)
    }

    private fun scheduleInternal(context: Context, hourCairo: Int, minuteCairo: Int) {
        val trigger = nextTriggerAtMillis(hourCairo, minuteCairo)
        if (canScheduleExactAlarms(context)) {
            scheduleExactAlarm(context, trigger)
            Log.d(TAG, "exact alarm scheduled")
        } else {
            val delay = (trigger - System.currentTimeMillis()).coerceAtLeast(0)
            WorkManager.getInstance(context).enqueueUniqueWork(
                TAG_WIRD,
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<KhatmaWirdNotificationWorker>()
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .build(),
            )
            Log.d(TAG, "fallback work scheduled delayMs=$delay")
        }
    }

    private fun nextTriggerAtMillis(hour: Int, minute: Int): Long {
        val now = ZonedDateTime.now(cairoZone)
        var next = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return next.toInstant().toEpochMilli()
    }

    private fun scheduleExactAlarm(context: Context, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService<AlarmManager>() ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) return
        val intent = Intent(context, NotificationAlarmReceiver::class.java).setAction(ACTION_KHATMA_WIRD_EXACT)
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_KHATMA_WIRD_EXACT,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
    }

    private fun cancelExactAlarm(context: Context) {
        val intent = Intent(context, NotificationAlarmReceiver::class.java).setAction(ACTION_KHATMA_WIRD_EXACT)
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_KHATMA_WIRD_EXACT,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        context.getSystemService<AlarmManager>()?.cancel(pending)
    }

    private fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return context.getSystemService<AlarmManager>()?.canScheduleExactAlarms() == true
    }

    private fun store(context: Context): KhatmaStore =
        KhatmaStore(
            SharedPreferencesSettings(
                context.getSharedPreferences("ml_session", Context.MODE_PRIVATE),
            ),
        )
}
package tools.mo3ta.salo.notification

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.russhwolf.settings.SharedPreferencesSettings
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.quran.QuranReadActivityStore
import tools.mo3ta.salo.domain.QuranAbandonmentReminderInput
import tools.mo3ta.salo.domain.shouldSendQuranAbandonmentReminder
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class QuranAbandonmentCheckWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
            return Result.success()
        }
        maybePost(applicationContext, System.currentTimeMillis())
        return Result.success()
    }

    companion object {
        internal fun maybePost(context: Context, nowMs: Long) {
            val activityStore = quranReadStore(context)
            val khatmaStore = khatmaStore(context)
            val zone = ZoneId.systemDefault()
            val localTime = LocalTime.now(zone)
            val todayLocal = LocalDate.now(zone).toString()
            val (wirdHour, wirdMinute) = khatmaStore.wirdReminderTime()
            val input = QuranAbandonmentReminderInput(
                reminderEnabled = activityStore.abandonmentReminderEnabled(),
                lastQuranReadAtMs = activityStore.lastQuranReadAtMs(),
                lastNotifiedAtMs = activityStore.lastAbandonmentNotifiedAtMs(),
                nowMs = nowMs,
                localHour = localTime.hour,
                localMinute = localTime.minute,
                wirdReminderEnabled = khatmaStore.wirdReminderEnabled(),
                wirdReminderHour = wirdHour,
                wirdReminderMinute = wirdMinute,
                khatmaWirdNotifiedLocalDate = activityStore.khatmaWirdNotifiedLocalDate(),
                todayLocalDate = todayLocal,
            )
            if (!shouldSendQuranAbandonmentReminder(input)) return
            AndroidReminderNotifier.postQuranAbandonment(context)
            activityStore.recordAbandonmentNotified(nowMs)
        }

        private fun quranReadStore(context: Context): QuranReadActivityStore =
            QuranReadActivityStore(
                SharedPreferencesSettings(
                    context.getSharedPreferences("ml_session", Context.MODE_PRIVATE),
                ),
            )

        private fun khatmaStore(context: Context): KhatmaStore =
            KhatmaStore(
                SharedPreferencesSettings(
                    context.getSharedPreferences("ml_session", Context.MODE_PRIVATE),
                ),
            )

        internal fun markKhatmaWirdPosted(context: Context) {
            val zone = ZoneId.systemDefault()
            val todayLocal = LocalDate.now(zone).toString()
            quranReadStore(context).recordKhatmaWirdNotified(todayLocal)
        }
    }
}
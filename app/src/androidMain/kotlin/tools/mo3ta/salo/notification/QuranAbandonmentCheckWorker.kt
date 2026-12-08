package tools.mo3ta.salo.notification

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import tools.mo3ta.salo.domain.QuranAbandonmentReminderInput
import tools.mo3ta.salo.domain.shouldSendQuranAbandonmentReminder
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class QuranAbandonmentCheckWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val now = ZonedDateTime.now()
        val window = reminderWindow(context, now)
        if (window != null && now in window && NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            maybePost(context, now.toInstant().toEpochMilli())
        }
        QuranAbandonmentReminderScheduler.scheduleAfterCheck(
            context,
            now,
            skipToday = window == null || !now.isBefore(window.start),
        )
        return Result.success()
    }

    companion object {
        private fun reminderWindow(context: Context, now: ZonedDateTime): QuranReminderWindow? =
            quranReminderWindow(now.toLocalDate(), now.zone, QuranAbandonmentReminderScheduler.wirdCairo(context))

        internal fun maybePost(context: Context, nowMs: Long) {
            val now = Instant.ofEpochMilli(nowMs).atZone(ZoneId.systemDefault())
            val window = reminderWindow(context, now) ?: return
            if (now !in window) return
            val store = QuranAbandonmentReminderScheduler.readStore(context)
            val today = now.toLocalDate()
            val input = QuranAbandonmentReminderInput(
                reminderEnabled = store.abandonmentReminderEnabled(),
                lastQuranReadAtMs = store.lastQuranReadAtMs(),
                lastNotifiedAtMs = store.lastAbandonmentNotifiedAtMs(),
                nowMs = nowMs,
                localHour = now.hour,
                localMinute = now.minute,
                wirdReminderEnabled = true,
                wirdReminderHour = window.start.hour,
                wirdReminderMinute = window.start.minute,
                khatmaWirdNotifiedLocalDate = store.khatmaWirdNotifiedLocalDate(),
                todayLocalDate = today.toString(),
            )
            if (!shouldSendQuranAbandonmentReminder(input)) return
            QuranDailyReminderGate.deliver(
                today,
                readWirdDate = { store.khatmaWirdNotifiedLocalDate()?.let(LocalDate::parse) },
                readInactivityDate = { inactivityDate(store.lastAbandonmentNotifiedAtMs(), now.zone) },
            ) {
                if (AndroidReminderNotifier.postQuranAbandonment(context)) {
                    store.recordAbandonmentNotified(nowMs)
                }
            }
        }
    }
}

internal fun inactivityDate(timestamp: Long, zone: ZoneId) =
    timestamp.takeIf { it > 0 }?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }

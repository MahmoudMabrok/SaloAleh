package tools.mo3ta.salo.notification

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.russhwolf.settings.SharedPreferencesSettings
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import tools.mo3ta.salo.AndroidAppContext
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore
import tools.mo3ta.salo.data.ramadan.RamadanReminderType
import tools.mo3ta.salo.domain.ramadan.RamadanSectionPhase
import tools.mo3ta.salo.domain.ramadan.ramadanSectionPhase
import tools.mo3ta.salo.domain.ramadan.resolveRamadanWindow
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

actual object RamadanReminderScheduler {

    private val cairoZone: ZoneId = ZoneId.of("Africa/Cairo")

    actual fun reapplyAll() {
        val context = AndroidAppContext.get()
        val store = RamadanDiaryStore(
            SharedPreferencesSettings(context.getSharedPreferences("ml_session", android.content.Context.MODE_PRIVATE)),
        )
        val today = Clock.System.todayIn(TimeZone.of("Africa/Cairo"))
        val window = resolveRamadanWindow(today, store.startOffsetDays(), store.explicitStart())
        val phase = ramadanSectionPhase(today, window, store.debugOverride())
        val wm = WorkManager.getInstance(context)
        RamadanReminderType.entries.forEach { type ->
            wm.cancelUniqueWork(workTag(type))
        }
        if (phase is RamadanSectionPhase.Hidden || !store.remindersEnabled()) return
        RamadanReminderType.entries.forEach { type ->
            if (!store.reminderEnabled(type)) return@forEach
            scheduleType(context, store, type)
        }
    }

    private fun scheduleType(context: android.content.Context, store: RamadanDiaryStore, type: RamadanReminderType) {
        val hour = store.reminderHour(type)
        val minute = store.reminderMinute(type)
        val delay = millisUntilCairo(hour, minute)
        WorkManager.getInstance(context).enqueueUniqueWork(
            workTag(type),
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<RamadanNotificationWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(
                    androidx.work.Data.Builder()
                        .putString(RamadanNotificationWorker.KEY_TYPE, type.id)
                        .build(),
                )
                .build(),
        )
    }

    private fun millisUntilCairo(hour: Int, minute: Int): Long {
        val now = ZonedDateTime.now(cairoZone)
        var next = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return (next.toInstant().toEpochMilli() - System.currentTimeMillis()).coerceAtLeast(0)
    }

    private fun workTag(type: RamadanReminderType): String = "ramadan_reminder_${type.id}"
}
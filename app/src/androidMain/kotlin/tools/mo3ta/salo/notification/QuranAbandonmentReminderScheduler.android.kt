package tools.mo3ta.salo.notification

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.await
import com.russhwolf.settings.SharedPreferencesSettings
import tools.mo3ta.salo.AndroidAppContext
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.quran.QuranReadActivityStore
import tools.mo3ta.salo.domain.QURAN_ABANDONMENT_IDLE_MS
import tools.mo3ta.salo.domain.QURAN_ABANDONMENT_NOTIFY_COOLDOWN_MS
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

actual object QuranAbandonmentReminderScheduler {
    private const val LEGACY_PERIODIC = "quran_abandonment_check"
    private const val CHECK = "quran_abandonment_one_shot"

    actual fun apply(enabled: Boolean) {
        applyInternal(AndroidAppContext.get(), enabled, ExistingWorkPolicy.REPLACE)
    }

    internal fun reapplyStored(context: Context, replace: Boolean = true) {
        applyInternal(
            context,
            readStore(context).abandonmentReminderEnabled(),
            if (replace) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
        )
    }

    internal suspend fun scheduleAfterCheck(context: Context, now: ZonedDateTime, skipToday: Boolean) {
        if (readStore(context).abandonmentReminderEnabled()) {
            schedule(context, now, skipToday, ExistingWorkPolicy.APPEND_OR_REPLACE).await()
        }
    }

    private fun applyInternal(context: Context, enabled: Boolean, policy: ExistingWorkPolicy) {
        val wm = WorkManager.getInstance(context)
        wm.cancelUniqueWork(LEGACY_PERIODIC)
        if (enabled) schedule(context, ZonedDateTime.now(), skipToday = false, policy = policy)
        else wm.cancelUniqueWork(CHECK)
    }

    private fun schedule(
        context: Context,
        now: ZonedDateTime,
        skipToday: Boolean,
        policy: ExistingWorkPolicy,
    ): androidx.work.Operation {
        val store = readStore(context)
        val earliest = maxOf(
            store.lastQuranReadAtMs() + QURAN_ABANDONMENT_IDLE_MS,
            store.lastAbandonmentNotifiedAtMs() + QURAN_ABANDONMENT_NOTIFY_COOLDOWN_MS,
        )
        val next = nextQuranReminderCheck(now, wirdCairo(context), skipToday, Instant.ofEpochMilli(earliest))
        return WorkManager.getInstance(context).enqueueUniqueWork(
            CHECK,
            policy,
            OneTimeWorkRequestBuilder<QuranAbandonmentCheckWorker>()
                .setInitialDelay(Duration.between(now, next).toMillis().coerceAtLeast(0), TimeUnit.MILLISECONDS)
                .build(),
        )
    }

    internal fun wirdCairo(context: Context): LocalTime? {
        val store = KhatmaStore(settings(context))
        if (!store.wirdReminderEnabled()) return null
        val (hour, minute) = store.wirdReminderTime()
        return LocalTime.of(hour, minute)
    }

    internal fun readStore(context: Context): QuranReadActivityStore = QuranReadActivityStore(settings(context))

    private fun settings(context: Context) =
        SharedPreferencesSettings(context.getSharedPreferences("ml_session", Context.MODE_PRIVATE))
}

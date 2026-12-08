package tools.mo3ta.salo.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.russhwolf.settings.SharedPreferencesSettings
import tools.mo3ta.salo.AndroidAppContext
import tools.mo3ta.salo.data.quran.QuranReadActivityStore
import java.util.concurrent.TimeUnit

actual object QuranAbandonmentReminderScheduler {

    private const val TAG = "quran_abandonment_check"

    actual fun apply(enabled: Boolean) {
        applyInternal(AndroidAppContext.get(), enabled)
    }

    internal fun reapplyStored(context: Context) {
        val store = store(context)
        applyInternal(context, store.abandonmentReminderEnabled())
    }

    private fun applyInternal(context: Context, enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(TAG)
            return
        }
        wm.enqueueUniquePeriodicWork(
            TAG,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<QuranAbandonmentCheckWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(12, TimeUnit.HOURS)
                .build(),
        )
    }

    private fun store(context: Context): QuranReadActivityStore =
        QuranReadActivityStore(
            SharedPreferencesSettings(
                context.getSharedPreferences("ml_session", Context.MODE_PRIVATE),
            ),
        )
}
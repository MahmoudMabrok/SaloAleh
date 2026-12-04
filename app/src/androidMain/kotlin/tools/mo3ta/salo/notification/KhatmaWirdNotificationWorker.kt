package tools.mo3ta.salo.notification

import android.content.Context
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.russhwolf.settings.SharedPreferencesSettings
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.domain.dailyWirdTarget
import tools.mo3ta.salo.domain.shouldSendKhatmaWirdReminder

class KhatmaWirdNotificationWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "doWork() started")
        return try {
            if (!NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
                Result.success()
            } else {
                maybePost(applicationContext)
                Result.success()
            }
        } finally {
            KhatmaReminderScheduler.rescheduleAfterTrigger(applicationContext)
        }
    }

    companion object {
        private const val TAG = "KhatmaWirdWorker"

        internal fun maybePost(context: Context) {
            val store = khatmaStore(context)
            val today = Clock.System.todayIn(TimeZone.of("Africa/Cairo"))
            val current = store.current(today)
            if (current.isComplete) return
            val goal = store.goalDate(current.number)
            val newToday = store.newUniquePagesOn(current.number, today)
            val wirdTarget = if (goal != null) {
                dailyWirdTarget(
                    uniquePagesRead = current.pages.size,
                    newUniquePagesToday = newToday,
                    today = today,
                    goalDate = goal,
                )
            } else {
                0
            }
            if (!shouldSendKhatmaWirdReminder(
                    reminderEnabled = true,
                    hasUnreadPages = current.pages.size < KHATMA_PAGE_COUNT,
                    goalDate = goal,
                    today = today,
                    todayWirdTarget = wirdTarget,
                    newUniquePagesToday = newToday,
                )
            ) {
                Log.d(TAG, "skip — wird done or nothing to read")
                return
            }
            AndroidReminderNotifier.postKhatmaWird(context, goal != null, wirdTarget, newToday)
        }

        private fun khatmaStore(context: Context): KhatmaStore =
            KhatmaStore(
                SharedPreferencesSettings(
                    context.getSharedPreferences("ml_session", Context.MODE_PRIVATE),
                ),
            )
    }
}
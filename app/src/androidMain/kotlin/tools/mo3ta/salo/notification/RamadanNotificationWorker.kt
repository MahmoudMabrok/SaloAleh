package tools.mo3ta.salo.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.russhwolf.settings.SharedPreferencesSettings
import tools.mo3ta.salo.R
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore
import tools.mo3ta.salo.data.ramadan.RamadanReminderType

class RamadanNotificationWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val typeId = inputData.getString(KEY_TYPE) ?: return Result.failure()
        val type = RamadanReminderType.entries.firstOrNull { it.id == typeId } ?: return Result.failure()
        ensureChannel(applicationContext)
        val title = localizedTitle(type)
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText("تذكير يوميات رمضان — محلي على موبايلك")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(applicationContext).notify(type.ordinal + 5000, notification)
        if (RamadanDiaryStore(
                SharedPreferencesSettings(applicationContext.getSharedPreferences("ml_session", Context.MODE_PRIVATE)),
            ).reminderEnabled(type)
        ) {
            RamadanReminderScheduler.reapplyAll()
        }
        return Result.success()
    }

    private fun localizedTitle(type: RamadanReminderType): String =
        when (type) {
            RamadanReminderType.Suhoor -> "تذكير السحور"
            RamadanReminderType.Iftar -> "تذكير الإفطار"
            RamadanReminderType.MorningAdhkar -> "أذكار الصباح"
            RamadanReminderType.EveningAdhkar -> "أذكار المساء"
            RamadanReminderType.Taraweeh -> "التراويح"
            RamadanReminderType.LastTen -> "العشر الأواخر"
            RamadanReminderType.ZakatFitr -> "زكاة الفطر"
        }

    companion object {
        const val KEY_TYPE = "ramadan_reminder_type"
        private const val CHANNEL_ID = "ramadan_reminders"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            mgr.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "تذكيرات يوميات رمضان",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            )
        }
    }
}
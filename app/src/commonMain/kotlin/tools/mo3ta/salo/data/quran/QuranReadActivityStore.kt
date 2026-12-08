package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.Settings

/**
 * Local Quran engagement timestamps for the abandonment reminder.
 * No Firebase — keys live beside other session prefs (`ml_session`).
 */
class QuranReadActivityStore(private val settings: Settings) {

    fun lastQuranReadAtMs(): Long = settings.getLong(KEY_LAST_READ_AT, 0L).coerceAtLeast(0L)

    fun recordQuranRead(nowMs: Long) {
        if (nowMs <= 0L) return
        settings.putLong(KEY_LAST_READ_AT, nowMs)
    }

    fun abandonmentReminderEnabled(): Boolean =
        settings.getBoolean(KEY_ABANDONMENT_REMINDER, true)

    fun setAbandonmentReminderEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_ABANDONMENT_REMINDER, enabled)
    }

    fun lastAbandonmentNotifiedAtMs(): Long =
        settings.getLong(KEY_LAST_NOTIFIED_AT, 0L).coerceAtLeast(0L)

    fun recordAbandonmentNotified(nowMs: Long) {
        if (nowMs <= 0L) return
        settings.putLong(KEY_LAST_NOTIFIED_AT, nowMs)
    }

    fun khatmaWirdNotifiedLocalDate(): String? =
        settings.getStringOrNull(KEY_KHATMA_WIRD_NOTIFIED_DATE)

    fun recordKhatmaWirdNotified(localDate: String) {
        settings.putString(KEY_KHATMA_WIRD_NOTIFIED_DATE, localDate)
    }

    companion object {
        const val KEY_LAST_READ_AT = "quran_last_read_at_ms"
        const val KEY_LAST_NOTIFIED_AT = "quran_abandonment_last_notified_at_ms"
        const val KEY_ABANDONMENT_REMINDER = "quran_abandonment_reminder_enabled"
        const val KEY_KHATMA_WIRD_NOTIFIED_DATE = "quran_khatma_wird_notified_local_date"
    }
}
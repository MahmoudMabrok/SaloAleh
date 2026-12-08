package tools.mo3ta.salo.notification

import java.time.LocalDate

/** The two paths can run concurrently (exact alarm and WorkManager). Only a successful post wins. */
internal object QuranDailyReminderGate {
    @Synchronized
    fun deliver(
        today: LocalDate,
        readWirdDate: () -> LocalDate?,
        readInactivityDate: () -> LocalDate?,
        postAndRecord: () -> Unit,
    ): Boolean {
        if (today == readWirdDate() || today == readInactivityDate()) return false
        postAndRecord()
        return true
    }
}

package tools.mo3ta.salo.crash

import android.content.Context

/** Sends a persisted crash analytics event from the previous session, if needed. */
object CrashStartup {
    fun flushPendingCrashReport(context: Context) {
        val store = CrashReportStore(context)
        val pending = store.loadPending() ?: return
        if (pending.analyticsSent) {
            store.clearPending()
            return
        }
        val sent = CrashAnalytics.logCrash(context, pending.toAnalyticsPayload())
        if (sent) {
            store.clearPending()
        }
    }
}
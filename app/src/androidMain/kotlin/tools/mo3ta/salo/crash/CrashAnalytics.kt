package tools.mo3ta.salo.crash

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent

object CrashAnalytics {
    fun logCrash(context: Context, payload: CrashAnalyticsPayload): Boolean = runCatching {
        val analytics = FirebaseAnalytics.getInstance(context)
        val params = CrashReportBuilder.analyticsParams(payload)
        analytics.logEvent(CrashReportBuilder.ANALYTICS_EVENT_NAME) {
            params.forEach { (key, value) ->
                if (value.isNotEmpty()) param(key, value)
            }
        }
    }.isSuccess
}
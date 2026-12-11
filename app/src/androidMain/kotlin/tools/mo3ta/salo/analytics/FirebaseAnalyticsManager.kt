package tools.mo3ta.salo.analytics

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import tools.mo3ta.salo.crash.AppScreenTracker
import tools.mo3ta.salo.crash.CrashReportBuilder

class FirebaseAnalyticsManager(private val context: Context) : AnalyticsManager {
    private val analytics: FirebaseAnalytics by lazy { FirebaseAnalytics.getInstance(context) }

    override fun setUserId(uid: String) {
        analytics.setUserId(uid)
    }

    override fun logAction(name: String, params: Map<String, String>) {
        if (name.endsWith("_screen_view")) {
            AppScreenTracker.setScreen(name)
        }
        analytics.logEvent("salo_$name") {
            params.forEach { (key, value) -> param(key, value) }
        }
    }

    override fun logView(
        name: String,
        params: Map<String, String>
    ) {
        AppScreenTracker.setScreen(name)
        analytics.logEvent("salo_screen_view_$name"){
            params.forEach { (key, value) -> param(key, value) }
        }
    }

    override fun logCrash(params: Map<String, String>) {
        analytics.logEvent(CrashReportBuilder.ANALYTICS_EVENT_NAME) {
            params.forEach { (key, value) ->
                if (value.isNotEmpty()) {
                    param(key, value.take(CrashReportBuilder.MAX_PARAM_CHARS))
                }
            }
        }
    }
}

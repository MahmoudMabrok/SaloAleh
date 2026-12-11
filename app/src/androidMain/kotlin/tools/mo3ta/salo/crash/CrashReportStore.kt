package tools.mo3ta.salo.crash

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class CrashReportStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun savePending(report: StoredCrashReport): Boolean {
        val editor = prefs.edit()
            .putString(KEY_PAYLOAD, json.encodeToString(report))
            .putLong(KEY_LAST_HANDLED_MS, report.lastHandledAtMs)
        return editor.commit()
    }

    fun loadPending(): StoredCrashReport? {
        val raw = prefs.getString(KEY_PAYLOAD, null) ?: return null
        return runCatching { json.decodeFromString<StoredCrashReport>(raw) }.getOrNull()
    }

    fun clearPending() {
        prefs.edit()
            .remove(KEY_PAYLOAD)
            .commit()
    }

    fun markAnalyticsSent() {
        val current = loadPending() ?: return
        prefs.edit()
            .putString(KEY_PAYLOAD, json.encodeToString(current.copy(analyticsSent = true)))
            .commit()
    }

    fun lastHandledCrashMs(): Long = prefs.getLong(KEY_LAST_HANDLED_MS, 0L)

    fun recordCrashUiShown(nowMs: Long) {
        prefs.edit().putLong(KEY_LAST_HANDLED_MS, nowMs).commit()
    }

    companion object {
        const val PREFS_NAME = "salo_crash_reports"
        private const val KEY_PAYLOAD = "pending_crash"
        private const val KEY_LAST_HANDLED_MS = "last_handled_crash_ms"
    }
}

@Serializable
data class StoredCrashReport(
    val exceptionClass: String,
    val message: String,
    val rootCause: String,
    val location: String,
    val threadName: String,
    val versionName: String,
    val versionCode: Int,
    val screen: String,
    val stackSummary: String,
    val timestampMs: Long,
    val analyticsSent: Boolean = false,
    val lastHandledAtMs: Long = 0L,
) {
    fun toAnalyticsPayload(): CrashAnalyticsPayload = CrashAnalyticsPayload(
        exceptionClass = exceptionClass,
        message = message,
        rootCause = rootCause,
        location = location,
        threadName = threadName,
        versionName = versionName,
        versionCode = versionCode,
        screen = screen,
        stackSummary = stackSummary,
    )

    companion object {
        fun from(payload: CrashAnalyticsPayload, timestampMs: Long, analyticsSent: Boolean): StoredCrashReport =
            StoredCrashReport(
                exceptionClass = payload.exceptionClass,
                message = payload.message,
                rootCause = payload.rootCause,
                location = payload.location,
                threadName = payload.threadName,
                versionName = payload.versionName,
                versionCode = payload.versionCode,
                screen = payload.screen,
                stackSummary = payload.stackSummary,
                timestampMs = timestampMs,
                analyticsSent = analyticsSent,
            )
    }
}
package tools.mo3ta.salo.crash

import android.content.Context
import android.content.Intent
import android.os.Process
import kotlin.system.exitProcess
import tools.mo3ta.salo.BuildConfig
import tools.mo3ta.salo.CrashActivity

class GlobalCrashHandler(
    private val appContext: Context,
    private val store: CrashReportStore,
    private val inCrashProcess: Boolean,
    private val previous: Thread.UncaughtExceptionHandler?,
) : Thread.UncaughtExceptionHandler {

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        val now = System.currentTimeMillis()
        val fromCrashUi = CrashReportBuilder.originatesFromCrashUi(throwable)
        val bypassUi = CrashLoopGuard.shouldBypassCrashUi(
            nowMs = now,
            lastHandledCrashMs = store.lastHandledCrashMs(),
            inCrashProcess = inCrashProcess,
            originatesFromCrashUi = fromCrashUi,
        )

        val payload = CrashReportBuilder.buildAnalyticsPayload(
            throwable = throwable,
            threadName = thread.name,
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
            screen = AppScreenTracker.current(),
        )
        val stored = StoredCrashReport.from(
            payload = payload,
            timestampMs = now,
            analyticsSent = false,
        )
        val persisted = store.savePending(
            if (bypassUi) stored else stored.copy(lastHandledAtMs = now),
        )
        if (persisted) {
            val sent = CrashAnalytics.logCrash(appContext, payload)
            if (sent) store.markAnalyticsSent()
        }

        if (bypassUi) {
            previous?.uncaughtException(thread, throwable)
            return
        }

        store.recordCrashUiShown(now)
        runCatching {
            val intent = Intent(appContext, CrashActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            appContext.startActivity(intent)
        }
        Process.killProcess(Process.myPid())
        exitProcess(10)
    }

    companion object {
        fun install(context: Context, inCrashProcess: Boolean) {
            val store = CrashReportStore(context)
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            if (previous is GlobalCrashHandler) return
            Thread.setDefaultUncaughtExceptionHandler(
                GlobalCrashHandler(context.applicationContext, store, inCrashProcess, previous),
            )
        }
    }
}
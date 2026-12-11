package tools.mo3ta.salo.crash

/** Prevents infinite crash → apology → crash loops. */
object CrashLoopGuard {
    const val WINDOW_MS = 10_000L

    fun shouldBypassCrashUi(
        nowMs: Long,
        lastHandledCrashMs: Long,
        inCrashProcess: Boolean,
        originatesFromCrashUi: Boolean,
    ): Boolean {
        if (inCrashProcess) return true
        if (originatesFromCrashUi) return true
        if (lastHandledCrashMs > 0L && nowMs - lastHandledCrashMs < WINDOW_MS) return true
        return false
    }
}
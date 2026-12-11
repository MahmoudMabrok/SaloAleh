package tools.mo3ta.salo.crash

/** Builds crash payloads for persistence and Firebase Analytics (`app_crash`). */
object CrashReportBuilder {
    const val ANALYTICS_EVENT_NAME = "app_crash"
    const val MAX_PARAM_CHARS = 100
    const val MAX_ROOT_STACK_FRAMES = 5
    const val APP_FRAME_PREFIX = "tools.mo3ta.salo"

    private val CRASH_UI_MARKERS = listOf(
        "CrashActivity",
        "CrashApology",
        "GlobalCrashHandler",
    )

    fun truncate(value: String, maxChars: Int = MAX_PARAM_CHARS): String =
        if (value.length <= maxChars) value else value.take(maxChars)

    fun rootCause(throwable: Throwable): Throwable {
        var current = throwable
        while (current.cause != null) {
            current = current.cause!!
        }
        return current
    }

    fun rootCauseLabel(throwable: Throwable): String {
        val root = rootCause(throwable)
        return truncate("${root::class.java.name}: ${root.message.orEmpty()}")
    }

    fun stackSummary(throwable: Throwable, maxFrames: Int = MAX_ROOT_STACK_FRAMES): String {
        val root = rootCause(throwable)
        val lines = root.stackTrace.take(maxFrames).map { frame ->
            "${frame.className}.${frame.methodName}:${frame.lineNumber}"
        }
        return truncate(lines.joinToString(" | "))
    }

    fun firstAppFrame(throwable: Throwable): String {
        val stack = throwable.stackTraceToString().lineSequence()
        for (line in stack) {
            val trimmed = line.trim()
            if (trimmed.startsWith("at ") && APP_FRAME_PREFIX in trimmed) {
                if (CRASH_UI_MARKERS.any { trimmed.contains(it) }) continue
                val withoutAt = trimmed.removePrefix("at ")
                return truncate(withoutAt.substringBefore("(").trim())
            }
        }
        for (frame in throwable.stackTrace) {
            if (frame.className.startsWith(APP_FRAME_PREFIX)) {
                if (CRASH_UI_MARKERS.any { frame.className.contains(it) }) continue
                return truncate("${frame.className}.${frame.methodName}:${frame.lineNumber}")
            }
        }
        walkCauses(throwable).forEach { cause ->
            for (frame in cause.stackTrace) {
                if (frame.className.startsWith(APP_FRAME_PREFIX)) {
                    if (CRASH_UI_MARKERS.any { frame.className.contains(it) }) continue
                    return truncate("${frame.className}.${frame.methodName}:${frame.lineNumber}")
                }
            }
        }
        return ""
    }

    fun originatesFromCrashUi(throwable: Throwable): Boolean {
        fun stackMentionsCrashUi(throwable: Throwable): Boolean =
            throwable.stackTrace.any { frame ->
                CRASH_UI_MARKERS.any { marker -> frame.className.contains(marker) }
            }
        return walkCauses(throwable).any { stackMentionsCrashUi(it) }
    }

    fun analyticsParams(report: CrashAnalyticsPayload): Map<String, String> = mapOf(
        "exception" to truncate(report.exceptionClass),
        "message" to truncate(report.message),
        "location" to truncate(report.location),
        "root_cause" to truncate(report.rootCause),
        "thread" to truncate(report.threadName),
        "version_code" to report.versionCode.toString(),
        "screen" to truncate(report.screen),
    )

    fun buildAnalyticsPayload(
        throwable: Throwable,
        threadName: String,
        versionName: String,
        versionCode: Int,
        screen: String,
    ): CrashAnalyticsPayload {
        val root = rootCause(throwable)
        return CrashAnalyticsPayload(
            exceptionClass = throwable::class.java.name,
            message = throwable.message.orEmpty(),
            rootCause = "${root::class.java.name}: ${root.message.orEmpty()}",
            location = firstAppFrame(throwable),
            threadName = threadName,
            versionName = versionName,
            versionCode = versionCode,
            screen = screen,
            stackSummary = stackSummary(throwable),
        )
    }

    private fun walkCauses(throwable: Throwable): Sequence<Throwable> = sequence {
        var current: Throwable? = throwable
        while (current != null) {
            yield(current)
            current = current.cause
        }
    }
}

data class CrashAnalyticsPayload(
    val exceptionClass: String,
    val message: String,
    val rootCause: String,
    val location: String,
    val threadName: String,
    val versionName: String,
    val versionCode: Int,
    val screen: String,
    val stackSummary: String,
)
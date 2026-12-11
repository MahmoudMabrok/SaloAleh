package tools.mo3ta.salo.crash

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CrashReportBuilderTest {

    @Test
    fun truncate_limits_param_length() {
        val long = "a".repeat(150)
        assertEquals(100, CrashReportBuilder.truncate(long).length)
        assertEquals("short", CrashReportBuilder.truncate("short"))
    }

    @Test
    fun rootCause_walks_cause_chain() {
        val root = IllegalStateException("root")
        val wrapped = RuntimeException("outer", root)
        assertEquals(root, CrashReportBuilder.rootCause(wrapped))
    }

    @Test
    fun firstAppFrame_skips_crash_ui_and_uses_app_code() {
        val error = AppLayerException()
        val frame = CrashReportBuilder.firstAppFrame(error)
        assertTrue(frame.startsWith("tools.mo3ta.salo.crash.AppLayerException"))
        assertFalse(frame.contains("CrashActivity"))
    }

    @Test
    fun analyticsParams_include_required_fields() {
        val payload = CrashAnalyticsPayload(
            exceptionClass = "java.lang.RuntimeException",
            message = "boom",
            rootCause = "java.lang.IllegalStateException: root",
            location = "tools.mo3ta.salo.ui.Main.foo:12",
            threadName = "main",
            versionName = "5.1.1",
            versionCode = 217,
            screen = "Mohamed_lovers",
            stackSummary = "tools.mo3ta.salo.Foo.bar:1",
        )
        val params = CrashReportBuilder.analyticsParams(payload)
        assertEquals("java.lang.RuntimeException", params["exception"])
        assertEquals("boom", params["message"])
        assertEquals("tools.mo3ta.salo.ui.Main.foo:12", params["location"])
        assertEquals("java.lang.IllegalStateException: root", params["root_cause"])
        assertEquals("main", params["thread"])
        assertEquals("217", params["version_code"])
        assertEquals("Mohamed_lovers", params["screen"])
    }

    @Test
    fun originatesFromCrashUi_detects_crash_activity_frames() {
        val error = CrashUiException()
        assertTrue(CrashReportBuilder.originatesFromCrashUi(error))
        assertFalse(CrashReportBuilder.originatesFromCrashUi(PlainAppException()))
    }
}

private class AppLayerException : RuntimeException("fail") {
    init {
        stackTrace = arrayOf(
            StackTraceElement(
                "tools.mo3ta.salo.crash.CrashActivity",
                "onCreate",
                "CrashActivity.kt",
                10,
            ),
            StackTraceElement(
                "tools.mo3ta.salo.crash.AppLayerException",
                "<init>",
                "CrashReportBuilderTest.kt",
                1,
            ),
        )
    }
}

private class PlainAppException : RuntimeException("plain") {
    init {
        stackTrace = arrayOf(
            StackTraceElement(
                "tools.mo3ta.salo.ui.MohamedLoversScreen",
                "onTap",
                "MohamedLoversScreen.kt",
                42,
            ),
        )
    }
}

private class CrashUiException : RuntimeException("crash ui") {
    init {
        stackTrace = arrayOf(
            StackTraceElement(
                "tools.mo3ta.salo.CrashActivity",
                "onCreate",
                "CrashActivity.kt",
                20,
            ),
        )
    }
}
package tools.mo3ta.salo.crash

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CrashLoopGuardTest {

    @Test
    fun bypasses_in_crash_process() {
        assertTrue(
            CrashLoopGuard.shouldBypassCrashUi(
                nowMs = 20_000L,
                lastHandledCrashMs = 0L,
                inCrashProcess = true,
                originatesFromCrashUi = false,
            ),
        )
    }

    @Test
    fun bypasses_when_recent_crash_was_handled() {
        assertTrue(
            CrashLoopGuard.shouldBypassCrashUi(
                nowMs = 15_000L,
                lastHandledCrashMs = 10_000L,
                inCrashProcess = false,
                originatesFromCrashUi = false,
            ),
        )
    }

    @Test
    fun bypasses_when_throwable_originates_from_crash_ui() {
        assertTrue(
            CrashLoopGuard.shouldBypassCrashUi(
                nowMs = 100_000L,
                lastHandledCrashMs = 0L,
                inCrashProcess = false,
                originatesFromCrashUi = true,
            ),
        )
    }

    @Test
    fun shows_crash_ui_for_normal_crash() {
        assertFalse(
            CrashLoopGuard.shouldBypassCrashUi(
                nowMs = 100_000L,
                lastHandledCrashMs = 0L,
                inCrashProcess = false,
                originatesFromCrashUi = false,
            ),
        )
    }
}
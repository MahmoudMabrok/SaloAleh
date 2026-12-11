package tools.mo3ta.salo.crash

import kotlin.concurrent.Volatile

/** Last screen name reported to analytics — best-effort for crash reports. */
object AppScreenTracker {
    @Volatile
    private var currentScreen: String = ""

    fun setScreen(name: String) {
        if (name.isNotBlank()) currentScreen = name
    }

    fun current(): String = currentScreen
}
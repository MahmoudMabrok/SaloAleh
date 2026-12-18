package tools.mo3ta.salo.smoke

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Configurator
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.File
object SmokeTestSupport {
    const val PACKAGE = "tools.mo3ta.salo"
    private const val UI_TIMEOUT_MS = 15_000L

    fun device(): UiDevice {
        Configurator.getInstance().apply {
            waitForIdleTimeout = 1_000L
            waitForSelectorTimeout = UI_TIMEOUT_MS
        }
        return UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    }

    fun launchCold() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.packageManager.getLaunchIntentForPackage(PACKAGE)?.let { intent ->
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
            context.startActivity(intent)
        } ?: error("No launch intent for $PACKAGE")
    }

    fun dismissStartupOverlays(device: UiDevice) {
        repeat(28) {
            if (device.clickIfShown(By.text("تخطّي"))) return@repeat
            if (device.clickIfShown(By.text("التالي"))) return@repeat
            if (device.clickIfShown(By.text("ابدأ الآن ✨"))) return@repeat
            if (device.clickIfShown(By.text("لاحقاً"))) return@repeat
            if (device.clickIfShown(By.text("تخطي"))) return@repeat
            if (device.clickIfShown(By.text("متابعة"))) return@repeat
            if (device.clickIfShown(By.text("فهمت"))) return@repeat
            if (device.clickIfShown(By.desc("Navigate up"))) return@repeat
            if (device.clickIfShown(By.desc("رجوع"))) return@repeat
            Thread.sleep(350)
        }
    }

    fun clickBottomNav(device: UiDevice, contentDescription: String) {
        val tab = checkNotNull(
            device.wait(Until.findObject(By.desc(contentDescription)), UI_TIMEOUT_MS),
        ) { "Bottom nav tab not found: $contentDescription" }
        tab.click()
        settle(device)
    }

    fun tapHomeSalawat(device: UiDevice) {
        val w = device.displayWidth
        val h = device.displayHeight
        device.click(w / 2, (h * 0.42f).toInt())
        settle(device)
    }

    fun saveScreenshot(device: UiDevice, name: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = File(context.cacheDir, "smoke-screenshots")
        dir.mkdirs()
        val file = File(dir, "$name.png")
        device.takeScreenshot(file)
        val externalDir = File(context.getExternalFilesDir(null), "smoke-screenshots")
        externalDir.mkdirs()
        file.copyTo(File(externalDir, file.name), overwrite = true)
    }

    fun assertNoCrashInLogcat() {
        val log = device().executeShellCommand("logcat -d")
        val fatalBlock = log.indexOf("FATAL EXCEPTION")
        if (fatalBlock >= 0) {
            val snippet = log.substring(fatalBlock).lineSequence().take(40).joinToString("\n")
            if (snippet.contains(PACKAGE)) {
                throw AssertionError("FATAL EXCEPTION in logcat:\n$snippet")
            }
        }
        if (log.contains("ANR in $PACKAGE") && log.contains("Input dispatching timed out")) {
            throw AssertionError("Foreground ANR for $PACKAGE in logcat")
        }
        if (!isAppProcessRunning()) {
            throw AssertionError("App process is not running after smoke walk")
        }
    }

    private fun isAppProcessRunning(): Boolean {
        val out = device().executeShellCommand("pidof $PACKAGE").trim()
        return out.isNotEmpty()
    }

    private fun UiDevice.clickIfShown(selector: BySelector): Boolean {
        val node = findObject(selector) ?: return false
        node.click()
        settle(this)
        return true
    }

  /** Compose can keep the idle counter busy; bounded sleep is more reliable on CI emulators. */
    private fun settle(device: UiDevice) {
        device.waitForWindowUpdate(PACKAGE, 5_000L)
        Thread.sleep(400)
    }
}
package tools.mo3ta.salo.smoke

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end smoke on the minified release binary: main tabs, Rajab/Ramadan prep entry,
 * groups, settings, and mushaf entry when the hub exposes Quran challenge.
 */
@RunWith(AndroidJUnit4::class)
class ReleaseSmokeWalkTest {

    @Test
    fun walkMainPathsWithoutCrash() {
        val device = SmokeTestSupport.device()
        device.executeShellCommand("logcat -c")
        SmokeTestSupport.launchCold()
        SmokeTestSupport.dismissStartupOverlays(device)
        SmokeTestSupport.saveScreenshot(device, "01-home")

        SmokeTestSupport.tapHomeSalawat(device)
        SmokeTestSupport.clickBottomNav(device, "التحديات")
        SmokeTestSupport.dismissStartupOverlays(device)
        SmokeTestSupport.saveScreenshot(device, "02-challenges")

        openRamadanPrepIfPresent(device)
        SmokeTestSupport.dismissStartupOverlays(device)
        SmokeTestSupport.saveScreenshot(device, "03-ramadan-prep")

        openRajabWorkIfPresent(device)
        SmokeTestSupport.dismissStartupOverlays(device)
        SmokeTestSupport.saveScreenshot(device, "04-rajab-works")

        openGroupsIfPresent(device)
        SmokeTestSupport.saveScreenshot(device, "05-groups")

        SmokeTestSupport.clickBottomNav(device, "الإعدادات")
        device.waitForIdle()
        SmokeTestSupport.saveScreenshot(device, "06-settings")

        SmokeTestSupport.clickBottomNav(device, "محبو محمد")
        SmokeTestSupport.assertNoCrashInLogcat()

        copyScreenshotsToOutputs()
    }

    private fun openRamadanPrepIfPresent(device: androidx.test.uiautomator.UiDevice) {
        val entry = device.findObject(By.textContains("الاستعداد لرمضان"))
            ?: device.findObject(By.textContains("رمضان"))
        entry?.click()
        device.waitForIdle()
        Thread.sleep(1_500)
        device.pressBack()
        device.waitForIdle()
    }

    private fun openRajabWorkIfPresent(device: androidx.test.uiautomator.UiDevice) {
        SmokeTestSupport.clickBottomNav(device, "التحديات")
        val teaser = device.findObject(By.textContains("أعمال رجب"))
            ?: device.findObject(By.textContains("رجب"))
        teaser?.click()
        device.waitForIdle()
        Thread.sleep(1_500)
        device.pressBack()
        device.waitForIdle()
    }

    private fun openGroupsIfPresent(device: androidx.test.uiautomator.UiDevice) {
        SmokeTestSupport.clickBottomNav(device, "التحديات")
        val chip = device.findObject(By.textContains("المجموعات"))
            ?: device.findObject(By.textContains("مجموعة"))
        chip?.click()
        device.waitForIdle()
        Thread.sleep(1_500)
        device.pressBack()
        device.waitForIdle()
    }

    private fun copyScreenshotsToOutputs() {
        val inst = InstrumentationRegistry.getInstrumentation()
        val cacheDir = java.io.File(inst.targetContext.cacheDir, "smoke-screenshots")
        val outDir = java.io.File(inst.targetContext.getExternalFilesDir(null), "smoke-screenshots")
        if (!cacheDir.exists()) return
        outDir.mkdirs()
        cacheDir.listFiles()?.forEach { file ->
            file.copyTo(java.io.File(outDir, file.name), overwrite = true)
        }
    }
}
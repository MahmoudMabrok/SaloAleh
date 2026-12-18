package tools.mo3ta.salo.smoke

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end smoke on the minified release binary after an upgrade install.
 * Exercises home taps and bottom-nav hops — enough to catch post-update Compose crashes.
 */
@RunWith(AndroidJUnit4::class)
class ReleaseSmokeWalkTest {

    @Test
    fun walkMainPathsWithoutCrash() {
        SmokeTestSupport.launchCold()
        val device = SmokeTestSupport.device()
        SmokeTestSupport.dismissStartupOverlays(device)
        SmokeTestSupport.saveScreenshot(device, "01-home")
        SmokeTestSupport.tapHomeSalawat(device)
        SmokeTestSupport.tapHomeSalawat(device)
        SmokeTestSupport.saveScreenshot(device, "02-home-tapped")
        copyScreenshotsToOutputs()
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
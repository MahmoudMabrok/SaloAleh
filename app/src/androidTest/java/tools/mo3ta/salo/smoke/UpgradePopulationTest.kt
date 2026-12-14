package tools.mo3ta.salo.smoke

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/** Seeds realistic local state before an upgrade install (same package, preserved data). */
@RunWith(AndroidJUnit4::class)
class UpgradePopulationTest {

    @Test
    fun populateSessionForUpgrade() {
        val device = SmokeTestSupport.device()
        SmokeTestSupport.launchCold()
        SmokeTestSupport.dismissStartupOverlays(device)
        SmokeTestSupport.tapHomeSalawat(device)
        SmokeTestSupport.tapHomeSalawat(device)
        SmokeTestSupport.clickBottomNav(device, "التحديات")
        SmokeTestSupport.dismissStartupOverlays(device)
        SmokeTestSupport.clickBottomNav(device, "محبو محمد")
        device.waitForIdle()
        Thread.sleep(1_500)
    }
}
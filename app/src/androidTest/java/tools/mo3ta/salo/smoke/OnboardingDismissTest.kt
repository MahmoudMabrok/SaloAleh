package tools.mo3ta.salo.smoke

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import org.junit.Test
import org.junit.runner.RunWith

/** Finishes first-run onboarding on the installed release APK (used before upgrade smoke). */
@RunWith(AndroidJUnit4::class)
class OnboardingDismissTest {

    @Test
    fun completeOnboardingToHome() {
        SmokeTestSupport.launchCold()
        val device = SmokeTestSupport.device()
        SmokeTestSupport.dismissStartupOverlays(device)
        SmokeTestSupport.saveScreenshot(device, "00-baseline-pre-assert")
        val onSkip = device.findObject(By.text("تخطّي")) != null ||
            device.findObject(By.text("تخطي")) != null
        val onWelcome = device.findObject(By.textContains("أهلًا بك")) != null
        if (onSkip || onWelcome) {
            throw AssertionError("Onboarding still visible after dismiss (not on home)")
        }
    }
}
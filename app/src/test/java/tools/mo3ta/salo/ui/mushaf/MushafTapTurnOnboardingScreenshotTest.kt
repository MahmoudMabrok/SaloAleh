package tools.mo3ta.salo.ui.mushaf

import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.AndroidComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinContext
import org.koin.core.context.GlobalContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.quran.MushafLineSpacing
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.data.quran.MushafTextSize
import tools.mo3ta.salo.ui.PrMediaScreenshotPaths
import tools.mo3ta.salo.ui.quran.MUSHAF_TAP_TURN_ONBOARDING_TAG
import tools.mo3ta.salo.ui.quran.MushafReaderBody

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h820dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class MushafTapTurnOnboardingScreenshotTest {

    private val samplePage = 50

    private fun ComponentActivity.applyNightMode(night: Boolean) {
        val res = resources
        val config = Configuration(res.configuration)
        config.uiMode = (config.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
            if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
        @Suppress("DEPRECATION")
        res.updateConfiguration(config, res.displayMetrics)
    }

    private fun AndroidComposeUiTest<ComponentActivity>.capturePng(baseName: String, dark: Boolean) {
        val suffix = if (dark) "dark" else "light"
        val file = File(PrMediaScreenshotPaths.outputDir(), "$baseName-$suffix.png")
        val view = activity!!.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue("PNG too small: ${file.absolutePath}", file.length() > 4_000)
    }

    private fun AndroidComposeUiTest<ComponentActivity>.waitForMushafPainted() {
        for (attempt in 0 until 40) {
            mainClock.advanceTimeBy(500)
            waitForIdle()
            try {
                val view = activity!!.window.decorView
                val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                view.draw(Canvas(bitmap))
                val sample = IntArray(bitmap.width * bitmap.height)
                bitmap.getPixels(sample, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                val distinct = sample.map { it and 0x00FFFFFF }.toSet().size
                check(distinct > 20)
                return
            } catch (_: IllegalStateException) {
                if (attempt == 39) throw AssertionError("mushaf did not paint")
            }
        }
    }

    private fun AndroidComposeUiTest<ComponentActivity>.mountReader(darkPaper: Boolean) {
        val prefs = GlobalContext.get().get<MushafReaderPreferences>()
        runBlocking(Dispatchers.Default) {
            prefs.darkPaper = darkPaper
            prefs.pageCurl = false
            prefs.divisionMarks = true
        }
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(780.dp)
                            .background(Color.White),
                    ) {
                        MushafReaderBody(
                            startPage = samplePage,
                            showSettingsChrome = false,
                            textSize = MushafTextSize.Default,
                            lineSpacing = MushafLineSpacing.Compact,
                            pagerBeyondViewport = 0,
                            tapTurnOnboardingOverride = true,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }

    @Test
    fun mushafTapTurnOnboarding_light() = runAndroidComposeUiTest<ComponentActivity> {
        activity!!.applyNightMode(false)
        mountReader(darkPaper = false)
        waitForMushafPainted()
        waitForIdle()
        onNodeWithTag(MUSHAF_TAP_TURN_ONBOARDING_TAG).assertIsDisplayed()
        onNodeWithText("قلّب الصفحات بالضغط").assertIsDisplayed()
        onNodeWithText("اضغط على اليسار للصفحة التالية", substring = true).assertIsDisplayed()
        onNodeWithText("اضغط على اليمين للصفحة السابقة", substring = true).assertIsDisplayed()
        onNodeWithText("فهمت").assertIsDisplayed()
        capturePng("mushaf-tap-turn-onboarding", dark = false)
    }

    @Test
    fun mushafTapTurnOnboarding_dark() = runAndroidComposeUiTest<ComponentActivity> {
        activity!!.applyNightMode(true)
        mountReader(darkPaper = true)
        waitForMushafPainted()
        waitForIdle()
        onNodeWithTag(MUSHAF_TAP_TURN_ONBOARDING_TAG).assertIsDisplayed()
        capturePng("mushaf-tap-turn-onboarding", dark = true)
    }
}
package tools.mo3ta.salo.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import java.io.File
import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.domain.MOHAMED_LOVERS_MANUAL_DAILY_CAP
import tools.mo3ta.salo.initComposeResourcesAndroidContext

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class ManualSalawatSheetCapErrorTest {

    @Test
    fun empty_input_with_zero_remaining_hides_cap_error() = runAndroidComposeUiTest<ComponentActivity> {
        initComposeResourcesAndroidContext(activity!!.applicationContext)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    ManualSalawatSheetScreenshotHost(remaining = 0)
                }
            }
        }
        waitForIdle()
        onNodeWithTag(MANUAL_SALAWAT_SHEET_BODY_TEST_TAG).assertExists()
        onNodeWithTag(MANUAL_SALAWAT_CAP_ERROR_TEST_TAG).assertDoesNotExist()
        saveDecorShot(activity!!, "manual_salawat_empty_zero_remaining")
    }

    @Test
    fun positive_input_with_zero_remaining_shows_exhausted_message() = runAndroidComposeUiTest<ComponentActivity> {
        initComposeResourcesAndroidContext(activity!!.applicationContext)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    ManualSalawatSheetScreenshotHost(remaining = 0, initialCustomText = "100")
                }
            }
        }
        waitForIdle()
        onNodeWithTag(MANUAL_SALAWAT_CAP_ERROR_TEST_TAG).assertExists()
        onNodeWithText("استنفدت حصتك اليومية", substring = true).assertExists()
        onNodeWithText("، لا يمكن", substring = true).assertExists()
        saveDecorShot(activity!!, "manual_salawat_exhausted_with_count")
    }

    @Test
    fun over_cap_entry_shows_cap_error_with_arabic_digits() = runAndroidComposeUiTest<ComponentActivity> {
        initComposeResourcesAndroidContext(activity!!.applicationContext)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    ManualSalawatSheetScreenshotHost(
                        remaining = MOHAMED_LOVERS_MANUAL_DAILY_CAP,
                        initialCustomText = "20000",
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag(MANUAL_SALAWAT_CAP_ERROR_TEST_TAG).assertExists()
        onNodeWithText("١٥٠٠٠", substring = true).assertExists()
        saveDecorShot(activity!!, "manual_salawat_over_cap")
    }

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")!!)
        return if (File(dir, "settings.gradle.kts").exists()) dir else checkNotNull(dir.parentFile)
    }

    private fun saveDecorShot(activity: ComponentActivity, name: String) {
        val decor = activity.window.decorView
        decor.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(822, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(1800, android.view.View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 822, 1800)
        val bitmap = Bitmap.createBitmap(822, 1800, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).let { decor.draw(it) }
        val nonWhite = countNonWhitePixels(bitmap)
        assertTrue("Screenshot $name looks blank (nonWhite=$nonWhite)", nonWhite > 500)
        val outDir = File(repoRoot(), "docs/screenshots/manual-salawat-cap-fix")
        outDir.mkdirs()
        File(outDir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun countNonWhitePixels(bitmap: Bitmap): Int {
        var count = 0
        val stepX = (bitmap.width / 24).coerceAtLeast(1)
        val stepY = (bitmap.height / 24).coerceAtLeast(1)
        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val px = bitmap.getPixel(x, y)
                val r = android.graphics.Color.red(px)
                val g = android.graphics.Color.green(px)
                val b = android.graphics.Color.blue(px)
                if (abs(r - 255) + abs(g - 255) + abs(b - 255) > 30) count++
                x += stepX
            }
            y += stepY
        }
        return count
    }
}
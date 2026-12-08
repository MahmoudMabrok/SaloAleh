package tools.mo3ta.salo.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.settings.SettingsScreen

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class StatusBarScreenshotTest {

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun outputDir(): File {
        val pr = System.getenv("PR_SCREENSHOT_DIR")?.trim().orEmpty()
        val sub = if (pr.isNotEmpty()) pr else "statusbar"
        return File(repoRoot(), "docs/screenshots/$sub").apply { mkdirs() }
    }

    private fun capture(activity: ComponentActivity?, name: String) {
        val decor = activity?.window?.decorView ?: return
        val bitmap = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).let { decor.draw(it) }
        File(outputDir(), "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun prepareActivity(activity: ComponentActivity?) {
        activity?.configureSaloSystemBars()
        activity?.window?.decorView?.setBackgroundColor(AndroidColor.parseColor("#16213e"))
    }

    @Test
    fun statusBarHomeUsesLightIcons() = runAndroidComposeUiTest<ComponentActivity> {
        prepareActivity(activity)
        setContent {
            AppSystemBarsEffect()
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(MohamedLoversPalette.SkyTop),
                    ) {
                        MohamedLoversScreen(announcementsEnabled = false)
                    }
                }
            }
        }
        waitForIdle()
        val controller = androidx.core.view.WindowCompat.getInsetsController(
            activity!!.window,
            activity!!.window.decorView,
        )
        assertFalse(controller.isAppearanceLightStatusBars)
        capture(activity, "statusbar-home")
    }

    @Test
    fun statusBarSettingsUsesLightIcons() = runAndroidComposeUiTest<ComponentActivity> {
        prepareActivity(activity)
        setContent {
            AppSystemBarsEffect()
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.fillMaxSize()) {
                        SettingsScreen(onBack = {}, showBackButton = false)
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithTag("settings_hub").assertExists()
        val controller = androidx.core.view.WindowCompat.getInsetsController(
            activity!!.window,
            activity!!.window.decorView,
        )
        assertFalse(controller.isAppearanceLightStatusBars)
        capture(activity, "statusbar-settings")
    }
}
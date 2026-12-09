package tools.mo3ta.salo.ui.settings

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.LayoutDirection
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class SettingsScreenshotTest {

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun capture(activity: ComponentActivity?, name: String) {
        val decor = activity?.window?.decorView ?: return
        val bitmap = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).let { decor.draw(it) }
        val outDir = File(repoRoot(), "docs/screenshots/settings")
        outDir.mkdirs()
        File(outDir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun settingsHubMushafAndFeaturedApps() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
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
        onNodeWithTag("settings_hub_grid").assertExists()
        onNodeWithTag("settings_hub_about").assertExists()
        onNodeWithText("تطبيقات مميزة").assertExists()
        capture(activity, "settings-hub-grid")

        onNodeWithTag("settings_hub_my_account").performClick()
        waitForIdle()
        onNodeWithTag("settings_category_my_account").assertExists()
        capture(activity, "account-merged-top")
        onNodeWithTag("settings_category_my_account").performTouchInput { repeat(3) { swipeUp() } }
        waitForIdle()
        capture(activity, "account-merged-bottom")

        onNodeWithTag("settings_subpage_back").performClick()
        waitForIdle()

        onNodeWithTag("settings_hub_mushaf").performClick()
        waitForIdle()
        onNodeWithTag("settings_category_mushaf").assertExists()
        capture(activity, "mushaf-category")

        onNodeWithTag("settings_subpage_back").performClick()
        waitForIdle()

        onNodeWithTag("settings_hub_featured_apps").performClick()
        waitForIdle()
        onNodeWithTag("featured_apps_screen").assertExists()
        onNodeWithTag("featured_app_card_0").assertExists()
        onNodeWithTag("featured_app_card_4").assertExists()
        capture(activity, "featured-apps")

        onNodeWithTag("featured_app_card_0").performClick()
        waitForIdle()
        onNodeWithTag("featured_app_detail_screen").assertExists()
        capture(activity, "featured-apps-detail")
    }
}
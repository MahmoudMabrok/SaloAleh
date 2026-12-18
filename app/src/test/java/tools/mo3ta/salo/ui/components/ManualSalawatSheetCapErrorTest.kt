package tools.mo3ta.salo.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import java.io.File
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
                ManualSalawatSheet(
                    isOpen = true,
                    remaining = 0,
                    onDismiss = {},
                    onSubmit = {},
                )
            }
        }
        waitForIdle()
        onNodeWithTag(MANUAL_SALAWAT_CAP_ERROR_TEST_TAG).assertDoesNotExist()
        saveShot(activity!!, "manual_salawat_empty_zero_remaining")
    }

    @Test
    fun over_cap_entry_shows_cap_error() = runAndroidComposeUiTest<ComponentActivity> {
        initComposeResourcesAndroidContext(activity!!.applicationContext)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ManualSalawatSheet(
                    isOpen = true,
                    remaining = MOHAMED_LOVERS_MANUAL_DAILY_CAP,
                    onDismiss = {},
                    onSubmit = {},
                )
            }
        }
        waitForIdle()
        onNodeWithText("أدخل العدد", substring = true).performTextInput("20000")
        waitForIdle()
        onNodeWithTag(MANUAL_SALAWAT_CAP_ERROR_TEST_TAG).assertExists()
        saveShot(activity!!, "manual_salawat_over_cap")
    }

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun saveShot(activity: ComponentActivity, name: String) {
        val decor = activity.window.decorView
        val bitmap = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).let { decor.draw(it) }
        val outDir = File(repoRoot(), "docs/screenshots/manual-salawat-cap-fix")
        outDir.mkdirs()
        File(outDir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
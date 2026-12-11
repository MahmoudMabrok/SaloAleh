package tools.mo3ta.salo.ui.crash

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.initComposeResourcesAndroidContext

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class CrashApologyScreenshotTest {

    @Test
    fun crash_apology_screen_arabic() = runAndroidComposeUiTest<ComponentActivity> {
        initComposeResourcesAndroidContext(activity!!.applicationContext)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                CrashApologyScreen(
                    onReopenApp = {},
                    onCloseApp = {},
                    modifier = Modifier.width(411.dp),
                )
            }
        }
        waitForIdle()
        onNodeWithText("عذرًا، حدث خطأ غير متوقع", substring = true).assertIsDisplayed()
        onNodeWithText("إعادة فتح التطبيق", substring = true).assertIsDisplayed()
        saveShot(activity!!, "crash_apology_ar")
    }

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun saveShot(activity: ComponentActivity, name: String) {
        val decor = activity.window.decorView
        val bitmap = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).let { decor.draw(it) }
        val outDir = File(repoRoot(), "docs/screenshots/crash-apology")
        outDir.mkdirs()
        File(outDir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
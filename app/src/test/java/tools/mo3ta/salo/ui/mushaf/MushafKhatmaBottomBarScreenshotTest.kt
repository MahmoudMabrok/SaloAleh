package tools.mo3ta.salo.ui.mushaf

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.ui.quran.MUSHAF_KHATMA_BOTTOM_BAR_TAG
import tools.mo3ta.salo.ui.quran.MushafKhatmaBarActions
import tools.mo3ta.salo.ui.quran.MushafKhatmaReaderBottomBar
import tools.mo3ta.salo.ui.quran.mushafColors

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class MushafKhatmaBottomBarScreenshotTest {

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")!!)
        return if (File(dir, "settings.gradle.kts").exists()) dir else checkNotNull(dir.parentFile)
    }

    private fun outDir(): File = File(repoRoot(), "docs/screenshots/mushaf-khatma-bar").apply { mkdirs() }

    @Test
    fun khatmaBottomBar_aboveSimulatedNavBar() = runAndroidComposeUiTest<ComponentActivity> {
        runBlocking(Dispatchers.Default) { GlobalContext.get().get<MushafReaderPreferences>().pageCurl = false }
        val paper = mushafColors(darkPaper = false).paper
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(Modifier.width(411.dp).height(780.dp).background(paper)) {
                    Box(Modifier.weight(1f).fillMaxWidth().background(paper))
                    MushafKhatmaReaderBottomBar(
                        actions = MushafKhatmaBarActions(
                            lastPage = 269,
                            onContinueLast = {},
                            onLogPages = {},
                        ),
                        paperColor = paper,
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(Color(0xFF1A1A1A)),
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag(MUSHAF_KHATMA_BOTTOM_BAR_TAG).assertIsDisplayed()
        val view = activity!!.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        File(outDir(), "khatma-bottom-bar.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
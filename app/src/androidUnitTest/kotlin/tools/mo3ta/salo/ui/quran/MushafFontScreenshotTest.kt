package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.sherifshabans.mushaf.Ayah
import io.github.sherifshabans.mushaf.MushafColors
import io.github.sherifshabans.mushaf.MushafPage
import io.github.sherifshabans.mushaf.Quran
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.quran.MushafFrameSpacing
import tools.mo3ta.salo.data.quran.MushafPageNumberSize
import tools.mo3ta.salo.data.quran.MushafStyle
import tools.mo3ta.salo.data.quran.MushafTextSize
import tools.mo3ta.salo.ui.settings.SettingsScreen

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class MushafFontScreenshotTest {

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun capture(activity: ComponentActivity?, name: String) {
        val decor = activity?.window?.decorView ?: return
        val bitmap = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).let { decor.draw(it) }
        val outDir = File(repoRoot(), "docs/screenshots/mushaf-font")
        outDir.mkdirs()
        File(outDir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Composable
    private fun ClassicPageOne(textSize: MushafTextSize) {
        val maxFont = mushafMaxFontSize(textSize)
        val scale = mushafContentScale(textSize)
        val decoration = remember {
            mushafDecoration(
                MushafStyle.Classic,
                divisionMarks = false,
                MushafPageNumberSize.Default,
                MushafFrameSpacing.Default,
            )
        }
        val colors = MushafColors.Light
        val context = LocalContext.current
        val ayahs by produceState<List<Ayah>?>(null) {
            value = Quran.load(context).filter { it.page == 1 }
        }
        if (ayahs != null) {
            Box(
                Modifier
                    .testTag("mushaf_page_ready")
                    .size(411.dp, 830.dp)
                    .background(colors.paper),
            ) {
                MushafPage(
                    ayahs = ayahs!!,
                    modifier = Modifier
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .then(
                            if (scale != 1f) Modifier.graphicsLayer(scaleX = scale, scaleY = scale) else Modifier,
                        ),
                    colors = colors,
                    decoration = decoration,
                    maxFontSize = maxFont,
                )
            }
        }
    }

    @Test
    fun readerDefaultTextSize() = runAndroidComposeUiTest<ComponentActivity> {
        setContent { ClassicPageOne(MushafTextSize.Default) }
        waitUntil(timeoutMillis = 15_000) { onAllNodesWithTag("mushaf_page_ready").fetchSemanticsNodes().isNotEmpty() }
        waitForIdle()
        capture(activity, "reader-default")
    }

    @Test
    fun readerLargestTextSize() = runAndroidComposeUiTest<ComponentActivity> {
        setContent { ClassicPageOne(MushafTextSize.Larger) }
        waitUntil(timeoutMillis = 15_000) { onAllNodesWithTag("mushaf_page_ready").fetchSemanticsNodes().isNotEmpty() }
        waitForIdle()
        capture(activity, "reader-largest")
    }

    @Test
    fun settingsTextSizeControl() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(Modifier.fillMaxSize()) {
                        SettingsScreen(onBack = {}, showBackButton = false)
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithTag("settings_hub_mushaf").performClick()
        waitForIdle()
        onNodeWithTag("settings_mushaf_text_size").assertExists()
        capture(activity, "settings-text-size")
    }
}
package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.sherifshabans.mushaf.MushafColors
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
import tools.mo3ta.salo.data.quran.MushafLineSpacing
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

    private fun saveBitmap(bitmap: Bitmap, name: String) {
        val outDir = File(repoRoot(), "docs/screenshots/mushaf-font")
        outDir.mkdirs()
        File(outDir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun captureDecorCrop(activity: ComponentActivity?, widthDp: Float, heightDp: Float, name: String) {
        val decor = activity?.window?.decorView ?: return
        val density = decor.resources.displayMetrics.density
        val widthPx = (widthDp * density).toInt().coerceAtMost(decor.width)
        val heightPx = (heightDp * density).toInt().coerceAtMost(decor.height)
        val full = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        Canvas(full).let { decor.draw(it) }
        val cropped = Bitmap.createBitmap(full, 0, 0, widthPx, heightPx)
        check(cropped.height > cropped.width) { "expected portrait page, got ${cropped.width}x${cropped.height}" }
        saveBitmap(cropped, name)
    }

    private fun pageHeightDp(textSize: MushafTextSize, lineSpacing: MushafLineSpacing): Float =
        411f * MUSHAF_PAGE_ASPECT * textSize.layoutHeightFactor * lineSpacing.canvasHeightMultiplier

    @Composable
    private fun CapturePage(
        page: Int,
        textSize: MushafTextSize,
        lineSpacing: MushafLineSpacing,
    ) {
        val context = LocalContext.current
        val ayahs by produceState<List<io.github.sherifshabans.mushaf.Ayah>?>(null, page) {
            value = Quran.load(context).filter { it.page == page }
        }
        val decoration = mushafDecoration(
            MushafStyle.Classic,
            divisionMarks = false,
            MushafPageNumberSize.Default,
            MushafFrameSpacing.Default,
            textSize,
        )
        val pageHeight = pageHeightDp(textSize, lineSpacing).dp
        if (ayahs != null) {
            Box(
                Modifier
                    .testTag(MUSHAF_PAGE_CAPTURE_TAG)
                    .width(411.dp)
                    .height(pageHeight)
                    .background(MushafColors.Light.paper),
            ) {
                MushafReaderPageCanvas(
                    ayahs = ayahs!!,
                    colors = MushafColors.Light,
                    decoration = decoration,
                    maxFontSize = mushafMaxFontSize(textSize),
                    pageHeight = pageHeight,
                )
            }
        }
    }

    @Test
    fun readerDefaultTextSize() = runAndroidComposeUiTest<ComponentActivity> {
        val textSize = MushafTextSize.Default
        val lineSpacing = MushafLineSpacing.Compact
        setContent { CapturePage(1, textSize, lineSpacing) }
        waitUntil(timeoutMillis = 15_000) {
            onAllNodesWithTag(MUSHAF_PAGE_CAPTURE_TAG).fetchSemanticsNodes().isNotEmpty()
        }
        waitForIdle()
        captureDecorCrop(activity, 411f, pageHeightDp(textSize, lineSpacing), "reader-default")
    }

    @Test
    fun readerLargeTextSize() = runAndroidComposeUiTest<ComponentActivity> {
        val textSize = MushafTextSize.Large
        val lineSpacing = MushafLineSpacing.Compact
        setContent { CapturePage(1, textSize, lineSpacing) }
        waitUntil(timeoutMillis = 15_000) {
            onAllNodesWithTag(MUSHAF_PAGE_CAPTURE_TAG).fetchSemanticsNodes().isNotEmpty()
        }
        waitForIdle()
        captureDecorCrop(activity, 411f, pageHeightDp(textSize, lineSpacing), "reader-large")
    }

    @Test
    fun readerLargestTextSize() = runAndroidComposeUiTest<ComponentActivity> {
        val textSize = MushafTextSize.Larger
        val lineSpacing = MushafLineSpacing.Compact
        setContent { CapturePage(1, textSize, lineSpacing) }
        waitUntil(timeoutMillis = 15_000) {
            onAllNodesWithTag(MUSHAF_PAGE_CAPTURE_TAG).fetchSemanticsNodes().isNotEmpty()
        }
        waitForIdle()
        captureDecorCrop(activity, 411f, pageHeightDp(textSize, lineSpacing), "reader-largest")
    }

    private fun captureMushafPage(
        page: Int,
        textSize: MushafTextSize,
        lineSpacing: MushafLineSpacing,
        outputName: String,
    ) = runAndroidComposeUiTest<ComponentActivity> {
        setContent { CapturePage(page, textSize, lineSpacing) }
        waitUntil(timeoutMillis = 15_000) {
            onAllNodesWithTag(MUSHAF_PAGE_CAPTURE_TAG).fetchSemanticsNodes().isNotEmpty()
        }
        waitForIdle()
        captureDecorCrop(activity, 411f, pageHeightDp(textSize, lineSpacing), outputName)
    }

    @Test fun page5BeforeDefaultSpacing() =
        captureMushafPage(5, MushafTextSize.Default, MushafLineSpacing.Normal, "page-5-before")

    @Test fun page5AfterDefaultSpacing() =
        captureMushafPage(5, MushafTextSize.Default, MushafLineSpacing.Compact, "page-5-after")

    @Test fun page11BeforeDefaultSpacing() =
        captureMushafPage(11, MushafTextSize.Default, MushafLineSpacing.Normal, "page-11-before")

    @Test fun page11AfterDefaultSpacing() =
        captureMushafPage(11, MushafTextSize.Default, MushafLineSpacing.Compact, "page-11-after")

    @Test fun page5LargestText() =
        captureMushafPage(5, MushafTextSize.Larger, MushafLineSpacing.Compact, "page-5-largest")

    @Test fun page11LargestText() =
        captureMushafPage(11, MushafTextSize.Larger, MushafLineSpacing.Compact, "page-11-largest")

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
        onNodeWithTag("settings_mushaf_line_spacing").assertExists()
        val decor = activity?.window?.decorView ?: return@runAndroidComposeUiTest
        val bitmap = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).let { decor.draw(it) }
        saveBitmap(bitmap, "settings-text-size")
    }
}
package tools.mo3ta.salo.ui.mushaf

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
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runAndroidComposeUiTest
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
import tools.mo3ta.salo.data.quran.MushafLineSpacing
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.data.quran.MushafTextSize
import tools.mo3ta.salo.ui.quran.MUSHAF_PAGE_SCROLL_TAG
import tools.mo3ta.salo.ui.quran.MushafReaderBody
import tools.mo3ta.salo.ui.quran.MushafReaderScrollRequest

/**
 * Captures the pinned top-center settings control at default and large font sizes.
 * Output: docs/screenshots/mushaf-settings-placement/ (copied to screenshots branch for PRs).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class MushafReaderSettingsPlacementScreenshotTest {

    /** Page 50 — سورة آل عمران, الجزء ٤ in the framed header. */
    private val samplePage = 50

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun outDir(): File =
        File(repoRoot(), "docs/screenshots/mushaf-settings-placement").apply { mkdirs() }

    private fun AndroidComposeUiTest<ComponentActivity>.captureDecor(name: String) {
        val file = File(outDir(), "$name.png")
        val bitmap = renderDecorBitmap()
        bitmap.assertNotMostlyBlank()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun AndroidComposeUiTest<ComponentActivity>.renderDecorBitmap(): Bitmap {
        val view = activity!!.window.decorView
        val full = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(full))
        return full
    }

    private fun Bitmap.assertNotMostlyBlank() {
        val sample = IntArray(width * height)
        getPixels(sample, 0, width, 0, 0, width, height)
        val distinct = sample.map { it and 0x00FFFFFF }.toSet().size
        check(distinct > 20) { "capture looks blank ($distinct colors)" }
    }

    private fun AndroidComposeUiTest<ComponentActivity>.waitForMushafPainted() {
        for (attempt in 0 until 40) {
            mainClock.advanceTimeBy(500)
            waitForIdle()
            try {
                renderDecorBitmap().assertNotMostlyBlank()
                return
            } catch (_: IllegalStateException) {
                if (attempt == 39) throw AssertionError("mushaf did not paint")
            }
        }
    }

    private fun AndroidComposeUiTest<ComponentActivity>.mountReader(
        textSize: MushafTextSize,
        lineSpacing: MushafLineSpacing,
    ) {
        val prefs = GlobalContext.get().get<MushafReaderPreferences>()
        MushafReaderScrollRequest.pendingFraction.value = null
        runBlocking(Dispatchers.Default) {
            prefs.pageCurl = false
            prefs.divisionMarks = true
        }
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .height(780.dp)
                        .background(Color.White),
                ) {
                    MushafReaderBody(
                        startPage = samplePage,
                        showSettingsChrome = true,
                        textSize = textSize,
                        lineSpacing = lineSpacing,
                        pagerBeyondViewport = 0,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        waitForMushafPainted()
        onNodeWithContentDescription("إعدادات المصحف").assertIsDisplayed()
    }

    private fun AndroidComposeUiTest<ComponentActivity>.scrollPageToFraction(fraction: Float) {
        MushafReaderScrollRequest.pendingFraction.value = fraction.coerceIn(0f, 1f)
        for (attempt in 0 until 40) {
            mainClock.advanceTimeBy(100)
            waitForIdle()
            if (MushafReaderScrollRequest.pendingFraction.value == null) return
        }
        error("fitted page did not scroll to fraction $fraction")
    }

    @Test
    fun reader_settingsPinned_defaultFontSize() = runAndroidComposeUiTest<ComponentActivity> {
        mountReader(MushafTextSize.Default, MushafLineSpacing.Compact)
        onNodeWithTag(MUSHAF_PAGE_SCROLL_TAG).assertDoesNotExist()
        captureDecor("reader-settings-default")
    }

    @Test
    fun reader_settingsPinned_largeFont_scrolledMiddle() = runAndroidComposeUiTest<ComponentActivity> {
        mountReader(MushafTextSize.Large, MushafLineSpacing.Normal)
        onNodeWithTag(MUSHAF_PAGE_SCROLL_TAG).assertExists()
        scrollPageToFraction(0.5f)
        captureDecor("reader-settings-large-scroll-middle")
    }

    @Test
    fun reader_settingsPinned_largeFont_scrolledBottom() = runAndroidComposeUiTest<ComponentActivity> {
        mountReader(MushafTextSize.Large, MushafLineSpacing.Normal)
        scrollPageToFraction(1f)
        captureDecor("reader-settings-large-scroll-bottom")
    }
}
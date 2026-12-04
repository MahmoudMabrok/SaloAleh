package tools.mo3ta.salo.ui.ramadanprep

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.presentation.RamadanPrepUiState
import tools.mo3ta.salo.ramadanprep.RamadanPrepManifest
import tools.mo3ta.salo.ramadanprep.RamadanPrepSection
import tools.mo3ta.salo.ramadanprep.RamadanPrepVideo
import tools.mo3ta.salo.ramadanprep.parseRamadanPrepManifest

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class RamadanPrepScreenshotTest {

    private val sampleManifest: RamadanPrepManifest by lazy {
        parseRamadanPrepManifest(
            """
            {
              "version": 1,
              "updatedAt": "2026-12-04",
              "sections": [
                { "id": "spiritual_prep", "title": "استعداد روحي", "order": 1 }
              ],
              "videos": [
                {
                  "id": "v1",
                  "title": "محاضرة تجريبية في الاستعداد لرمضان بعنوان طويل للتحقق من القص",
                  "speaker": "الشيخ فلان",
                  "durationSec": 754,
                  "youtubeId": null,
                  "url": "https://example.com/video",
                  "thumbnailUrl": null,
                  "sectionId": "spiritual_prep",
                  "order": 1
                }
              ]
            }
            """.trimIndent(),
        )
    }

    @Test
    fun listShowsArabicWithoutClipping() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp)) {
                    RamadanPrepScreenContent(
                        state = RamadanPrepUiState(
                            loading = false,
                            manifest = sampleManifest,
                            watchedIds = setOf("v1"),
                            offlineNotice = true,
                        ),
                        onBack = {},
                        onRetry = {},
                        onVideoClick = {},
                    )
                }
            }
        }
        onNodeWithText("الاستعداد لرمضان").assertIsDisplayed()
        onNodeWithText("استعداد روحي").assertIsDisplayed()
        onNodeWithText("تم").assertIsDisplayed()
        val titleBounds = onNodeWithText("الاستعداد لرمضان").getUnclippedBoundsInRoot()
        assertTrue(titleBounds.right > titleBounds.left)
        val longTitleBounds = onNodeWithText(
            "محاضرة تجريبية في الاستعداد لرمضان بعنوان طويل للتحقق من القص",
            substring = true,
        ).getUnclippedBoundsInRoot()
        assertTrue(longTitleBounds.right > longTitleBounds.left)
        activity!!.capturePng("list")
    }

    @Test
    fun emptyManifestState() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp)) {
                    RamadanPrepScreenContent(
                        state = RamadanPrepUiState(
                            loading = false,
                            manifest = RamadanPrepManifest(version = 1, updatedAt = "", sections = emptyList()),
                            empty = true,
                        ),
                        onBack = {},
                        onRetry = {},
                        onVideoClick = {},
                    )
                }
            }
        }
        onNodeWithTag("ramadan_prep_empty").assertIsDisplayed()
        onNodeWithText("لا محتوى بعد").assertIsDisplayed()
        activity!!.capturePng("empty")
    }

    @Test
    fun offlineErrorState() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp)) {
                    RamadanPrepScreenContent(
                        state = RamadanPrepUiState(
                            loading = false,
                            loadFailed = true,
                        ),
                        onBack = {},
                        onRetry = {},
                        onVideoClick = {},
                    )
                }
            }
        }
        onNodeWithTag("ramadan_prep_error").assertIsDisplayed()
        onNodeWithText("تعذّر تحميل القائمة").assertIsDisplayed()
        val errBounds = onNodeWithText("تعذّر تحميل القائمة").getUnclippedBoundsInRoot()
        assertTrue(errBounds.bottom > errBounds.top)
        activity!!.capturePng("offline-error")
    }

    private fun ComponentActivity.capturePng(name: String) {
        val view = window.decorView
        assertTrue(view.width > 0)
        assertTrue(view.height > 0)
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = repoScreenshot(name)
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(out.exists())
        assertTrue(out.length() > 5_000)
    }

    private fun repoScreenshot(name: String): File {
        val repoRoot = File(System.getProperty("user.dir")!!).parentFile!!
        return File(repoRoot, "docs/screenshots/ramadan/prep/$name.png").apply {
            parentFile?.mkdirs()
        }
    }
}
package tools.mo3ta.salo.ui.ramadanprep

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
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
import tools.mo3ta.salo.ramadanprep.parseRamadanPrepManifest

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class RamadanPrepScreenshotTest {

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private val seededManifest by lazy {
        val json = File(repoRoot(), "ramadan/prep-videos.json").readText()
        parseRamadanPrepManifest(json)
    }

    @Test
    fun listShowsArabicWithoutClipping() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .height(1400.dp),
                ) {
                    RamadanPrepScreenContent(
                        state = RamadanPrepUiState(
                            loading = false,
                            manifest = seededManifest,
                            watchedIds = setOf("amjad_samir_1"),
                            offlineNotice = true,
                        ),
                        onBack = {},
                        onRetry = {},
                        onItemClick = {},
                    )
                }
            }
        }
        onNodeWithText("الاستعداد لرمضان").assertIsDisplayed()
        onNodeWithText("سلسلة أمجد سمير").assertIsDisplayed()
        val seriesBounds = onNodeWithText("سلسلة محمد خيري").getUnclippedBoundsInRoot()
        assertTrue(seriesBounds.right > seriesBounds.left)
        activity!!.capturePng("prep", "list")
    }

    @Test
    fun series_allCollapsed() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .height(1400.dp),
                ) {
                    RamadanPrepScreenContent(
                        state = RamadanPrepUiState(loading = false, manifest = seededManifest),
                        onBack = {},
                        onRetry = {},
                        onItemClick = {},
                    )
                }
            }
        }
        onNodeWithText("سلسلة أمجد سمير").assertIsDisplayed()
        onNodeWithText("سلسلة عبد الرزاق البدر").assertIsDisplayed()
        activity!!.capturePng("series", "all-collapsed")
    }

    @Test
    fun series_oneExpanded() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .height(1400.dp),
                ) {
                    RamadanPrepScreenContent(
                        state = RamadanPrepUiState(loading = false, manifest = seededManifest),
                        onBack = {},
                        onRetry = {},
                        onItemClick = {},
                        initialExpandedSeriesIds = setOf("amjad_samir"),
                    )
                }
            }
        }
        onNodeWithText("سلسلة الاستعداد لرمضان ١٤٤٧ هـ").assertIsDisplayed()
        onNodeWithText("دورة الاستعداد لرمضان").assertIsDisplayed()
        activity!!.capturePng("series", "one-expanded")
    }

    private val itemTypesFixture by lazy {
        parseRamadanPrepManifest(
            """
            {
              "version": 2,
              "series": [{
                "id": "types_demo",
                "title": "سلسلة عرض الأنواع",
                "speaker": "للاختبار",
                "order": 1,
                "items": [
                  { "id": "t1", "title": "مورد سلسلة", "type": "series", "url": "https://example.com/s", "order": 1 },
                  { "id": "t2", "title": "مورد دورة", "type": "course", "url": "https://example.com/c", "order": 2 },
                  { "id": "t3", "title": "مورد قائمة", "type": "playlist", "url": "https://example.com/p", "order": 3, "lessonCount": 4 },
                  { "id": "t4", "title": "مورد فيديو", "type": "video", "url": "https://youtu.be/abc123def45", "order": 4, "durationMinutes": 12 },
                  { "id": "t5", "title": "مورد صفحة", "type": "webpage", "url": "https://example.com/w", "order": 5 }
                ]
              }]
            }
            """.trimIndent(),
        )
    }

    @Test
    fun series_itemTypesVisible() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .height(900.dp),
                ) {
                    RamadanPrepScreenContent(
                        state = RamadanPrepUiState(loading = false, manifest = itemTypesFixture),
                        onBack = {},
                        onRetry = {},
                        onItemClick = {},
                        initialExpandedSeriesIds = setOf("types_demo"),
                    )
                }
            }
        }
        onNodeWithText("مورد سلسلة").assertIsDisplayed()
        onNodeWithText("مورد دورة").assertIsDisplayed()
        onNodeWithText("مورد قائمة").assertIsDisplayed()
        onNodeWithText("مورد فيديو").assertIsDisplayed()
        onNodeWithText("مورد صفحة").assertIsDisplayed()
        activity!!.capturePng("series", "item-types")
    }

    @Test
    fun emptyManifestState() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp)) {
                    RamadanPrepScreenContent(
                        state = RamadanPrepUiState(
                            loading = false,
                            empty = true,
                        ),
                        onBack = {},
                        onRetry = {},
                        onItemClick = {},
                    )
                }
            }
        }
        onNodeWithTag("ramadan_prep_empty").assertIsDisplayed()
        onNodeWithText("لا محتوى بعد").assertIsDisplayed()
        activity!!.capturePng("prep", "empty")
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
                        onItemClick = {},
                    )
                }
            }
        }
        onNodeWithTag("ramadan_prep_error").assertIsDisplayed()
        onNodeWithText("تعذّر تحميل القائمة").assertIsDisplayed()
        val errBounds = onNodeWithText("تعذّر تحميل القائمة").getUnclippedBoundsInRoot()
        assertTrue(errBounds.bottom > errBounds.top)
        activity!!.capturePng("prep", "offline-error")
    }

    private fun ComponentActivity.capturePng(folder: String, name: String) {
        val view = window.decorView
        assertTrue(view.width > 0)
        assertTrue(view.height > 0)
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = repoScreenshot(folder, name)
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(out.exists())
        assertTrue(out.length() > 5_000)
    }

    private fun repoScreenshot(folder: String, name: String): File =
        File(repoRoot(), "docs/screenshots/ramadan/$folder/$name.png").apply {
            parentFile?.mkdirs()
        }
}
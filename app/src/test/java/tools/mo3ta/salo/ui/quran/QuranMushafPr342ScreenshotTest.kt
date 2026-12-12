package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.AndroidComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sherifshabans.mushaf.rememberMushafPagerState
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.stringResource
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinContext
import org.koin.core.context.GlobalContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.data.quran.MushafStyle
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.quran_back_cd
import tools.mo3ta.salo.generated.resources.quran_rank_unranked

/**
 * PR #342 assets → [docs/screenshots/pr-342/] (copied to `screenshots` branch for raw URLs).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h820dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class QuranMushafPr342ScreenshotTest {

    private fun repoRoot(): File {
        val dir = File(System.getProperty("user.dir")!!)
        return if (File(dir, "settings.gradle.kts").exists()) dir else checkNotNull(dir.parentFile)
    }

    private fun outDir(): File = File(repoRoot(), "docs/screenshots/pr-342").apply { mkdirs() }

    private fun AndroidComposeUiTest<ComponentActivity>.captureDecor(name: String) {
        val file = File(outDir(), name)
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
        for (attempt in 0 until 50) {
            mainClock.advanceTimeBy(400)
            waitForIdle()
            try {
                renderDecorBitmap().assertNotMostlyBlank()
                return
            } catch (_: IllegalStateException) {
                if (attempt == 49) throw AssertionError("mushaf did not paint")
            }
        }
    }

    @Test
    fun quranChallengeScreen_mushafSettingsVisible() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        Modifier
                            .width(411.dp)
                            .fillMaxHeight()
                            .background(QuranColors.Cream),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .height(56.dp)
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = {}) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(Res.string.quran_back_cd),
                                    tint = QuranColors.Ink,
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MushafChallengeSettingsIcon()
                                Surface(
                                    onClick = {},
                                    shape = CircleShape,
                                    color = QuranColors.Card,
                                    border = BorderStroke(1.dp, QuranColors.Stroke),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.quran_rank_unranked),
                                        color = QuranColors.Muted,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                        MushafChallengeSettingsRow(
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .fillMaxWidth(),
                        )
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithTag("quran_challenge_mushaf_settings").assertIsDisplayed()
        onNodeWithTag("quran_challenge_mushaf_settings_row").assertIsDisplayed()
        captureDecor("quran-challenge-screen.png")
    }

    @Test
    fun khatmaReader_darkTheme_pageFrameAndBottomBar() = runAndroidComposeUiTest<ComponentActivity> {
        val samplePage = 269
        runBlocking(Dispatchers.Default) {
            val prefs = GlobalContext.get().get<MushafReaderPreferences>()
            prefs.pageCurl = false
            prefs.darkPaper = true
            prefs.style = MushafStyle.Madinah
            prefs.divisionMarks = true
            prefs.twoPageSpread = false
        }
        val colors = mushafColors(darkPaper = true)
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        Modifier
                            .width(411.dp)
                            .height(820.dp)
                            .background(colors.paper),
                    ) {
                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .statusBarsPadding(),
                        ) {
                            val state = rememberMushafPagerState(initialPage = samplePage)
                            Box(Modifier.weight(1f).fillMaxWidth()) {
                                MushafReaderBody(
                                    startPage = samplePage,
                                    state = state,
                                    pagePaddingBottom = 10.dp,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            MushafKhatmaReaderBottomBar(
                                actions = MushafKhatmaBarActions(
                                    lastPage = samplePage,
                                    onContinueLast = {},
                                    onLogPages = {},
                                ),
                                paperColor = colors.paper,
                            )
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .background(Color(0xFF1A1A1A)),
                        )
                    }
                }
            }
        }
        waitForMushafPainted()
        onNodeWithTag(MUSHAF_KHATMA_BOTTOM_BAR_TAG).assertIsDisplayed()
        assert(onAllNodesWithContentDescription("إعدادات المصحف").fetchSemanticsNodes().isEmpty())
        captureDecor("quran-reader-bottom-bar.png")
    }
}
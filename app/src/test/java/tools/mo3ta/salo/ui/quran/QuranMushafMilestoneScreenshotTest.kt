package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.AndroidComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.sherifshabans.mushaf.rememberMushafPagerState
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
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
import tools.mo3ta.salo.domain.MushafPageCreditFeedback

/**
 * Dark Mushaf + per-page credit toast (normal «أحسنت» vs daily milestones).
 * Outputs → [docs/screenshots/mushaf-milestones/] for `pr-media` upload.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h520dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class QuranMushafMilestoneScreenshotTest {

    private fun repoRoot(): File {
        val dir = File(System.getProperty("user.dir")!!)
        return if (File(dir, "settings.gradle.kts").exists()) dir else checkNotNull(dir.parentFile)
    }

    private fun outDir(): File = File(repoRoot(), "docs/screenshots/mushaf-milestones").apply { mkdirs() }

    private fun AndroidComposeUiTest<ComponentActivity>.captureCroppedBottom(name: String, cropHeightPx: Int) {
        val view = checkNotNull(activity).window.decorView
        val full = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(full))
        val top = (full.height - cropHeightPx).coerceAtLeast(0)
        val cropped = Bitmap.createBitmap(full, 0, top, full.width, full.height - top)
        File(outDir(), name).outputStream().use {
            cropped.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private fun AndroidComposeUiTest<ComponentActivity>.waitForMushafPainted() {
        for (attempt in 0 until 30) {
            mainClock.advanceTimeBy(400)
            waitForIdle()
            if (attempt > 4) return
        }
    }

    private fun runToastShot(
        fileName: String,
        feedback: MushafPageCreditFeedback,
        assertText: String,
    ) = runAndroidComposeUiTest<ComponentActivity> {
        val samplePage = 42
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
                    Box(
                        Modifier
                            .width(411.dp)
                            .height(520.dp)
                            .background(colors.paper),
                    ) {
                        val state = rememberMushafPagerState(initialPage = samplePage)
                        MushafReaderBody(
                            startPage = samplePage,
                            state = state,
                            fillViewport = true,
                            modifier = Modifier.fillMaxSize(),
                        )
                        MushafPageCreditToast(
                            feedback = feedback,
                            visible = true,
                            darkPaper = true,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 20.dp),
                        )
                    }
                }
            }
        }
        mainClock.advanceTimeBy(600)
        waitForMushafPainted()
        waitForIdle()
        onNodeWithTag(MUSHAF_PAGE_CREDIT_TOAST_TAG).assertIsDisplayed()
        onNodeWithText(assertText, substring = false).assertIsDisplayed()
        captureCroppedBottom(fileName, cropHeightPx = 280)
    }

    @Test
    fun mushafPageCredit_wellDone_dark() = runToastShot(
        fileName = "mushaf-page-credit-welldone-dark.png",
        feedback = MushafPageCreditFeedback.WellDone,
        assertText = "أحسنت",
    )

    @Test
    fun mushafPageCredit_milestoneFive_dark() = runToastShot(
        fileName = "mushaf-page-credit-milestone-5-dark.png",
        feedback = MushafPageCreditFeedback.DailyMilestone(5),
        assertText = "أحسنت! ٥ صفحات اليوم",
    )

    @Test
    fun mushafPageCredit_milestoneTwenty_dark() = runToastShot(
        fileName = "mushaf-page-credit-milestone-20-dark.png",
        feedback = MushafPageCreditFeedback.DailyMilestone(20),
        assertText = "أحسنت! ٢٠ صفحة اليوم",
    )
}
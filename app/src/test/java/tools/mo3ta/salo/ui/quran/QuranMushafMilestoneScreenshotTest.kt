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
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinContext
import org.koin.core.context.GlobalContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.domain.MushafPageCreditFeedback

/**
 * Dark Mushaf + per-page credit toast. PNGs go to [build/pr-media-380/] for upload to `pr-media` only.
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

    private fun outDir(): File = File(repoRoot(), "build/pr-media-380").apply { mkdirs() }

    private fun AndroidComposeUiTest<ComponentActivity>.captureDecor(name: String) {
        val view = checkNotNull(activity).window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        File(outDir(), name).outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private fun AndroidComposeUiTest<ComponentActivity>.settleToastAnimation() {
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
    }

    private fun runToastShot(
        fileName: String,
        feedback: MushafPageCreditFeedback,
        assertText: String,
        widthDp: Int = 411,
    ) = runAndroidComposeUiTest<ComponentActivity> {
        runBlocking(Dispatchers.Default) {
            val prefs = GlobalContext.get().get<MushafReaderPreferences>()
            prefs.darkPaper = true
        }
        val colors = mushafColors(darkPaper = true)
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(
                        Modifier
                            .width(widthDp.dp)
                            .height(200.dp)
                            .background(colors.paper),
                        contentAlignment = Alignment.Center,
                    ) {
                        MushafPageCreditToast(
                            feedback = feedback,
                            visible = true,
                            darkPaper = true,
                        )
                    }
                }
            }
        }
        settleToastAnimation()
        assertEquals(1, onAllNodesWithTag(MUSHAF_PAGE_CREDIT_TOAST_TAG).fetchSemanticsNodes().size)
        onNodeWithTag(MUSHAF_PAGE_CREDIT_TOAST_TAG).assertIsDisplayed()
        onNodeWithText(assertText, substring = false).assertIsDisplayed()
        captureDecor(fileName)
    }

    @Test
    fun mushafPageCredit_letters_dark() = runToastShot(
        fileName = "mushaf-page-credit-letters-dark.png",
        feedback = MushafPageCreditFeedback.PageLetters(pageLetters = 139, todayLetters = 139),
        assertText = "أحسنت، ١٣٩ حرفًا، واليوم ١٣٩ حرفًا",
        widthDp = 411,
    )

    @Test
    fun mushafPageCredit_milestoneFive_dark() = runToastShot(
        fileName = "mushaf-page-credit-milestone-5-dark.png",
        feedback = MushafPageCreditFeedback.DailyMilestone(5),
        assertText = "أحسنت! ٥ صفحات، بداية مباركة",
    )

    @Test
    fun mushafPageCredit_milestoneTwenty_dark() = runToastShot(
        fileName = "mushaf-page-credit-milestone-20-dark.png",
        feedback = MushafPageCreditFeedback.DailyMilestone(20),
        assertText = "٢٠ صفحة! جزء كامل تقريبًا 🌟",
        widthDp = 360,
    )
}
package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class KhatmaPresetsScreenshotTest {

    private val today = LocalDate(2026, 12, 4)
    private val emptyPhase2 = KhatmaPhase2Ui()

    @Test
    fun goalSheet_presetsAndHadithCard() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    KhatmaGoalSheetContent(
                        phase2 = emptyPhase2,
                        readCount = 0,
                        newUniquePagesToday = 0,
                        today = today,
                        onSave = { _, _, _, _, _ -> },
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("٣ أيام").assertIsDisplayed()
        onNodeWithText("٧ أيام").assertIsDisplayed()
        onNodeWithText("٣٠ يوم").assertIsDisplayed()
        onNodeWithText("توجيه في ختمة القرآن").assertIsDisplayed()
        onNodeWithText("اقْرَأِ القُرْآنَ فِي شَهْرٍ", substring = true).assertIsDisplayed()
        activity!!.capturePng("presets")
    }

    @Test
    fun goalSheet_longPlanHint() = runAndroidComposeUiTest<ComponentActivity> {
        val longGoal = LocalDate.fromEpochDays(today.toEpochDays() + 44)
        val phase2 = KhatmaPhase2Ui(
            goalDate = longGoal,
            dailyWirdTarget = (KHATMA_PAGE_COUNT + 44) / 45,
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    KhatmaGoalSheetContent(
                        phase2 = phase2,
                        readCount = 0,
                        newUniquePagesToday = 0,
                        today = today,
                        onSave = { _, _, _, _, _ -> },
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("الخطة أطول من شهر", substring = true).assertIsDisplayed()
        onNodeWithText("٣٠ يوم").assertIsDisplayed()
        activity!!.capturePng("long-plan-hint")
    }

    private fun ComponentActivity.capturePng(name: String) {
        val view = window.decorView
        assertTrue(view.width > 0)
        assertTrue(view.height > 0)
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = repoScreenshot(name)
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue("Screenshot missing: ${out.absolutePath}", out.exists())
        assertTrue("Screenshot too small: ${out.absolutePath}", out.length() > 5_000)
    }

    private fun repoScreenshot(name: String): File {
        val repoRoot = File(System.getProperty("user.dir")!!).parentFile!!
        return File(repoRoot, "docs/screenshots/khatma-presets/$name.png").apply {
            parentFile?.mkdirs()
        }
    }
}
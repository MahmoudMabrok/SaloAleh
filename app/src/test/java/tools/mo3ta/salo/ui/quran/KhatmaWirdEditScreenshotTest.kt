package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import tools.mo3ta.salo.domain.KhatmaFinishForecast
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui
import tools.mo3ta.salo.presentation.KhatmaUi

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class KhatmaWirdEditScreenshotTest {

    private val today = LocalDate(2026, 12, 4)
    private val goal = LocalDate(2026, 12, 14)

    private val phase2 = KhatmaPhase2Ui(
        goalDate = goal,
        dailyWirdTarget = 46,
        newUniquePagesToday = 10,
        wirdProgress = 10f / 46f,
        wirdDone = false,
        forecast = KhatmaFinishForecast(
            averagePagesPerDay = 8.0,
            projectedFinishDate = LocalDate(2027, 1, 10),
            onTrack = false,
        ),
        reminderEnabled = true,
        reminderHour = 20,
        reminderMinute = 30,
    )

    private val khatma = KhatmaUi(
        number = 1,
        start = LocalDate(2026, 11, 1),
        readCount = 100,
        remaining = 504,
        todayNewForKhatma = 10,
        phase2 = phase2,
    )

    @Test
    fun editSheet_renders() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaWirdEditSheetContent(
                        phase2 = phase2,
                        readCount = khatma.readCount,
                        newUniquePagesToday = khatma.todayNewForKhatma,
                        today = today,
                        onSave = { _, _, _, _, _ -> },
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("تعديل الورد اليومي").assertIsDisplayed()
        onNodeWithText("صفحات الورد في اليوم", substring = true).assertIsDisplayed()
        activity!!.capturePng("wird-edit")
    }

    @Test
    fun cardAfterWirdEdit_renders() = runAndroidComposeUiTest<ComponentActivity> {
        val editedPhase2 = phase2.copy(
            dailyWirdTarget = 20,
            wirdProgress = 10f / 20f,
            goalDate = LocalDate(2026, 12, 29),
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaPhase2Section(
                        phase2 = editedPhase2,
                        isComplete = false,
                        onOpenGoalSheet = {},
                        onOpenWirdEdit = {},
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("ورد اليوم: 20", substring = true).assertIsDisplayed()
        activity!!.capturePng("wird-edit-card")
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
        return File(repoRoot, "docs/screenshots/khatma/$name.png").apply {
            parentFile?.mkdirs()
        }
    }
}
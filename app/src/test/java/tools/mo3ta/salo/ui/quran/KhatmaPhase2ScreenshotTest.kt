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
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.onNodeWithTag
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
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1200dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class KhatmaPhase2ScreenshotTest {

    private val today = LocalDate(2026, 12, 4)
    private val goal = LocalDate(2026, 12, 20)

    private val sampleKhatma = KhatmaUi(
        number = 1,
        start = LocalDate(2026, 11, 1),
        days = 34,
        readCount = 120,
        remaining = 484,
        percent = 19,
        lastPage = 120,
        juz = 7,
        hizb = 1,
        surahName = "الأعراف",
        firstUnread = 121,
        phase2 = KhatmaPhase2Ui(
            goalDate = goal,
            dailyWirdTarget = 32,
            newUniquePagesToday = 10,
            wirdProgress = 10f / 32f,
            wirdDone = false,
            forecast = KhatmaFinishForecast(
                averagePagesPerDay = 8.5,
                projectedFinishDate = LocalDate(2027, 1, 15),
                onTrack = false,
            ),
            reminderEnabled = true,
            reminderHour = 20,
            reminderMinute = 0,
        ),
    )

    @Test
    fun cardWithGoalAndForecast() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaHomeCard(
                        khatma = sampleKhatma,
                        mushafReady = true,
                        onReadFromPosition = {},
                        onContinueLast = {},
                        onLog = {},
                        onOpenMap = {},
                        onOpenHistory = {},
                        onStartNext = {},
                        logVisible = true,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("اقرأ من موضع").assertIsDisplayed()
        onNodeWithText("سجّل صفحات", substring = true).assertIsDisplayed()
        val track = onNodeWithTag(KhatmaWirdProgressBarTrackTag).getUnclippedBoundsInRoot()
        val fill = onNodeWithTag(KhatmaWirdProgressBarFillTag).getUnclippedBoundsInRoot()
        val trackMid = (track.left + track.right) / 2
        assertTrue(
            "Wird fill should anchor on the physical right (RTL start)",
            fill.right >= track.right - 2.dp && fill.left > trackMid,
        )
        activity!!.capturePng("phase2-card-goal-forecast")
    }

    @Test
    fun cardWirdDoneOnTrack() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaHomeCard(
                        khatma = sampleKhatma.copy(
                            phase2 = sampleKhatma.phase2.copy(
                                newUniquePagesToday = 32,
                                wirdProgress = 1f,
                                wirdDone = true,
                                forecast = KhatmaFinishForecast(
                                    averagePagesPerDay = 12.0,
                                    projectedFinishDate = LocalDate(2026, 12, 18),
                                    onTrack = true,
                                ),
                            ),
                        ),
                        mushafReady = true,
                        onReadFromPosition = {},
                        onContinueLast = {},
                        onLog = {},
                        onOpenMap = {},
                        onOpenHistory = {},
                        onStartNext = {},
                        logVisible = true,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("أكملت ورد اليوم", substring = true).assertIsDisplayed()
        onNodeWithText("على المسار", substring = true).assertIsDisplayed()
        activity!!.capturePng("phase2-card-wird-done-on-track")
    }

    @Test
    fun cardNoGoal() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaHomeCard(
                        khatma = sampleKhatma.copy(
                            phase2 = KhatmaPhase2Ui(
                                forecast = KhatmaFinishForecast(
                                    averagePagesPerDay = 6.0,
                                    projectedFinishDate = LocalDate(2027, 2, 1),
                                    onTrack = null,
                                ),
                            ),
                        ),
                        mushafReady = true,
                        onReadFromPosition = {},
                        onContinueLast = {},
                        onLog = {},
                        onOpenMap = {},
                        onOpenHistory = {},
                        onStartNext = {},
                        logVisible = true,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("حدّد تاريخ إنهاء", substring = true).assertIsDisplayed()
        activity!!.capturePng("phase2-card-no-goal")
    }

    @Test
    fun goalSheet() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaGoalSheetContent(
                        phase2 = sampleKhatma.phase2,
                        today = today,
                        onSave = { _, _, _, _ -> },
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("هدف الختمة والتذكير").assertIsDisplayed()
        onNodeWithText("30 يومًا").assertIsDisplayed()
        onNodeWithText("تذكير ورد يومي").assertIsDisplayed()
        onNodeWithText("٨:٠٠ م").assertIsDisplayed()
        onNodeWithText("توقيت القاهرة", substring = true).assertIsDisplayed()
        activity!!.capturePng("phase2-goal-sheet")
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
        return File(repoRoot, "docs/screenshots/khatma/phase2/$name.png").apply {
            parentFile?.mkdirs()
        }
    }
}
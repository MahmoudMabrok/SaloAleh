package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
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
import tools.mo3ta.salo.domain.buildKhatmaDailyPagesLog
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui
import tools.mo3ta.salo.presentation.KhatmaUi
import tools.mo3ta.salo.ui.PrMediaScreenshotPaths

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class KhatmaDailyPagesLogScreenshotTest {

    private val today = LocalDate(2026, 12, 20)
    private val start = LocalDate(2026, 12, 1)

    private fun sampleLog() = buildKhatmaDailyPagesLog(
        dailyNewPages = mapOf(
            LocalDate(2026, 12, 18) to 8,
            LocalDate(2026, 12, 19) to 12,
            today to 5,
        ),
        today = today,
        khatmaStart = start,
        dailyGoal = 10,
    )

    private val sampleKhatma = KhatmaUi(
        number = 1,
        start = start,
        days = 20,
        readCount = 180,
        remaining = 424,
        percent = 29,
        lastPage = 180,
        juz = 10,
        hizb = 1,
        surahName = "الأعراف",
        firstUnread = 181,
        todayNewForKhatma = 5,
        pages = (1..180).toSet(),
        phase2 = KhatmaPhase2Ui(
            goalDate = LocalDate(2027, 1, 15),
            dailyWirdTarget = 10,
            newUniquePagesToday = 5,
            wirdProgress = 0.5f,
            wirdDone = false,
            forecast = KhatmaFinishForecast(
                averagePagesPerDay = 9.0,
                projectedFinishDate = LocalDate(2027, 1, 10),
                onTrack = true,
            ),
        ),
    ).let { it.copy(dailyPagesLog = sampleLog()) }

    @Test
    fun dailyPagesLog_withPulseAndEntries() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    Column {
                        KhatmaDailyPagesLogSection(log = sampleKhatma.dailyPagesLog)
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("سجل الصفحات المقروءة", substring = true).assertIsDisplayed()
        onNodeWithText("٥ صفحات", substring = true).assertIsDisplayed()
        onNodeWithTag(KhatmaDailyPagesPulseTag).assertIsDisplayed()
        activity!!.capturePng("khatma-daily-pages-log")
    }

    @Test
    fun dailyPagesLog_emptyState() = runAndroidComposeUiTest<ComponentActivity> {
        val empty = buildKhatmaDailyPagesLog(emptyMap(), today, start)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaDailyPagesLogSection(log = empty)
                }
            }
        }
        waitForIdle()
        onNodeWithText("لم تُسجَّل صفحات جديدة بعد", substring = true).assertIsDisplayed()
        activity!!.capturePng("khatma-daily-pages-log-empty")
    }

    @Test
    fun homeCard_includesDailyPagesLog() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    KhatmaHomeCard(
                        khatma = sampleKhatma,
                        mushafReady = true,
                        challengeTodayCount = 12,
                        onReadFromPosition = {},
                        onContinueLast = {},
                        onLog = {},
                        onOpenMap = {},
                        onOpenHistory = {},
                        onStartNext = {},
                        logVisible = true,
                        phase2Section = {
                            KhatmaPhase2Section(
                                phase2 = sampleKhatma.phase2,
                                isComplete = false,
                                onOpenGoalSheet = {},
                            )
                        },
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag(KhatmaDailyPagesLogSectionTag).assertIsDisplayed()
        activity!!.capturePng("khatma-card-with-daily-log")
    }

    private fun ComponentActivity.capturePng(name: String) {
        val view = window.decorView
        assertTrue(view.width > 0)
        assertTrue(view.height > 0)
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = PrMediaScreenshotPaths.outputDir(System.getenv("PR_MEDIA_PR") ?: "khatma-daily-log")
            .resolve("$name.png")
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue("Screenshot missing: ${out.absolutePath}", out.exists())
        assertTrue("Screenshot too small: ${out.absolutePath}", out.length() > 5_000)
    }
}
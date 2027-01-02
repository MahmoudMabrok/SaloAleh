package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import kotlin.math.roundToInt
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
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
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class KhatmaDailyPagesLogScreenshotTest {

    private val today = LocalDate(2026, 12, 22)
    private val start = LocalDate(2026, 12, 4)

    /** Mirrors a real log with visible gaps (missed days); today has pages. */
    private fun missedDaysLog() = buildKhatmaDailyPagesLog(
        dailyNewPages = mapOf(
            LocalDate(2026, 12, 4) to 11,
            LocalDate(2026, 12, 5) to 4,
            LocalDate(2026, 12, 8) to 6,
            LocalDate(2026, 12, 9) to 2,
            LocalDate(2026, 12, 10) to 1,
            LocalDate(2026, 12, 11) to 3,
            LocalDate(2026, 12, 14) to 7,
            LocalDate(2026, 12, 15) to 21,
            LocalDate(2026, 12, 16) to 6,
            LocalDate(2026, 12, 18) to 2,
            LocalDate(2026, 12, 19) to 1,
            LocalDate(2026, 12, 20) to 2,
            LocalDate(2026, 12, 21) to 2,
            today to 2,
        ),
        dailyPageNumbers = mapOf(
            LocalDate(2026, 12, 21) to setOf(175, 176),
            today to setOf(179, 180),
            LocalDate(2026, 12, 15) to setOf(150, 151, 152) + (160..170).toSet() + setOf(180, 190, 200),
        ),
        today = today,
        khatmaStart = start,
        dailyGoal = 10,
    )

    /** Streak through yesterday; today not read yet (banner + row highlight). */
    private fun todayNoReadingLog() = buildKhatmaDailyPagesLog(
        dailyNewPages = mapOf(
            LocalDate(2026, 12, 18) to 3,
            LocalDate(2026, 12, 19) to 4,
            LocalDate(2026, 12, 20) to 5,
            LocalDate(2026, 12, 21) to 6,
        ),
        today = today,
        khatmaStart = start,
        dailyGoal = 10,
    )

    /** Strong consecutive streak for the streak PR screenshot. */
    private fun streakLog() = buildKhatmaDailyPagesLog(
        dailyNewPages = buildMap {
            var d = LocalDate(2026, 12, 14)
            while (d <= today) {
                put(d, if (d == today) 12 else 8)
                d = LocalDate.fromEpochDays(d.toEpochDays() + 1)
            }
        },
        today = today,
        khatmaStart = start,
        dailyGoal = 10,
    )

    private val sampleKhatma = KhatmaUi(
        number = 1,
        start = start,
        days = 19,
        readCount = 180,
        remaining = 424,
        percent = 29,
        lastPage = 180,
        juz = 10,
        hizb = 1,
        surahName = "الأعراف",
        firstUnread = 181,
        todayNewForKhatma = 2,
        pages = (1..180).toSet(),
        phase2 = KhatmaPhase2Ui(
            goalDate = LocalDate(2027, 1, 15),
            dailyWirdTarget = 10,
            newUniquePagesToday = 2,
            wirdProgress = 0.2f,
            wirdDone = false,
            forecast = KhatmaFinishForecast(
                averagePagesPerDay = 9.0,
                projectedFinishDate = LocalDate(2027, 1, 10),
                onTrack = true,
            ),
        ),
    ).let { it.copy(dailyPagesLog = missedDaysLog()) }

    private fun sectionBackground(appearance: KhatmaDailyLogAppearance) =
        if (appearance == KhatmaDailyLogAppearance.Light) {
            QuranColors.Cream
        } else {
            Color(0xFF0F2A22)
        }

    private val dec15 = LocalDate(2026, 12, 15)
    private val missedDec13 = LocalDate(2026, 12, 13)

    @Test
    fun dailyPagesLog_pr_todaySelectedLight() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    Modifier
                        .width(411.dp)
                        .background(sectionBackground(KhatmaDailyLogAppearance.Light))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    KhatmaDailyPagesLogSection(
                        log = missedDaysLog(),
                        appearance = KhatmaDailyLogAppearance.Light,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag(KhatmaDailyPagesDetailTag).assertIsDisplayed()
        onNodeWithText("من ١٧٩", substring = true).assertIsDisplayed()
        activity!!.captureSectionPng("khatma-daily-log-today-light", this)
    }

    @Test
    fun dailyPagesLog_pr_todaySelectedDark() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    Modifier
                        .width(411.dp)
                        .background(sectionBackground(KhatmaDailyLogAppearance.Dark))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    KhatmaDailyPagesLogSection(
                        log = missedDaysLog(),
                        appearance = KhatmaDailyLogAppearance.Dark,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag(KhatmaDailyPagesDetailTag).assertIsDisplayed()
        activity!!.captureSectionPng("khatma-daily-log-today-dark", this)
    }

    @Test
    fun dailyPagesLog_pr_dec15SelectedLight() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    Modifier
                        .width(411.dp)
                        .background(sectionBackground(KhatmaDailyLogAppearance.Light))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    KhatmaDailyPagesLogSection(
                        log = missedDaysLog(),
                        appearance = KhatmaDailyLogAppearance.Light,
                        selectedDateForPreview = dec15,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("من ١٥٠ إلى ١٥٢", substring = true).assertIsDisplayed()
        onNodeWithText("صفحات ١٨٠", substring = true).assertIsDisplayed()
        activity!!.captureSectionPng("khatma-daily-log-dec15-light", this)
    }

    @Test
    fun dailyPagesLog_pr_dec15SelectedDark() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    Modifier
                        .width(411.dp)
                        .background(sectionBackground(KhatmaDailyLogAppearance.Dark))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    KhatmaDailyPagesLogSection(
                        log = missedDaysLog(),
                        appearance = KhatmaDailyLogAppearance.Dark,
                        selectedDateForPreview = dec15,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("من ١٥٠ إلى ١٥٢", substring = true).assertIsDisplayed()
        activity!!.captureSectionPng("khatma-daily-log-dec15-dark", this)
    }

    @Test
    fun dailyPagesLog_pr_missedDaySelectedLight() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    Modifier
                        .width(411.dp)
                        .background(sectionBackground(KhatmaDailyLogAppearance.Light))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    KhatmaDailyPagesLogSection(
                        log = missedDaysLog(),
                        appearance = KhatmaDailyLogAppearance.Light,
                        selectedDateForPreview = missedDec13,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag(KhatmaDailyPagesDetailTag).assertIsDisplayed()
        onNodeWithText("١٣ ديسمبر", substring = true).assertIsDisplayed()
        activity!!.captureSectionPng("khatma-daily-log-missed-light", this)
    }

    @Test
    fun dailyPagesLog_pr_missedDaySelectedDark() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    Modifier
                        .width(411.dp)
                        .background(sectionBackground(KhatmaDailyLogAppearance.Dark))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    KhatmaDailyPagesLogSection(
                        log = missedDaysLog(),
                        appearance = KhatmaDailyLogAppearance.Dark,
                        selectedDateForPreview = missedDec13,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag(KhatmaDailyPagesDetailTag).assertIsDisplayed()
        onNodeWithText("١٣ ديسمبر", substring = true).assertIsDisplayed()
        activity!!.captureSectionPng("khatma-daily-log-missed-dark", this)
    }

    @Test
    fun dailyPagesLog_pulseBarTapSelectsDay() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KhatmaDailyPagesLogSection(log = missedDaysLog())
            }
        }
        waitForIdle()
        onNodeWithTag(khatmaPulseBarTestTag(dec15), useUnmergedTree = true)
            .performScrollTo()
            .performClick()
        waitForIdle()
        onNodeWithText("من ١٥٠", substring = true).assertIsDisplayed()
    }

    @Test
    fun dailyPagesLog_withMissedDays() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaDailyPagesLogSection(log = missedDaysLog())
                }
            }
        }
        waitForIdle()
        onNodeWithText("سجل الصفحات المقروءة", substring = true).assertIsDisplayed()
        activity!!.captureSectionPng("khatma-daily-pages-log-missed", this)
    }

    @Test
    fun dailyPagesLog_todayNoReadingYet() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaDailyPagesLogSection(log = todayNoReadingLog())
                }
            }
        }
        waitForIdle()
        onNodeWithText("اقرأ اليوم لتحافظ على الخط", substring = true).assertIsDisplayed()
        onNodeWithText("تتابعك جميل", substring = true).assertIsDisplayed()
        activity!!.captureSectionPng("khatma-daily-pages-log-today-at-risk", this)
    }

    @Test
    fun dailyPagesLog_withStreak() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaDailyPagesLogSection(log = streakLog())
                }
            }
        }
        waitForIdle()
        onNodeWithTag(KhatmaDailyPagesEncourageTag).assertIsDisplayed()
        activity!!.captureSectionPng("khatma-daily-pages-log-streak", this)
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
        activity!!.captureSectionPng("khatma-daily-pages-log-empty", this)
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
        activity!!.captureSectionPng("khatma-card-with-daily-log", this)
    }

}

private fun ComponentActivity.captureSectionPng(
    name: String,
    semantics: SemanticsNodeInteractionsProvider,
) {
    semantics.onNodeWithTag(KhatmaDailyPagesLogSectionTag).assertIsDisplayed()
    val bounds = semantics.onNodeWithTag(KhatmaDailyPagesLogSectionTag).getUnclippedBoundsInRoot()
    val view = window.decorView
    assertTrue(view.width > 0)
    assertTrue(view.height > 0)
    val full = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    view.draw(Canvas(full))
    val density = view.resources.displayMetrics.density
    val padPx = (12 * density).roundToInt()
    val left = (bounds.left.value * density - padPx).roundToInt().coerceIn(0, full.width)
    val top = (bounds.top.value * density - padPx).roundToInt().coerceIn(0, full.height)
    val right = (bounds.right.value * density + padPx).roundToInt().coerceIn(left + 1, full.width)
    val bottom = (bounds.bottom.value * density + padPx).roundToInt().coerceIn(top + 1, full.height)
    val bitmap = Bitmap.createBitmap(full, left, top, right - left, bottom - top)
    val out = PrMediaScreenshotPaths.outputDir(System.getenv("PR_MEDIA_PR") ?: "khatma-daily-log")
        .resolve("$name.png")
    out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    assertTrue("Screenshot missing: ${out.absolutePath}", out.exists())
    assertTrue("Screenshot too small: ${out.absolutePath}", out.length() > 5_000)
    assertTrue(
        "Screenshot too tall (likely uncropped): ${bitmap.height}px",
        bitmap.height < 2_200,
    )
}
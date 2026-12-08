package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.unit.sp
import java.io.File
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.KhatmaFinishForecast
import tools.mo3ta.salo.domain.QURAN_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.challenge_sheet_goal
import tools.mo3ta.salo.generated.resources.challenge_sheet_lifetime
import tools.mo3ta.salo.generated.resources.challenge_sheet_today
import tools.mo3ta.salo.generated.resources.challenge_sheet_unit
import tools.mo3ta.salo.generated.resources.quran_view_rewards
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui
import tools.mo3ta.salo.presentation.KhatmaUi
import tools.mo3ta.salo.ui.components.ChallengeCountSheet
import tools.mo3ta.salo.ui.components.ChallengeSheetAction
import tools.mo3ta.salo.ui.components.creamChallengeSheet

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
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
        todayNewForKhatma = 10,
        pages = (1..120).toSet(),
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
                        challengeTodayCount = 18,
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
                                isComplete = sampleKhatma.isComplete,
                                onOpenGoalSheet = {},
                            )
                        },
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
        val khatma = sampleKhatma.copy(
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
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaHomeCard(
                        khatma = khatma,
                        mushafReady = true,
                        challengeTodayCount = 32,
                        onReadFromPosition = {},
                        onContinueLast = {},
                        onLog = {},
                        onOpenMap = {},
                        onOpenHistory = {},
                        onStartNext = {},
                        logVisible = true,
                        phase2Section = {
                            KhatmaPhase2Section(
                                phase2 = khatma.phase2,
                                isComplete = khatma.isComplete,
                                onOpenGoalSheet = {},
                            )
                        },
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
        val khatma = sampleKhatma.copy(
            phase2 = KhatmaPhase2Ui(
                forecast = KhatmaFinishForecast(
                    averagePagesPerDay = 6.0,
                    projectedFinishDate = LocalDate(2027, 2, 1),
                    onTrack = null,
                ),
            ),
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaHomeCard(
                        khatma = khatma,
                        mushafReady = true,
                        onReadFromPosition = {},
                        onContinueLast = {},
                        onLog = {},
                        onOpenMap = {},
                        onOpenHistory = {},
                        onStartNext = {},
                        logVisible = true,
                        phase2Section = {
                            KhatmaPhase2Section(
                                phase2 = khatma.phase2,
                                isComplete = khatma.isComplete,
                                onOpenGoalSheet = {},
                            )
                        },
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
                        readCount = sampleKhatma.readCount,
                        newUniquePagesToday = sampleKhatma.todayNewForKhatma,
                        today = today,
                        onSave = { _, _, _, _, _ -> },
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("هدف الختمة والتذكير").assertIsDisplayed()
        onNodeWithText("٣٠ يوم").assertIsDisplayed()
        onNodeWithText("تذكير ورد يومي").assertIsDisplayed()
        onNodeWithText("٨:٠٠ م").assertIsDisplayed()
        onNodeWithText("توقيت القاهرة", substring = true).assertIsDisplayed()
        activity!!.capturePng("phase2-goal-sheet")
    }

    @Test
    fun homeFullScroll() = runAndroidComposeUiTest<ComponentActivity> {
        val khatma = sampleKhatma
        val todayCount = 18
        val lifetimeCount = 2_450
        val rankChip = "#2 · 128"
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    Modifier
                        .width(411.dp)
                        .fillMaxSize()
                        .background(QuranColors.Cream),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = QuranColors.Ink,
                            )
                        }
                        Surface(
                            onClick = {},
                            shape = CircleShape,
                            color = QuranColors.Card,
                            border = BorderStroke(1.dp, QuranColors.Stroke),
                        ) {
                            Text(
                                text = rankChip,
                                color = QuranColors.Muted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 28.dp),
                    ) {
                        KhatmaHomeCard(
                            khatma = khatma,
                            mushafReady = true,
                            challengeTodayCount = todayCount,
                            logVisible = true,
                            onReadFromPosition = {},
                            onContinueLast = {},
                            onLog = {},
                            onOpenMap = {},
                            onOpenHistory = {},
                            onStartNext = {},
                            onOpenGoalSheet = {},
                            phase2Section = {
                                KhatmaPhase2Section(
                                    phase2 = khatma.phase2,
                                    isComplete = khatma.isComplete,
                                    onOpenGoalSheet = {},
                                )
                            },
                            footer = {
                                Spacer(Modifier.height(8.dp))
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(QuranColors.Stroke),
                                )
                                ChallengeCountSheet(
                                    todayCount = todayCount,
                                    dailyGoal = QURAN_CHALLENGE_DAILY_GOAL,
                                    lifetimeCount = lifetimeCount,
                                    todayLabel = stringResource(Res.string.challenge_sheet_today),
                                    goalLabel = stringResource(Res.string.challenge_sheet_goal),
                                    lifetimeLabel = stringResource(Res.string.challenge_sheet_lifetime),
                                    unitLabel = stringResource(Res.string.challenge_sheet_unit),
                                    colors = creamChallengeSheet(
                                        accent = QuranColors.Teal,
                                        cream = QuranColors.Cream,
                                        muted = QuranColors.Muted,
                                        stroke = QuranColors.Stroke,
                                        track = QuranColors.Track,
                                        progressStart = QuranColors.LightTeal,
                                        progressEnd = QuranColors.Teal,
                                        primaryButton = QuranColors.Ink,
                                    ),
                                    challengeId = ChallengeType.QURAN.id,
                                    embedded = true,
                                    primaryAction = ChallengeSheetAction(
                                        label = stringResource(Res.string.quran_view_rewards),
                                        onClick = {},
                                    ),
                                )
                            },
                        )
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("اقرأ من موضع").assertIsDisplayed()
        onNodeWithText("ورد اليوم", substring = true).assertIsDisplayed()
        onNodeWithText("الهدف اليومي", substring = true).assertIsDisplayed()
        activity!!.capturePng("phase2-home-full-scroll")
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
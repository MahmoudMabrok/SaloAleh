package tools.mo3ta.salo.ui.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import kotlinx.datetime.LocalDate
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.QURAN_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.challenge_quran_title
import tools.mo3ta.salo.generated.resources.challenge_sheet_goal
import tools.mo3ta.salo.generated.resources.challenge_sheet_lifetime
import tools.mo3ta.salo.generated.resources.challenge_sheet_today
import tools.mo3ta.salo.generated.resources.challenge_sheet_unit
import tools.mo3ta.salo.generated.resources.khatma_daily_challenge_label
import tools.mo3ta.salo.generated.resources.khatma_daily_new_label
import tools.mo3ta.salo.generated.resources.khatma_daily_pages_unit
import tools.mo3ta.salo.generated.resources.quran_view_rewards
import tools.mo3ta.salo.presentation.KhatmaHistoryUi
import tools.mo3ta.salo.presentation.KhatmaUi
import tools.mo3ta.salo.ui.components.ChallengeCountSheet
import tools.mo3ta.salo.ui.components.ChallengeSheetAction
import tools.mo3ta.salo.ui.components.creamChallengeSheet
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class KhatmaPolishScreenshotTest {

    private val richKhatma = KhatmaUi(
        number = 3,
        start = LocalDate(2026, 10, 20),
        days = 43,
        readCount = 234,
        remaining = 370,
        percent = 39,
        lastPage = 241,
        juz = 12,
        hizb = 24,
        surahName = "يوسف",
        firstUnread = 40,
        isComplete = false,
        pages = buildSet {
            addAll(50..241)
            addAll(293..304)
        },
        readToday = setOf(240, 241),
        todayNewForKhatma = 2,
        history = listOf(
            KhatmaHistoryUi(
                number = 3,
                start = LocalDate(2026, 10, 20),
                end = null,
                days = 43,
                pageCount = 234,
                pagesPerDay = "5.4",
                inProgress = true,
            ),
            KhatmaHistoryUi(
                number = 2,
                start = LocalDate(2026, 9, 8),
                end = LocalDate(2026, 10, 19),
                days = 42,
                pageCount = 604,
                pagesPerDay = "14",
                inProgress = false,
            ),
            KhatmaHistoryUi(
                number = 1,
                start = LocalDate(2026, 7, 5),
                end = LocalDate(2026, 9, 7),
                days = 65,
                pageCount = 604,
                pagesPerDay = "9",
                inProgress = false,
            ),
        ),
        fastestDays = 42,
        averageDaysLabel = "54",
    )

    @Test
    fun mainCard_snapshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream)
                        .padding(12.dp),
                ) {
                    KhatmaHomeCard(
                        khatma = richKhatma,
                        mushafReady = true,
                        onReadFromPosition = {},
                        onContinueLast = {},
                        onLog = {},
                        onOpenMap = {},
                        onOpenHistory = {},
                        onStartNext = {},
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("اقرأ من موضع", substring = true).assertIsDisplayed()
        onNodeWithText("أكمل من آخر صفحة", substring = true).assertIsDisplayed()
        saveScreenshot(activity, "main")
    }

    @Test
    fun mainFull_screen_snapshot() = runAndroidComposeUiTest<ComponentActivity> {
        val khatma = richKhatma
        val todayCount = 18
        val lifetimeCount = 4_820
        val rankChip = "#3 · 412"
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    Modifier
                        .width(411.dp)
                        .background(QuranColors.Cream),
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = {}) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    tint = Color.White,
                                )
                            }
                        }
                        KhatmaHeroHeader(
                            title = stringResource(Res.string.challenge_quran_title),
                            subtitle = null,
                            modifier = Modifier.padding(top = 0.dp),
                            stats = {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 56.dp),
                                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
                                ) {
                                    Surface(
                                        onClick = {},
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                                    ) {
                                        Text(
                                            text = rankChip,
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                val newToday = khatma.todayNewForKhatma
                                KhatmaHeroStatRow(
                                    leftLabel = stringResource(Res.string.khatma_daily_new_label),
                                    leftValue = "$newToday ${stringResource(Res.string.khatma_daily_pages_unit)}",
                                    leftAccent = QuranColors.GoldLight,
                                    rightLabel = stringResource(Res.string.khatma_daily_challenge_label),
                                    rightValue = "$todayCount ${stringResource(Res.string.khatma_daily_pages_unit)}",
                                )
                            },
                        )
                    }
                    KhatmaHomeCard(
                        khatma = khatma,
                        mushafReady = true,
                        modifier = Modifier.offset(y = (-48).dp),
                        onReadFromPosition = {},
                        onContinueLast = {},
                        onLog = {},
                        onOpenMap = {},
                        onOpenHistory = {},
                        onStartNext = {},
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
        waitForIdle()
        onNodeWithText("الهدف اليومي", substring = true).assertIsDisplayed()
        onNodeWithText("إجماليك", substring = true).assertIsDisplayed()
        saveScreenshot(activity, "main-full")
    }

    @Test
    fun logSheet_range_snapshot() = runAndroidComposeUiTest<ComponentActivity> {
        val readPages = richKhatma.pages
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .height(820.dp)
                        .background(QuranColors.Cream),
                ) {
                    Surface(
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        color = QuranColors.Cream,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ManualQuranSheetContent(
                            remaining = 50,
                            lastPage = 241,
                            readPages = readPages,
                            initialMode = ManualQuranLogMode.Range,
                            initialFrom = "236",
                            initialTo = "250",
                            witnessChecked = true,
                            onDismiss = {},
                            onSubmitPages = {},
                            onSubtract = {},
                        )
                    }
                }
            }
        }
        waitForIdle()
        saveScreenshot(activity, "log-range")
    }

    @Test
    fun pageMap_snapshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).height(900.dp)) {
                    KhatmaPageMap(
                        khatma = richKhatma,
                        mushafReady = true,
                        onBack = {},
                        onOpenPage = {},
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("ج 30", substring = true).performScrollTo()
        onNodeWithText("ج 30", substring = true).assertIsDisplayed()
        saveScreenshot(activity, "page-map")
    }

    @Test
    fun celebration_snapshot() = runAndroidComposeUiTest<ComponentActivity> {
        val done = richKhatma.copy(isComplete = true)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).fillMaxSize()) {
                    KhatmaCelebration(
                        khatma = done,
                        onStartNext = {},
                        onOpenHistory = {},
                        onDismiss = {},
                    )
                }
            }
        }
        waitForIdle()
        saveScreenshot(activity, "celebration")
    }

    @Test
    fun history_snapshot() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp).height(950.dp)) {
                    KhatmaHistoryScreen(khatma = richKhatma, onBack = {})
                }
            }
        }
        waitForIdle()
        saveScreenshot(activity, "history")
    }
}

private fun saveScreenshot(activity: ComponentActivity?, name: String) {
    runCatching {
        val view = activity!!.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        File("build/screenshots/khatma/polish/$name.png")
            .apply { parentFile?.mkdirs() }
            .outputStream()
            .use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
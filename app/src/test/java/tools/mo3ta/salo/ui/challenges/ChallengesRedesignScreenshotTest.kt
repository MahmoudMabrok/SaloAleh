package tools.mo3ta.salo.ui.challenges

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.datetime.LocalDate
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinContext
import org.koin.core.context.GlobalContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.engagement.ChallengesLayoutMode
import tools.mo3ta.salo.data.engagement.ChallengesLayoutStore
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.domain.KhatmaFinishForecast
import tools.mo3ta.salo.presentation.ChallengeDailySnapshot
import tools.mo3ta.salo.presentation.ChallengesDaySummary
import tools.mo3ta.salo.presentation.ChallengesQuranHeroState
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui
import tools.mo3ta.salo.presentation.KhatmaUi
import tools.mo3ta.salo.ui.ChallengesCountdownPill
import tools.mo3ta.salo.ui.ChallengesHubShortcutChips
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.settings.SettingsScreen

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class ChallengesRedesignScreenshotTest {

    private val sampleSnapshots = mapOf(
        ChallengeType.GHARS to ChallengeDailySnapshot(
            todayCount = 100,
            dailyGoal = 100,
            communityToday = 123_456_789,
            lifetimeTotal = 987_654_321,
            streak = 35,
            communityTotalsKnown = true,
        ),
        ChallengeType.ZABAD to ChallengeDailySnapshot(
            todayCount = 60,
            dailyGoal = 100,
            communityToday = 820_000,
            lifetimeTotal = 45_000_000,
            streak = 12,
            communityTotalsKnown = true,
        ),
        ChallengeType.ALF_HASANA to ChallengeDailySnapshot(
            todayCount = 0,
            dailyGoal = 100,
            communityToday = 510_000,
            lifetimeTotal = 21_000_000,
            streak = 0,
            communityTotalsKnown = true,
        ),
        ChallengeType.KALIMAT to ChallengeDailySnapshot(
            todayCount = 3,
            dailyGoal = 3,
            communityToday = 120_000,
            lifetimeTotal = 8_800_000,
            streak = 12,
            communityTotalsKnown = true,
        ),
        ChallengeType.BAQIYAT to ChallengeDailySnapshot(
            todayCount = 7,
            dailyGoal = 10,
            communityToday = 90_000,
            lifetimeTotal = 4_400_000,
            streak = 35,
            communityTotalsKnown = true,
        ),
        ChallengeType.DHIKR to ChallengeDailySnapshot(
            todayCount = 7,
            dailyGoal = 100,
            communityToday = 124_000_000,
            lifetimeTotal = 120_000_000,
            streak = 35,
            communityTotalsKnown = true,
        ),
        ChallengeType.HAWQALA to ChallengeDailySnapshot(
            todayCount = 100,
            dailyGoal = 100,
            communityToday = 330_000,
            lifetimeTotal = 12_000_000,
            streak = 4,
            communityTotalsKnown = true,
        ),
        ChallengeType.ISTIGHFAR to ChallengeDailySnapshot(
            todayCount = 10,
            dailyGoal = 70,
            communityToday = 280_000,
            lifetimeTotal = 9_500_000,
            streak = 1,
            communityTotalsKnown = true,
        ),
        ChallengeType.QURAN to ChallengeDailySnapshot(
            todayCount = 1,
            dailyGoal = 1,
            communityToday = 50_000,
            lifetimeTotal = 3_000_000,
            streak = 6,
            communityTotalsKnown = true,
        ),
    )

    private val sampleHero = ChallengesQuranHeroState(
        khatma = KhatmaUi(
            number = 2,
            days = 14,
            readCount = 212,
            remaining = KHATMA_PAGE_COUNT - 212,
            percent = 35,
            lastPage = 212,
            surahName = "يونس",
            firstUnread = 213,
            todayNewForKhatma = 3,
            phase2 = KhatmaPhase2Ui(
                goalDate = LocalDate(2026, 12, 31),
                dailyWirdTarget = 5,
                newUniquePagesToday = 3,
                wirdProgress = 3f / 5f,
            ),
        ),
        phase2 = KhatmaPhase2Ui(
            goalDate = LocalDate(2026, 12, 31),
            dailyWirdTarget = 5,
            newUniquePagesToday = 3,
            wirdProgress = 3f / 5f,
            forecast = KhatmaFinishForecast(
                averagePagesPerDay = 6.5,
                projectedFinishDate = LocalDate(2027, 2, 1),
                onTrack = false,
            ),
        ),
        challengeTodayCount = 1,
        hasFinishGoal = true,
    )

    private val emptyCallbacks = ChallengeHubCallbacks(
        onOpenGhars = {},
        onOpenZabad = {},
        onOpenAlfHasana = {},
        onOpenKalimat = {},
        onOpenBaqiyat = {},
        onOpenDhikr = {},
        onOpenHawqala = {},
        onOpenIstighfar = {},
        onOpenAlBaqara = {},
        onStreakClick = {},
    )

    @Test
    fun listLayoutScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        val albaqara = ChallengeDailySnapshot(
            todayCount = 0,
            dailyGoal = 1,
            communityToday = 320,
            lifetimeTotal = 12_000,
            streak = 0,
            communityTotalsKnown = true,
        )
        setContent {
            HubSample(mode = ChallengesLayoutMode.LIST, showHint = false, albaqara = albaqara, scrollIndex = 0)
        }
        waitForIdle()
        capture(activity, "list-v2")
    }

    @Test
    fun listScrolledScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        val albaqara = ChallengeDailySnapshot(
            todayCount = 0,
            dailyGoal = 1,
            communityToday = 320,
            lifetimeTotal = 12_000,
            streak = 0,
            communityTotalsKnown = true,
        )
        setContent {
            HubSample(mode = ChallengesLayoutMode.LIST, showHint = false, albaqara = albaqara, scrollIndex = 9)
        }
        waitForIdle()
        onNodeWithTag("challenges_hub_list").performTouchInput { repeat(2) { swipeUp() } }
        waitForIdle()
        capture(activity, "list-scrolled")
    }

    @Test
    fun gridSaidTodayBorderMixScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        val albaqara = ChallengeDailySnapshot(
            todayCount = 0,
            dailyGoal = 1,
            communityToday = 320,
            lifetimeTotal = 12_000,
            streak = 0,
            communityTotalsKnown = true,
        )
        setContent {
            HubSample(mode = ChallengesLayoutMode.GRID, showHint = false, albaqara = albaqara, scrollIndex = 0)
        }
        waitForIdle()
        capture(activity, "grid-said-today-borders")
    }

    @Test
    fun gridLayoutScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        val albaqara = ChallengeDailySnapshot(
            todayCount = 0,
            dailyGoal = 1,
            communityToday = 320,
            lifetimeTotal = 12_000,
            streak = 0,
            communityTotalsKnown = true,
        )
        setContent {
            HubSample(mode = ChallengesLayoutMode.GRID, showHint = false, albaqara = albaqara, scrollIndex = 0)
        }
        waitForIdle()
        capture(activity, "grid-v5")
    }

    @Test
    fun gridLayoutScreenshotLongTitlesBottom() = runAndroidComposeUiTest<ComponentActivity> {
        val albaqara = ChallengeDailySnapshot(
            todayCount = 0,
            dailyGoal = 1,
            communityToday = 320,
            lifetimeTotal = 12_000,
            streak = 0,
            communityTotalsKnown = true,
        )
        setContent {
            HubSample(mode = ChallengesLayoutMode.GRID, showHint = false, albaqara = albaqara, scrollIndex = 6)
        }
        waitForIdle()
        onNodeWithTag("challenges_hub_list").performTouchInput { repeat(2) { swipeUp() } }
        waitForIdle()
        capture(activity, "grid-v5-bottom")
    }

    @Test
    fun layoutHintScreenshot() = runAndroidComposeUiTest<ComponentActivity> {
        val albaqara = ChallengeDailySnapshot(
            todayCount = 0,
            dailyGoal = 1,
            communityToday = 320,
            lifetimeTotal = 12_000,
            streak = 0,
            communityTotalsKnown = true,
        )
        setContent {
            HubSample(mode = ChallengesLayoutMode.LIST, showHint = true, albaqara = albaqara, scrollIndex = 0)
        }
        waitForIdle()
        onNodeWithText("تمام", substring = true).assertExists()
        capture(activity, "hint")
    }

    @Test
    fun settingsChallengesLayoutToggle() = runAndroidComposeUiTest<ComponentActivity> {
        GlobalContext.get().get<ChallengesLayoutStore>().layoutMode = ChallengesLayoutMode.GRID
        setContent {
            KoinContext {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.fillMaxSize()) {
                        SettingsScreen(onBack = {}, showBackButton = false)
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithTag("settings_hub").assertExists()
        onNodeWithTag("settings_hub_content").performClick()
        waitForIdle()
        onNodeWithTag("settings_challenges_layout_grid").assertExists()
        capture(activity, "settings-toggle")
    }

    @androidx.compose.runtime.Composable
    private fun HubSample(
        mode: ChallengesLayoutMode,
        showHint: Boolean,
        albaqara: ChallengeDailySnapshot,
        scrollIndex: Int,
    ) {
        KoinContext {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                var layoutMode by remember { mutableStateOf(mode) }
                var hintVisible by remember { mutableStateOf(showHint) }
                val listState = rememberLazyListState(
                    initialFirstVisibleItemIndex = scrollIndex,
                )
                val cards = rememberChallengeHubCards(sampleSnapshots, albaqara, emptyCallbacks)
                Box(
                    Modifier
                        .width(411.dp)
                        .height(900.dp)
                        .background(MohamedLoversPalette.DeepBlue),
                ) {
                    ChallengesHubContent(
                        layoutMode = layoutMode,
                        showLayoutHint = hintVisible,
                        daySummary = ChallengesDaySummary(
                            completed = 3,
                            inProgress = 5,
                            notStarted = 2,
                            total = 10,
                            longestStreak = 42,
                        ),
                        quranHero = sampleHero,
                        albaqara = albaqara,
                        snapshots = sampleSnapshots,
                        listState = listState,
                        onLayoutModeChange = { layoutMode = it },
                        onDismissLayoutHint = { hintVisible = false },
                        onQuranPrimaryAction = { _ -> },
                        onQuranStreakClick = {},
                        onQuranCardClick = {},
                        onQuranEditAction = {},
                        quranStreak = 42,
                        quranFreezeRemaining = 3,
                        header = {
                            ChallengesHubHeaderRow(
                                title = "التحديات",
                                layoutMode = layoutMode,
                                onLayoutModeChange = { layoutMode = it },
                                onOpenReorder = {},
                                countdownPill = { ChallengesCountdownPill(fixedRemainingSeconds = 29_742L) },
                            )
                        },
                        shortcuts = {
                            ChallengesHubShortcutChips(
                                showHeroesChip = true,
                                onHeroesClick = {},
                                onMyGroups = {},
                                onAhlAdhikr = {},
                                onAhlAlfadl = {},
                            )
                        },
                        ramadanCard = {},
                        albaqaraCard = cards.albaqara,
                        tasbihCards = cards.tasbih,
                        tahleelCards = cards.tahleel,
                        gridTiles = cards.gridTiles,
                    )
                }
            }
        }
    }

    private fun capture(act: ComponentActivity?, name: String) {
        val activity = act ?: return
        val view = activity.window.decorView
        if (view.width <= 0 || view.height <= 0) return
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = File(repoRoot(), "docs/screenshots/challenges-redesign/$name.png")
        out.parentFile?.mkdirs()
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")!!)
        if (!File(dir, "app").isDirectory) dir = dir.parentFile!!
        return dir
    }
}
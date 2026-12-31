package tools.mo3ta.salo.ui.challenges

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.datetime.LocalDate
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.engagement.ChallengesLayoutMode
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1200dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class ChallengesStartButtonRemovalScreenshotTest {

    private val snapshots = mapOf(
        ChallengeType.GHARS to ChallengeDailySnapshot(
            todayCount = 60,
            dailyGoal = 100,
            communityToday = 820_000,
            lifetimeTotal = 45_000_000,
            streak = 12,
            communityTotalsKnown = true,
        ),
        ChallengeType.ZABAD to ChallengeDailySnapshot(
            todayCount = 0,
            dailyGoal = 100,
            communityToday = 510_000,
            lifetimeTotal = 21_000_000,
            streak = 0,
            communityTotalsKnown = true,
        ),
        ChallengeType.ALF_HASANA to ChallengeDailySnapshot(
            todayCount = 100,
            dailyGoal = 100,
            communityToday = 1_200_000,
            lifetimeTotal = 88_000_000,
            streak = 21,
            communityTotalsKnown = true,
        ),
        ChallengeType.KALIMAT to ChallengeDailySnapshot(
            todayCount = 25,
            dailyGoal = 70,
            communityToday = 430_000,
            lifetimeTotal = 9_500_000,
            streak = 5,
            communityTotalsKnown = true,
        ),
        ChallengeType.BAQIYAT to ChallengeDailySnapshot(
            todayCount = 3,
            dailyGoal = 10,
            communityToday = 95_000,
            lifetimeTotal = 3_200_000,
            streak = 2,
            communityTotalsKnown = true,
        ),
        ChallengeType.DHIKR to ChallengeDailySnapshot(
            todayCount = 40,
            dailyGoal = 100,
            communityToday = 670_000,
            lifetimeTotal = 30_000_000,
            streak = 8,
            communityTotalsKnown = true,
        ),
        ChallengeType.HAWQALA to ChallengeDailySnapshot(
            todayCount = 0,
            dailyGoal = 100,
            communityToday = 210_000,
            lifetimeTotal = 7_000_000,
            streak = 0,
            communityTotalsKnown = true,
        ),
        ChallengeType.ISTIGHFAR to ChallengeDailySnapshot(
            todayCount = 55,
            dailyGoal = 70,
            communityToday = 390_000,
            lifetimeTotal = 11_000_000,
            streak = 6,
            communityTotalsKnown = true,
        ),
        ChallengeType.QURAN to ChallengeDailySnapshot(streak = 12, freezeRemaining = 2),
    )

    private val hero = ChallengesQuranHeroState(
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

    @Test
    fun hubListDoesNotShowCardStartButtons() = runAndroidComposeUiTest<ComponentActivity> {
        setContent { Hub(mode = ChallengesLayoutMode.LIST) }
        waitForIdle()
        onNodeWithText("ابدأ", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun captureChallengesTabListFullHeight() = runAndroidComposeUiTest<ComponentActivity> {
        setContent { Hub(mode = ChallengesLayoutMode.LIST) }
        waitForIdle()
        saveDecor(activity, "challenges-tab-list-h1200.png")
    }

    @Test
    fun captureChallengesTabGridFullHeight() = runAndroidComposeUiTest<ComponentActivity> {
        setContent { Hub(mode = ChallengesLayoutMode.GRID) }
        waitForIdle()
        saveDecor(activity, "challenges-tab-grid-h1200.png")
    }

    @androidx.compose.runtime.Composable
    private fun Hub(mode: ChallengesLayoutMode) {
        val albaqara = ChallengeDailySnapshot(
            todayCount = 0,
            dailyGoal = 1,
            communityToday = 320,
            lifetimeTotal = 12_000,
            streak = 0,
            communityTotalsKnown = true,
        )
        val callbacks = ChallengeHubCallbacks(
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
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            val cards = rememberChallengeHubCards(snapshots, albaqara, callbacks)
            Box(
                Modifier
                    .width(411.dp)
                    .height(1200.dp)
                    .background(MohamedLoversPalette.DeepBlue),
            ) {
                ChallengesHubContent(
                    layoutMode = mode,
                    showLayoutHint = false,
                    daySummary = ChallengesDaySummary(3, 5, 2, 10, 42),
                    quranHero = hero,
                    albaqara = albaqara,
                    snapshots = snapshots,
                    listState = rememberLazyListState(),
                    onLayoutModeChange = {},
                    onDismissLayoutHint = {},
                    onQuranPrimaryAction = {},
                    onQuranCardClick = {},
                    onQuranStreakClick = {},
                    onQuranEditAction = {},
                    quranStreak = 12,
                    quranFreezeRemaining = 2,
                    header = {
                        ChallengesHubHeaderRow(
                            title = "التحديات",
                            layoutMode = mode,
                            onLayoutModeChange = {},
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

    private fun saveDecor(act: ComponentActivity?, filename: String) {
        val activity = act ?: return
        val view = activity.window.decorView
        if (view.width <= 0 || view.height <= 0) return
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val outDir = File("/opt/cursor/artifacts")
        outDir.mkdirs()
        val out = File(outDir, filename)
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
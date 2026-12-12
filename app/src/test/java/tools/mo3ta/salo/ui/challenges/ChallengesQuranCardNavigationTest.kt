package tools.mo3ta.salo.ui.challenges

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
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
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1200dp-xhdpi")
@OptIn(ExperimentalTestApi::class)
class ChallengesQuranCardNavigationTest {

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
    fun quranHeroCardBodyOpensChallenge() = runAndroidComposeUiTest<ComponentActivity> {
        var opened = false
        val snapshots = mapOf(
            ChallengeType.QURAN to ChallengeDailySnapshot(todayCount = 1, dailyGoal = 5),
        )
        val albaqara = ChallengeDailySnapshot()
        setContent {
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
            val cards = rememberChallengeHubCards(snapshots, albaqara, callbacks)
            Box(
                Modifier
                    .width(411.dp)
                    .height(1000.dp)
                    .background(MohamedLoversPalette.DeepBlue),
            ) {
                ChallengesHubContent(
                    layoutMode = ChallengesLayoutMode.LIST,
                    showLayoutHint = false,
                    daySummary = ChallengesDaySummary(0, 0, 0, 10, 0),
                    quranHero = hero,
                    albaqara = albaqara,
                    snapshots = snapshots,
                    listState = rememberLazyListState(),
                    onLayoutModeChange = {},
                    onDismissLayoutHint = {},
                    onQuranPrimaryAction = { opened = true },
                    onQuranCardClick = { opened = true },
                    onQuranEditAction = {},
                    quranStreak = 0,
                    header = {},
                    shortcuts = {},
                    ramadanCard = {},
                    albaqaraCard = cards.albaqara,
                    tasbihCards = cards.tasbih,
                    tahleelCards = cards.tahleel,
                    gridTiles = cards.gridTiles,
                )
            }
        }
        waitForIdle()
        onNodeWithTag("challenges_quran_hero_body", useUnmergedTree = true).performClick()
        assertTrue(opened)
    }
}
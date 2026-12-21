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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.engagement.ChallengesLayoutMode
import tools.mo3ta.salo.domain.ChallengeType
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.KhatmaFinishForecast
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.presentation.ChallengeDailySnapshot
import tools.mo3ta.salo.presentation.ChallengesDaySummary
import tools.mo3ta.salo.presentation.ChallengesQuranHeroState
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui
import tools.mo3ta.salo.presentation.KhatmaUi
import tools.mo3ta.salo.ui.ChallengesCountdownPill
import tools.mo3ta.salo.ui.ChallengesHubShortcutChips
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class ChallengesFreezeScreenshotTest {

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
  fun listMode_freezeVariants_lightBackground() = runAndroidComposeUiTest<ComponentActivity> {
    setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        HubFreezeSample(mode = ChallengesLayoutMode.LIST, darkBg = true)
      }
    }
    waitForIdle()
    capture(activity, "freeze-list-dark")
  }

  @Test
  fun gridMode_freezeVariants() = runAndroidComposeUiTest<ComponentActivity> {
    setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        HubFreezeSample(mode = ChallengesLayoutMode.GRID, darkBg = true)
      }
    }
    waitForIdle()
    capture(activity, "freeze-grid-dark")
  }

  @androidx.compose.runtime.Composable
  private fun HubFreezeSample(mode: ChallengesLayoutMode, darkBg: Boolean) {
    var layoutMode by remember { mutableStateOf(mode) }
    val snapshots = mapOf(
      ChallengeType.QURAN to ChallengeDailySnapshot(
        todayCount = 2,
        dailyGoal = 5,
        communityToday = 50_000,
        lifetimeTotal = 1_000_000,
        streak = 8,
        freezeRemaining = 3,
        communityTotalsKnown = true,
      ),
      ChallengeType.GHARS to ChallengeDailySnapshot(
        todayCount = 50,
        dailyGoal = 100,
        communityToday = 100_000,
        lifetimeTotal = 5_000_000,
        streak = 12,
        freezeRemaining = 2,
        communityTotalsKnown = true,
      ),
      ChallengeType.ZABAD to ChallengeDailySnapshot(
        todayCount = 0,
        dailyGoal = 100,
        communityToday = 80_000,
        lifetimeTotal = 4_000_000,
        streak = 0,
        freezeRemaining = 0,
        communityTotalsKnown = true,
      ),
      ChallengeType.ALF_HASANA to ChallengeDailySnapshot(
        todayCount = 10,
        dailyGoal = 100,
        communityToday = 40_000,
        lifetimeTotal = 2_000_000,
        streak = 5,
        freezeRemaining = 1,
        communityTotalsKnown = true,
      ),
      ChallengeType.KALIMAT to ChallengeDailySnapshot(
        todayCount = 3,
        dailyGoal = 3,
        communityToday = 30_000,
        lifetimeTotal = 900_000,
        streak = 21,
        freezeRemaining = 3,
        communityTotalsKnown = true,
      ),
      ChallengeType.BAQIYAT to ChallengeDailySnapshot(
        todayCount = 10,
        dailyGoal = 10,
        communityToday = 20_000,
        lifetimeTotal = 800_000,
        streak = 7,
        freezeRemaining = 2,
        communityTotalsKnown = true,
      ),
      ChallengeType.DHIKR to ChallengeDailySnapshot(
        todayCount = 100,
        dailyGoal = 100,
        communityToday = 200_000,
        lifetimeTotal = 9_000_000,
        streak = 30,
        freezeRemaining = 3,
        communityTotalsKnown = true,
      ),
      ChallengeType.HAWQALA to ChallengeDailySnapshot(
        todayCount = 33,
        dailyGoal = 100,
        communityToday = 15_000,
        lifetimeTotal = 600_000,
        streak = 4,
        freezeRemaining = 1,
        communityTotalsKnown = true,
      ),
      ChallengeType.ISTIGHFAR to ChallengeDailySnapshot(
        todayCount = 70,
        dailyGoal = 70,
        communityToday = 25_000,
        lifetimeTotal = 700_000,
        streak = 9,
        freezeRemaining = 0,
        communityTotalsKnown = true,
      ),
    )
    val albaqara = ChallengeDailySnapshot(
      todayCount = 0,
      dailyGoal = 1,
      communityToday = 12_000,
      lifetimeTotal = 400_000,
      streak = 8,
      freezeRemaining = 3,
      communityTotalsKnown = true,
    )
    val cards = rememberChallengeHubCards(snapshots, albaqara, ChallengeHubCallbacks(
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
    ))
    val bg = if (darkBg) MohamedLoversPalette.DeepBlue else MohamedLoversPalette.DeepBlue
    Box(
      Modifier
        .width(411.dp)
        .height(1400.dp)
        .background(bg),
    ) {
      ChallengesHubContent(
        layoutMode = layoutMode,
        showLayoutHint = false,
        daySummary = ChallengesDaySummary(4, 3, 3, 10, 30),
        quranHero = hero.copy(
          khatma = hero.khatma.copy(readCount = KHATMA_PAGE_COUNT / 4),
        ),
        albaqara = albaqara,
        snapshots = snapshots,
        listState = rememberLazyListState(),
        onLayoutModeChange = { layoutMode = it },
        onDismissLayoutHint = {},
        onQuranPrimaryAction = {},
        onQuranStreakClick = {},
        onQuranCardClick = {},
        onQuranEditAction = {},
        quranStreak = 8,
        quranFreezeRemaining = 3,
        header = {
          ChallengesHubHeaderRow(
            title = "التحديات",
            layoutMode = layoutMode,
            onLayoutModeChange = { layoutMode = it },
            onOpenReorder = {},
            countdownPill = { ChallengesCountdownPill(fixedRemainingSeconds = 12_345L) },
          )
        },
        shortcuts = {
          ChallengesHubShortcutChips(
            showHeroesChip = false,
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

  private fun capture(act: ComponentActivity?, name: String) {
    val activity = act ?: return
    val view = activity.window.decorView
    if (view.width <= 0 || view.height <= 0) return
    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    view.draw(Canvas(bitmap))
    val out = File(repoRoot(), "docs/screenshots/challenges-freeze/$name.png")
    out.parentFile?.mkdirs()
    out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
  }

  private fun repoRoot(): File {
    var dir = File(System.getProperty("user.dir")!!)
    if (!File(dir, "app").isDirectory) dir = dir.parentFile!!
    return dir
  }
}
package tools.mo3ta.salo.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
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
import tools.mo3ta.salo.domain.Achievement
import tools.mo3ta.salo.presentation.MohamedLoversLeaderboardEntry
import tools.mo3ta.salo.ui.components.LeaderboardCard
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class RoundResultsOverlayScreenshotTest {

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun capture(activity: ComponentActivity?, name: String) {
        val decor = activity?.window?.decorView ?: return
        val bitmap = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).let { decor.draw(it) }
        val outDir = File(repoRoot(), "docs/screenshots/round-results-overlay")
        outDir.mkdirs()
        File(outDir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

  /** Fake recap data — not production Firebase payloads. */
    private val testWinners = listOf(
        MohamedLoversLeaderboardEntry(1, "EG • لاعب_اختبار_١", 42_000, false, "test-uid-1"),
        MohamedLoversLeaderboardEntry(2, "SA • لاعب_اختبار_٢", 38_500, false, "test-uid-2"),
        MohamedLoversLeaderboardEntry(3, "EG • لاعب_اختبار_٣", 35_200, false, "test-uid-3"),
    )

    @Test
    fun roundEndResultsOverlay() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize()) {
                    RoundEndResultsScreen(
                        winnersTop3 = testWinners,
                        recapRank = 14,
                        recapTotalPlayers = 320,
                        isPersonalBest = true,
                        tapsDelta = 2_400,
                        achievement = Achievement.RankAchievement(
                            roundKey = "2026-11-06",
                            rank = 14,
                            earnedDate = LocalDate(2026, 11, 6),
                            score = 8_750,
                        ),
                        onDismiss = {},
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("لاعب_اختبار_١", substring = true).assertExists()
        capture(activity, "round-end-results-overlay")
    }

    @Test
    fun newRoundEmptyLeaderboard() = runAndroidComposeUiTest<ComponentActivity> {
        val self = MohamedLoversLeaderboardEntry(
            rank = 0,
            displayTag = "EG • مستخدم_اختبار",
            totalCount = 5,
            isCurrentUser = true,
            uid = "test-self",
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(MohamedLoversPalette.SkyTop)
                        .padding(12.dp),
                ) {
                    LeaderboardCard(
                        topPlayers = emptyList(),
                        selfEntry = self,
                        selfInTop = false,
                        showNewRoundEmpty = true,
                        isDaily = false,
                        isSwitching = false,
                        onToggleLeaderboardType = {},
                        isPremium = true,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag("leaderboard_new_round_empty").assertExists()
        onNodeWithText("مستخدم_اختبار", substring = true).assertExists()
        onNodeWithText("5", substring = true).assertExists()
        capture(activity, "new-round-empty")
    }
}
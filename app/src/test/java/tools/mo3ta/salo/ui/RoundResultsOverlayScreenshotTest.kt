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
import tools.mo3ta.salo.domain.buildMohamedLoversDisplayTag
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

    /** Fake published top-3 rows — mirrors latest.json podium fields. */
    private fun testPodiumWinners() = listOf(
        MohamedLoversLeaderboardEntry(
            rank = 1,
            displayTag = buildMohamedLoversDisplayTag("p1", "EG", "أحمد"),
            totalCount = 52_400,
            isCurrentUser = false,
            uid = "test-uid-1",
            goldMedals = 3,
        ),
        MohamedLoversLeaderboardEntry(
            rank = 2,
            displayTag = buildMohamedLoversDisplayTag("p2", "SA", "فاطمة"),
            totalCount = 48_100,
            isCurrentUser = false,
            uid = "test-uid-2",
            silverMedals = 2,
        ),
        MohamedLoversLeaderboardEntry(
            rank = 3,
            displayTag = buildMohamedLoversDisplayTag("p3", "EG", "يوسف"),
            totalCount = 41_750,
            isCurrentUser = false,
            uid = "test-uid-3",
            bronzeMedals = 4,
        ),
    )

    @Test
    fun roundEndResultsOverlay_rank14_of_320() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize()) {
                    RoundEndResultsScreen(
                        roundKey = "2026-12-04",
                        winnersTop3 = testPodiumWinners(),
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
                        animatePodium = false,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("أحمد", substring = true).assertExists()
        onNodeWithText("٥٢٬٤٠٠", substring = false).assertExists()
        onNodeWithText("جولة ٢٧ نوفمبر – ٤ ديسمبر ٢٠٢٦", substring = false).assertExists()
        onNodeWithText("قائمة أفضل ١٠", substring = true).assertDoesNotExist()
        capture(activity, "round-end-results-overlay")
    }

    @Test
    fun roundEndResultsOverlay_rank2_top10() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize()) {
                    RoundEndResultsScreen(
                        roundKey = "2026-11-06",
                        winnersTop3 = testPodiumWinners(),
                        recapRank = 2,
                        recapTotalPlayers = 320,
                        isPersonalBest = true,
                        tapsDelta = 1_200,
                        achievement = Achievement.RankAchievement(
                            roundKey = "2026-11-06",
                            rank = 2,
                            earnedDate = LocalDate(2026, 11, 6),
                            score = 48_100,
                        ),
                        onDismiss = {},
                        animatePodium = false,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("قائمة أفضل ١٠", substring = true).assertExists()
        onNodeWithText("المركز ٢ في الترتيب", substring = true).assertDoesNotExist()
        capture(activity, "round-end-results-overlay-rank2")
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
        onNodeWithText("الجولة الجديدة بدأت", substring = true).assertExists()
        capture(activity, "new-round-empty-leaderboard-dec-11-2026")
    }
}
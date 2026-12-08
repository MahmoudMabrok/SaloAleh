package tools.mo3ta.salo.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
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
import tools.mo3ta.salo.domain.AhlAdhikrEntry
import tools.mo3ta.salo.domain.AhlAdhikrChallenge
import tools.mo3ta.salo.domain.AhlAdhikrMilestone
import tools.mo3ta.salo.domain.AhlAdhikrSnapshot
import tools.mo3ta.salo.domain.DhikrLeaderboardEntry
import tools.mo3ta.salo.presentation.MohamedLoversLeaderboardEntry
import tools.mo3ta.salo.ui.components.ChallengeLeaderboardNicknameLine
import tools.mo3ta.salo.ui.components.LeaderboardCard
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.dhikr.DhikrLeaderboardSheet

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class PremiumSupporterBannerScreenshotTest {

    private val supporterLabel = "⭐ داعم"

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    private fun saveScreenshot(name: String, activity: ComponentActivity) {
        val view = activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = File(repoRoot(), "docs/screenshots/premium-banner/$name.png").apply {
            parentFile?.mkdirs()
        }
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        File("build/screenshots/premium-banner/$name.png")
            .apply { parentFile?.mkdirs() }
            .outputStream()
            .use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun salawatLeaderboard_showsSupporterBadge() = runAndroidComposeUiTest<ComponentActivity> {
        val supporter = MohamedLoversLeaderboardEntry(
            rank = 1,
            displayTag = "EG • داعم",
            totalCount = 12_345,
            isCurrentUser = false,
            uid = "supporter-1",
            isSupporter = true,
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
                        topPlayers = listOf(supporter),
                        selfEntry = null,
                        selfInTop = false,
                        isDaily = false,
                        isSwitching = false,
                        onToggleLeaderboardType = {},
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText(supporterLabel, substring = true).assertIsDisplayed()
        saveScreenshot("salawat-leaderboard", activity!!)
    }

    @Test
    fun dhikrChallengeLeaderboard_showsSupporterBadge() = runAndroidComposeUiTest<ComponentActivity> {
        val entries = listOf(
            DhikrLeaderboardEntry(
                uid = "supporter",
                countryCode = "EG",
                count = 150,
                rank = 1,
                rankChange = "same",
                nickname = "ذاكر مميز",
                isSupporter = true,
            ),
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(411.dp)) {
                    DhikrLeaderboardSheet(
                        entries = entries,
                        currentUid = "other",
                        participantCount = 42,
                        isLoading = false,
                        onDismiss = {},
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText(supporterLabel, substring = true).assertIsDisplayed()
        saveScreenshot("dhikr-challenge-leaderboard", activity!!)
    }

    @Test
    fun ahlAdhikrList_showsSupporterBadge() = runAndroidComposeUiTest<ComponentActivity> {
        val snapshot = AhlAdhikrSnapshot(
            generatedAt = "2026-12-08T12:00:00Z",
            date = "2026-12-08",
            challenges = mapOf(
                AhlAdhikrChallenge.DHIKR.key to mapOf(
                    AhlAdhikrMilestone.D7.key to listOf(
                        AhlAdhikrEntry(
                            id = "A1B2C3",
                            name = "أهل الذكر",
                            streak = 14,
                            countryCode = "EG",
                            isSupporter = true,
                        ),
                    ),
                ),
            ),
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(Color(0xFF09142B))
                        .padding(12.dp),
                ) {
                    ChallengeSections(
                        snapshot = snapshot,
                        milestone = AhlAdhikrMilestone.D7,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText(supporterLabel, substring = true).assertIsDisplayed()
        saveScreenshot("ahl-adhikr-list", activity!!)
    }

    /** Minimal dhikr-row preview used if the full sheet is flaky under Robolectric. */
    @Test
    fun challengeNicknameLine_matchesSalawatMarker() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    Modifier
                        .width(411.dp)
                        .background(Color.White)
                        .padding(16.dp),
                ) {
                    ChallengeLeaderboardNicknameLine(
                        nickname = "ذاكر",
                        isSupporter = true,
                        nameColor = Color.Black,
                        supporterHighlight = Color(0xFFC9A84C),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText(supporterLabel, substring = true).assertIsDisplayed()
    }
}
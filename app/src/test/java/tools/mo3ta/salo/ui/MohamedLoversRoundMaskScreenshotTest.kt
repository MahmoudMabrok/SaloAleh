package tools.mo3ta.salo.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.datetime.Instant
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.presentation.MohamedLoversLeaderboardEntry
import tools.mo3ta.salo.ui.components.LeaderboardCard
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

/** Robolectric snapshot of {@link LeaderboardCard} in the pre-close score-mask window. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h900dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class MohamedLoversRoundMaskScreenshotTest {

    private fun repoRoot(): File = File(System.getProperty("user.dir")!!).parentFile!!

    @Test
    fun roundScoreMask_showsBannerDotsForOthersAndOwnScore() = runAndroidComposeUiTest<ComponentActivity> {
        val me = MohamedLoversLeaderboardEntry(
            rank = 4,
            displayTag = "EG • أنا",
            totalCount = 3_727,
            isCurrentUser = true,
            uid = "me",
        )
        val top = listOf(
            MohamedLoversLeaderboardEntry(
                rank = 1,
                displayTag = "EG • اسماء",
                totalCount = 15_016,
                isCurrentUser = false,
                uid = "u1",
            ),
            MohamedLoversLeaderboardEntry(
                rank = 2,
                displayTag = "EG • لاعب ٢",
                totalCount = 3_727,
                isCurrentUser = false,
                uid = "u2",
            ),
            MohamedLoversLeaderboardEntry(
                rank = 3,
                displayTag = "TN • لاعب ٣",
                totalCount = 3_600,
                isCurrentUser = false,
                uid = "u3",
            ),
            me,
        )
        val roundEnd = Instant.parse("2026-12-11T15:00:00Z")

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .background(MohamedLoversPalette.SkyTop)
                        .padding(12.dp),
                ) {
                    LeaderboardCard(
                        topPlayers = top,
                        selfEntry = null,
                        selfInTop = true,
                        isDaily = false,
                        isSwitching = false,
                        roundScoreMaskActive = true,
                        roundEndInstant = roundEnd,
                        onToggleLeaderboardType = {},
                        isPremium = true,
                    )
                }
            }
        }
        waitForIdle()

        onNodeWithText("النتائج مخفية في آخر", substring = true).assertIsDisplayed()
        onNodeWithText("15016").assertDoesNotExist()
        onNodeWithText("3600").assertDoesNotExist()
        onAllNodesWithText("•••")[0].assertIsDisplayed()
        onNodeWithText("3727").assertIsDisplayed()

        val view = activity!!.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val outDir = File(repoRoot(), "docs/screenshots/round-mask")
        outDir.mkdirs()
        File(outDir, "leaderboard-masked.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
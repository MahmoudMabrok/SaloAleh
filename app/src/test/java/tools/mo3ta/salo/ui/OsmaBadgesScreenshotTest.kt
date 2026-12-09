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
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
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
import tools.mo3ta.salo.domain.OSMA_BADGE_CATALOG
import tools.mo3ta.salo.domain.OsmaBadgeId
import tools.mo3ta.salo.presentation.MohamedLoversLeaderboardEntry
import tools.mo3ta.salo.ui.components.LeaderboardCard
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1600dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class OsmaBadgesScreenshotTest {

    @Test
    fun achievements_tab_osma_section_top() = runAndroidComposeUiTest<ComponentActivity> {
        val viewModel = AchievementsOsmaScreenshotSeeds.viewModel()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .fillMaxSize()
                        .background(MohamedLoversPalette.DeepBlue),
                ) {
                    AchievementsScreen(onBack = {}, showBackButton = false, viewModel = viewModel)
                }
            }
        }
        waitForIdle()
        onNodeWithText("أوسمة التشجيع", substring = true).assertIsDisplayed()
        saveShot(activity!!, "achievements_osma_top")
    }

    @Test
    fun achievements_tab_scrolled_sections() = runAndroidComposeUiTest<ComponentActivity> {
        val viewModel = AchievementsOsmaScreenshotSeeds.viewModel()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .width(411.dp)
                        .fillMaxSize()
                        .background(MohamedLoversPalette.DeepBlue),
                ) {
                    AchievementsScreen(onBack = {}, showBackButton = false, viewModel = viewModel)
                }
            }
        }
        waitForIdle()
        onNodeWithText("شارات التحديات", substring = true).performScrollTo()
        waitForIdle()
        saveShot(activity!!, "achievements_osma_challenges")
        onNodeWithText("شارات المراكز", substring = true).performScrollTo()
        waitForIdle()
        saveShot(activity!!, "achievements_osma_ranks")
    }

    @Test
    fun osma_unlock_dialog_renders() = runAndroidComposeUiTest<ComponentActivity> {
        val def = OSMA_BADGE_CATALOG.first { it.id == OsmaBadgeId.STREAK_SALAWAT_7 }
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                OsmaBadgeUnlockDialogContent(definition = def, onDismiss = {})
            }
        }
        waitForIdle()
        saveShot(activity!!, "osma_unlock_dialog")
    }

    @Test
    fun leaderboard_self_row_shows_osma_emoji() = runAndroidComposeUiTest<ComponentActivity> {
        val self = MohamedLoversLeaderboardEntry(
            rank = 5,
            displayTag = "EG • أنا",
            totalCount = 12_000,
            isCurrentUser = true,
            uid = "me",
            osmaBadgeEmoji = "🌿",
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
                        topPlayers = listOf(self),
                        selfEntry = null,
                        selfInTop = true,
                        isDaily = false,
                        isSwitching = false,
                        onToggleLeaderboardType = {},
                        isPremium = true,
                    )
                }
            }
        }
        waitForIdle()
        saveShot(activity!!, "osma_leaderboard_self_badge")
    }

    private fun saveShot(activity: ComponentActivity, name: String) {
        runCatching {
            val view = activity.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            File("build/screenshots/$name.png")
                .apply { parentFile?.mkdirs() }
                .outputStream()
                .use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
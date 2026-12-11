package tools.mo3ta.salo.ui.league

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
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
import tools.mo3ta.salo.data.league.LeagueMembersLayout
import tools.mo3ta.salo.data.league.LeagueSeedRepository
import tools.mo3ta.salo.domain.league.LeagueZone
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class LeaguesPrototypeScreenshotTest {

    private val standing = LeagueSeedRepository.realisticScreenshotStanding()

    @Test
    fun leagueCard_coexistsWithGlobalLeaderboard() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1200.dp)
                        .background(MohamedLoversPalette.SkyTop),
                ) {
                    LeaguesInfoSheetCoexistencePanel()
                }
            }
        }
        waitForIdle()
        onNodeWithText("المستوى", substring = true).assertIsDisplayed()
        onNodeWithText("المتصدرون", substring = true).assertIsDisplayed()
        snapshotPng(activity!!, "leagues_info_sheet_coexistence.png")
    }

    @Test
    fun league_sections_list_masked() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    LeagueDetailScreen(
                        standing = standing,
                        onBack = {},
                        roundScoreMaskActive = true,
                        screenshotOptions = LeagueDetailScreenshotOptions(layout = LeagueMembersLayout.LIST),
                    )
                }
            }
        }
        waitForIdle()
        snapshotPng(activity!!, "league_detail_masked.png")
    }

    @Test
    fun league_sections_list() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    LeagueDetailScreen(
                        standing = standing,
                        onBack = {},
                        screenshotOptions = LeagueDetailScreenshotOptions(layout = LeagueMembersLayout.LIST),
                    )
                }
            }
        }
        mainClock.advanceTimeBy(700)
        waitForIdle()
        onNodeWithText("منطقة الأمان", substring = true).assertIsDisplayed()
        onNodeWithText("أنت", substring = true).assertIsDisplayed()
        snapshotPng(activity!!, "league_sections.png")
    }

    @Test
    fun league_sections_promotion_expanded() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    LeagueDetailScreen(
                        standing = standing,
                        onBack = {},
                        screenshotOptions = LeagueDetailScreenshotOptions(
                            layout = LeagueMembersLayout.LIST,
                            pinnedExpandedZones = setOf(LeagueZone.Promotion),
                        ),
                    )
                }
            }
        }
        mainClock.advanceTimeBy(900)
        waitForIdle()
        onNodeWithText("منطقة الصعود", substring = true).assertIsDisplayed()
        onNodeWithText("يوسف", substring = true).assertIsDisplayed()
        snapshotPng(activity!!, "league_sections_promotion_expanded.png")
    }

    @Test
    fun league_sections_grid() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    LeagueDetailScreen(
                        standing = standing,
                        onBack = {},
                        screenshotOptions = LeagueDetailScreenshotOptions(layout = LeagueMembersLayout.GRID),
                    )
                }
            }
        }
        mainClock.advanceTimeBy(700)
        waitForIdle()
        snapshotPng(activity!!, "league_sections_grid.png")
    }

    @Test
    fun league_list_scrolledToRelegationZone() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    LeagueDetailScreen(
                        standing = standing,
                        onBack = {},
                        initialScroll = LeagueDetailInitialScroll.Bottom,
                        screenshotOptions = LeagueDetailScreenshotOptions(
                            layout = LeagueMembersLayout.LIST,
                            pinnedExpandedZones = setOf(LeagueZone.Relegation),
                        ),
                    )
                }
            }
        }
        mainClock.advanceTimeBy(900)
        waitForIdle()
        onNodeWithText("منطقة الهبوط", substring = true).assertIsDisplayed()
        onNodeWithText("سليم", substring = true).assertIsDisplayed()
        snapshotPng(activity!!, "league_list_bottom.png")
    }

    @Test
    fun league_infoDialog() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    LeagueDetailScreen(
                        standing = standing,
                        onBack = {},
                        screenshotOptions = LeagueDetailScreenshotOptions(layout = LeagueMembersLayout.LIST),
                    )
                    LeagueInfoDialogScreenshotFrame(standing = standing)
                }
            }
        }
        waitForIdle()
        onNodeWithText("كيف تعمل المستويات", substring = true).assertIsDisplayed()
        onNodeWithText("الجميع في مستواك", substring = true).assertIsDisplayed()
        onNodeWithText("مستوى البركة", substring = true).assertIsDisplayed()
        snapshotPng(activity!!, "league_info.png")
    }

    @Test
    fun league_memberDetailDialog() = runAndroidComposeUiTest<ComponentActivity> {
        val rank = 3
        val member = standing.members[rank - 1]
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    LeagueDetailScreen(
                        standing = standing,
                        onBack = {},
                        screenshotOptions = LeagueDetailScreenshotOptions(layout = LeagueMembersLayout.LIST),
                    )
                    LeagueMemberDetailScreenshotFrame(
                        rank = rank,
                        member = member,
                        zone = LeagueZone.Promotion,
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("تفاصيل اللاعب", substring = true).assertIsDisplayed()
        snapshotPng(activity!!, "league_member_dialog.png")
    }

    @Test
    fun league_coachMark_step1() = coachMarkShot(0, "league_tooltip_1.png")

    @Test
    fun league_coachMark_step2() = coachMarkShot(1, "league_tooltip_2.png")

    @Test
    fun league_coachMark_step3() = coachMarkShot(2, "league_tooltip_3.png")

    @Test
    fun league_coachMark_step4() = coachMarkShot(3, "league_tooltip_4.png")

    private fun coachMarkShot(step: Int, fileName: String) = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    LeagueDetailScreen(
                        standing = standing,
                        onBack = {},
                        screenshotOptions = LeagueDetailScreenshotOptions(
                            layout = LeagueMembersLayout.LIST,
                            coachMarkStep = step,
                        ),
                    )
                }
            }
        }
        mainClock.advanceTimeBy(if (step >= 2) 900 else 700)
        waitForIdle()
        onNodeWithTag("league_coach_overlay").assertIsDisplayed()
        if (step == 0) {
            onNodeWithText("مستوى الفضة", substring = true).assertIsDisplayed()
        }
        if (step == 1) {
            onNodeWithText("منطقة الصعود", substring = true).assertIsDisplayed()
        }
        if (step == 3) {
            onNodeWithText("تخطي", substring = true).assertIsDisplayed()
        }
        snapshotPng(activity!!, fileName)
    }
}

private fun snapshotPng(activity: ComponentActivity, fileName: String) {
    runCatching {
        val view = activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        File("build/screenshots/$fileName")
            .apply { parentFile?.mkdirs() }
            .outputStream()
            .use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
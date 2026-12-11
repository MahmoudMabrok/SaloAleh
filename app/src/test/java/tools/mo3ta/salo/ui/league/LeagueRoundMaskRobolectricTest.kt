package tools.mo3ta.salo.ui.league

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.league.LeagueMembersLayout
import tools.mo3ta.salo.data.league.LeagueSeedRepository
import tools.mo3ta.salo.domain.league.LeagueZone
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "ar-w411dp-h1400dp-xhdpi")
@OptIn(ExperimentalTestApi::class)
class LeagueRoundMaskRobolectricTest {

    private val standing = LeagueSeedRepository.realisticScreenshotStanding()

    @Test
    fun maskActive_hidesOtherMembers_weeklyScores() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    LeagueMembersSection(
                        standing = standing,
                        layout = LeagueMembersLayout.LIST,
                        roundScoreMaskActive = true,
                        expandedZones = setOf(LeagueZone.Promotion, LeagueZone.Safe, LeagueZone.Relegation),
                        onToggleZone = {},
                        highlightCoachYou = false,
                        onMemberClick = { _, _, _ -> },
                    )
                }
            }
        }
        waitForIdle()
        onAllNodesWithText("•••").assertCountEquals(standing.groupSize - 1)
        onAllNodesWithTag("league_member_weekly_score", useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    fun maskInactive_showsWeeklyScores() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.fillMaxSize().background(MohamedLoversPalette.SkyTop)) {
                    LeagueMembersSection(
                        standing = standing,
                        layout = LeagueMembersLayout.LIST,
                        roundScoreMaskActive = false,
                        expandedZones = setOf(LeagueZone.Safe),
                        onToggleZone = {},
                        highlightCoachYou = false,
                        onMemberClick = { _, _, _ -> },
                    )
                }
            }
        }
        waitForIdle()
        // Safe zone: ranks 6..25 (20 members), all scores visible when mask is off.
        onAllNodesWithTag("league_member_weekly_score", useUnmergedTree = true).assertCountEquals(20)
    }
}
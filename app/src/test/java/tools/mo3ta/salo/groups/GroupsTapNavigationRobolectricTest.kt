package tools.mo3ta.salo.groups

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupMemberRow
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.domain.GroupsLeaderboardEntry
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import tools.mo3ta.salo.presentation.GroupDetailUiState
import tools.mo3ta.salo.presentation.GroupsHubFilter
import tools.mo3ta.salo.presentation.GroupsListUiState
import tools.mo3ta.salo.ui.groups.GroupDetailPreviewBody
import tools.mo3ta.salo.ui.groups.GroupsListContent

/**
 * Mirrors the groups overlay branches in [tools.mo3ta.salo.App] for navigation regression tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class)
@OptIn(ExperimentalTestApi::class)
class GroupsTapNavigationRobolectricTest {

    private val weekTotalTarget = 9_800
    private val weekTotalMine = 4_845

    private val hubLeaderboard = GroupsLeaderboardSnapshot(
        entries = listOf(
            GroupsLeaderboardEntry("g-mine", "المحبون", 4, weekTotalMine, 1),
            GroupsLeaderboardEntry("g-target", "صل على رسول الله", 3, weekTotalTarget, 2),
        ),
    )

    private val detailById = mapOf(
        "g-mine" to FriendGroupDetail(
            id = "g-mine",
            name = "المحبون",
            inviteCode = "MINE0001",
            memberCount = 4,
            isOwner = true,
            viewerIsMember = true,
            totals = GroupTotals(today = 335, week = weekTotalMine, allTime = 50_000),
            viewerUid = "viewer",
            period = GroupLeaderboardPeriod.WEEK.wire,
            inviteUrl = "https://example.com/mine",
            members = listOf(
                FriendGroupMemberRow("viewer", "محمود", todayCount = 335, weekCount = weekTotalMine, allTimeCount = 10_000, rank = 1),
            ),
        ),
        "g-target" to FriendGroupDetail(
            id = "g-target",
            name = "صل على رسول الله",
            inviteCode = "",
            memberCount = 3,
            isOwner = false,
            viewerIsMember = false,
            totals = GroupTotals(today = 120, week = weekTotalTarget, allTime = 12_000),
            viewerUid = "viewer",
            period = GroupLeaderboardPeriod.WEEK.wire,
            inviteUrl = "",
            members = listOf(
                FriendGroupMemberRow("1", "أحمد", todayCount = 40, weekCount = 5_000, allTimeCount = 5_000, rank = 1),
            ),
        ),
    )

    @Test
    fun tapHubRow_opensGroupDetail() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GroupsNavHarness(initialInviteCode = null)
            }
        }
        waitForIdle()
        onNodeWithTag("groups_list_screen").assertIsDisplayed()
        onNodeWithTag("groups_hub_row_g-target").performClick()
        waitForIdle()
        onNodeWithTag("group_detail_screen").assertIsDisplayed()
        onNodeWithTag("group_detail_title_g-target").assertIsDisplayed()
    }

    @Test
    fun tapNonOwnGroupInAllTab_showsThatGroupsDetail_notOwnGroup() =
        runAndroidComposeUiTest<ComponentActivity> {
            setContent {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    GroupsNavHarness(initialInviteCode = null)
                }
            }
            waitForIdle()
            onNodeWithTag("groups_hub_row_g-mine").performClick()
            waitForIdle()
            onNodeWithTag("group_detail_title_g-mine").assertIsDisplayed()
            onNodeWithTag("group_detail_back").performClick()
            waitForIdle()
            onNodeWithTag("groups_hub_row_g-target").performClick()
            waitForIdle()
            onNodeWithTag("group_detail_title_g-target").assertIsDisplayed()
            onNodeWithTag("group_detail_title_g-mine").assertDoesNotExist()
        }

    @Test
    fun maskActive_hidesOtherGroupHubScore_showsOwn() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GroupsNavHarness(initialInviteCode = null, roundScoreMaskActive = true)
            }
        }
        waitForIdle()
        onNodeWithTag("groups_hub_row_score_g-mine", useUnmergedTree = true).assertTextEquals("4,845")
        onNodeWithTag("groups_hub_row_score_g-target", useUnmergedTree = true).assertTextEquals("•••")
    }

    @Test
    fun maskActive_todayTab_hidesOtherMemberTodayScores_showsOwn() =
        runAndroidComposeUiTest<ComponentActivity> {
            val detail = detailById["g-mine"]!!.copy(
                totals = GroupTotals(today = 375, week = weekTotalMine, allTime = 50_000),
                members = listOf(
                    FriendGroupMemberRow(
                        "other",
                        "أحمد",
                        todayCount = 40,
                        weekCount = 500,
                        allTimeCount = 1_000,
                        rank = 1,
                    ),
                    FriendGroupMemberRow(
                        "viewer",
                        "محمود",
                        todayCount = 335,
                        weekCount = weekTotalMine,
                        allTimeCount = 10_000,
                        rank = 2,
                    ),
                ),
            )
            setContent {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = detail,
                            period = GroupLeaderboardPeriod.TODAY,
                            roundScoreMaskActive = true,
                        ),
                    )
                }
            }
            waitForIdle()
            onNodeWithTag("group_detail_total", useUnmergedTree = true).assertTextEquals("375")
            onAllNodesWithText("•••", useUnmergedTree = true).assertCountEquals(1)
            onNodeWithTag("group_detail_members_list").performScrollToNode(hasText("335"))
            onNodeWithText("335", useUnmergedTree = true).assertIsDisplayed()
        }

    @Test
    fun maskActive_todayTab_masksGroupTotalForSpectator() =
        runAndroidComposeUiTest<ComponentActivity> {
            setContent {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = detailById["g-target"]!!,
                            period = GroupLeaderboardPeriod.TODAY,
                            roundScoreMaskActive = true,
                        ),
                    )
                }
            }
            waitForIdle()
            onNodeWithTag("group_detail_total", useUnmergedTree = true).assertTextEquals("•••")
            onNodeWithText("120", useUnmergedTree = true).assertDoesNotExist()
            onNodeWithText("40", useUnmergedTree = true).assertDoesNotExist()
        }

    @Test
    fun maskInactive_showsAllHubScores() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GroupsNavHarness(initialInviteCode = null, roundScoreMaskActive = false)
            }
        }
        waitForIdle()
        onNodeWithTag("groups_hub_row_score_g-target", useUnmergedTree = true).assertTextEquals("9,800")
    }

    @Test
    fun hubCardWeekTotal_matchesDetailDefaultWeekTotal() =
        runAndroidComposeUiTest<ComponentActivity> {
            setContent {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    GroupsNavHarness(initialInviteCode = null)
                }
            }
            waitForIdle()
            val expected = "4,845"
        onNodeWithTag("groups_hub_row_score_g-mine", useUnmergedTree = true).assertTextEquals(expected)
        onNodeWithTag("groups_hub_row_g-mine").performClick()
        waitForIdle()
        onNodeWithTag("group_detail_total", useUnmergedTree = true).assertTextEquals(expected)
        }

    @Test
    fun nonMemberDetail_hidesInviteAndActions() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GroupsNavHarness(initialInviteCode = null)
            }
        }
        waitForIdle()
        onNodeWithTag("groups_hub_row_g-target").performClick()
        waitForIdle()
        onNodeWithTag("group_detail_total", useUnmergedTree = true).assertTextEquals("9,800")
        onNodeWithTag("group_invite_row").assertDoesNotExist()
        onNodeWithTag("group_detail_actions").assertDoesNotExist()
    }

    @Test
    fun lateInviteCode_doesNotPopOpenGroupDetail() = runAndroidComposeUiTest<ComponentActivity> {
        var inviteCode by mutableStateOf<String?>(null)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GroupsNavHarness(
                    groupInviteCode = inviteCode,
                    initialInviteCode = null,
                )
            }
        }
        waitForIdle()
        onNodeWithTag("groups_hub_row_g-target").performClick()
        waitForIdle()
        onNodeWithTag("group_detail_screen").assertIsDisplayed()
        inviteCode = "ABCDEFGH"
        waitForIdle()
        onNodeWithTag("group_detail_screen").assertIsDisplayed()
    }

    @Test
    fun backFromDetail_returnsToHubList() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GroupsNavHarness(initialInviteCode = null)
            }
        }
        waitForIdle()
        onNodeWithTag("groups_hub_row_g-target").performClick()
        waitForIdle()
        onNodeWithTag("group_detail_screen").assertIsDisplayed()
        onNodeWithTag("group_detail_back").performClick()
        waitForIdle()
        onNodeWithTag("groups_list_screen").assertIsDisplayed()
        onNodeWithTag("group_detail_screen").assertDoesNotExist()
    }

    @Composable
    private fun GroupsNavHarness(
        groupInviteCode: String? = null,
        roundScoreMaskActive: Boolean = false,
        @Suppress("UNUSED_PARAMETER") initialInviteCode: String? = null,
    ) {
        var showMyGroups by remember { mutableStateOf(true) }
        var openGroupId by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(groupInviteCode) {
            if (!groupInviteCode.isNullOrBlank()) {
                showMyGroups = true
            }
        }

        when {
            showMyGroups && openGroupId != null -> {
                val detail = detailById[openGroupId]
                key(openGroupId) {
                    GroupDetailPreviewBody(
                        state = GroupDetailUiState(
                            loading = false,
                            detail = detail,
                            period = GroupLeaderboardPeriod.WEEK,
                            roundScoreMaskActive = roundScoreMaskActive,
                        ),
                        onBack = { openGroupId = null },
                    )
                }
            }
            showMyGroups -> {
                GroupsListContent(
                    state = GroupsListUiState(
                        loading = false,
                        hubFilter = GroupsHubFilter.ALL,
                        myGroupIds = setOf("g-mine"),
                        leaderboard = hubLeaderboard,
                        roundScoreMaskActive = roundScoreMaskActive,
                    ),
                    onBack = { showMyGroups = false },
                    onOpenGroup = { openGroupId = it },
                    onRefresh = {},
                    onCreate = {},
                    onJoin = {},
                    onDismissDialogs = {},
                    onDraftName = {},
                    onDraftCode = {},
                    onSubmitCreate = {},
                    onSubmitJoin = {},
                    onHubFilter = {},
                )
            }
        }
    }
}
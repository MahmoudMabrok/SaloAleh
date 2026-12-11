package tools.mo3ta.salo.groups

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.domain.GroupsLeaderboardEntry
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import tools.mo3ta.salo.presentation.GroupsHubFilter
import tools.mo3ta.salo.presentation.GroupsListUiState
import tools.mo3ta.salo.ui.groups.GroupDetailPreviewBody
import tools.mo3ta.salo.ui.groups.GroupsListContent
import tools.mo3ta.salo.presentation.GroupDetailUiState
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.domain.FriendGroupMemberRow

/**
 * Mirrors the groups overlay branches in [tools.mo3ta.salo.App] for navigation regression tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class)
@OptIn(ExperimentalTestApi::class)
class GroupsTapNavigationRobolectricTest {

  private val hubLeaderboard = GroupsLeaderboardSnapshot(
      entries = listOf(
          GroupsLeaderboardEntry("g-target", "مجموعة الهدف", 4, 9_800, 1),
          GroupsLeaderboardEntry("g-other", "مجموعة أخرى", 3, 4_100, 2),
      ),
  )

  private val sampleDetail = FriendGroupDetail(
      id = "g-target",
      name = "مجموعة الهدف",
      inviteCode = "ABCDEFGH",
      memberCount = 4,
      isOwner = false,
      totals = GroupTotals(today = 100, week = 1_000, allTime = 10_000),
      viewerUid = "viewer",
      period = GroupLeaderboardPeriod.TODAY.wire,
      inviteUrl = "https://example.com",
      members = listOf(
          FriendGroupMemberRow("1", "أحمد", todayCount = 50, weekCount = 500, allTimeCount = 5_000, rank = 1),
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
              GroupDetailPreviewBody(
                  state = GroupDetailUiState(loading = false, detail = sampleDetail),
                  onBack = { openGroupId = null },
              )
          }
          showMyGroups -> {
              GroupsListContent(
                  state = GroupsListUiState(
                      loading = false,
                      hubFilter = GroupsHubFilter.ALL,
                      myGroupIds = setOf("g-mine"),
                      leaderboard = hubLeaderboard,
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
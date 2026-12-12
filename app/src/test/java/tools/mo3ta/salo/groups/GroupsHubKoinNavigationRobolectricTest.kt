package tools.mo3ta.salo.groups

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runAndroidComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.koin.core.context.loadKoinModules
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.groups.FriendGroups
import tools.mo3ta.salo.data.groups.FriendGroupsSessionCache
import tools.mo3ta.salo.data.groups.SessionCachedFriendGroups
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupMemberRow
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsLeaderboardEntry
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import tools.mo3ta.salo.ui.groups.GroupDetailScreen
import tools.mo3ta.salo.ui.groups.GroupsListScreen
import org.koin.dsl.module

/**
 * End-to-end hub row tap -> [GroupDetailScreen] with real Koin [GroupDetailViewModel] and
 * [SessionCachedFriendGroups] (session cache warmed like a normal app launch).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class)
@OptIn(ExperimentalTestApi::class)
class GroupsHubKoinNavigationRobolectricTest {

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

    private val fakeDelegate = object : FriendGroups {
        val loadGroupCalls = mutableListOf<String>()

        override suspend fun loadMyGroups(): Result<List<FriendGroupSummary>> =
            Result.success(
                listOf(
                    FriendGroupSummary(id = "g-mine", name = "المحبون", memberCount = 4),
                ),
            )

        override suspend fun loadGroupsLeaderboard(): Result<GroupsLeaderboardSnapshot> =
            Result.success(hubLeaderboard)

        override suspend fun loadWeeklyGroupChampion(): Result<GroupWeeklyChampion?> =
            Result.success(null)

        override suspend fun loadGroup(
            groupId: String,
            period: GroupLeaderboardPeriod,
            weekRankAmong: Int?,
        ): Result<FriendGroupDetail> {
            loadGroupCalls.add(groupId)
            val detail = detailById[groupId] ?: return Result.failure(IllegalArgumentException("unknown $groupId"))
            return Result.success(detail.copy(period = period.wire))
        }

        override suspend fun create(name: String): Result<FriendGroupSummary> =
            Result.failure(UnsupportedOperationException())

        override suspend fun join(code: String): Result<FriendGroupSummary> =
            Result.failure(UnsupportedOperationException())

        override suspend fun rename(groupId: String, name: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun leave(groupId: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun removeMember(groupId: String, targetUid: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun deleteGroup(groupId: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun loadMyPendingJoinRequestGroupId(): Result<String?> =
            Result.success(null)

        override suspend fun loadJoinRequestContext(groupId: String) =
            Result.success(tools.mo3ta.salo.domain.GroupJoinRequestContext())

        override suspend fun submitJoinRequest(groupId: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun cancelJoinRequest(groupId: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun acceptJoinRequest(groupId: String, requesterUid: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())

        override suspend fun rejectJoinRequest(groupId: String, requesterUid: String): Result<Unit> =
            Result.failure(UnsupportedOperationException())
    }

    @Before
    fun overrideFriendGroupsWithSessionCache() {
        val sessionCache = FriendGroupsSessionCache()
        loadKoinModules(
            module {
                single<FriendGroups> {
                    SessionCachedFriendGroups(fakeDelegate, sessionCache)
                }
            },
        )
        runBlocking {
            val groups = GlobalContext.get().get<FriendGroups>()
            groups.loadMyGroups()
            groups.loadGroupsLeaderboard()
            groups.loadGroup("g-mine", GroupLeaderboardPeriod.WEEK)
            groups.loadGroup("g-target", GroupLeaderboardPeriod.WEEK)
        }
        fakeDelegate.loadGroupCalls.clear()
    }

    @Test
    fun tapOtherGroupAfterOwnGroup_showsOtherGroupsName_notStaleViewModel() =
        runAndroidComposeUiTest<ComponentActivity> {
            setContent {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    var openGroupId by remember { mutableStateOf<String?>(null) }
                    if (openGroupId == null) {
                        GroupsListScreen(
                            onBack = {},
                            onOpenGroup = { openGroupId = it },
                        )
                    } else {
                        GroupDetailScreen(
                            groupId = openGroupId!!,
                            onBack = { openGroupId = null },
                            onDeleted = { openGroupId = null },
                        )
                    }
                }
            }
            waitForIdle()
            onNodeWithTag("groups_list_screen").assertIsDisplayed()
            onNodeWithTag("groups_hub_row_g-mine").performClick()
            waitForIdle()
            onNodeWithTag("group_detail_title_g-mine").assertTextEquals("المحبون")
            onNodeWithTag("group_detail_back").performClick()
            waitForIdle()
            onNodeWithTag("groups_hub_row_g-target").performClick()
            waitForIdle()
            onNodeWithTag("group_detail_title_g-target").assertIsDisplayed()
            onNodeWithTag("group_detail_title_g-target").assertTextEquals("صل على رسول الله")
        }
}
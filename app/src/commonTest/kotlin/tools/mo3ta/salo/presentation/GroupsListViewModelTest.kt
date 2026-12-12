package tools.mo3ta.salo.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import tools.mo3ta.salo.data.groups.FriendGroups
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.GroupJoinRequestContext
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GroupsListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun submitCreate_emitsOpenDetail() = runTest {
        val fake = RecordingFriendGroups()
        val vm = GroupsListViewModel(fake, testRoundScoreMaskGate(maskWindowActive = false))
        val events = mutableListOf<GroupsOpenDetail>()
        backgroundScope.launch { vm.openDetail.collect { events.add(it) } }
        advanceUntilIdle()

        vm.openCreate()
        vm.onDraftNameChange("أهل الصلاة")
        vm.submitCreate()
        advanceUntilIdle()

        assertEquals(listOf(GroupsOpenDetail("created-id")), events)
    }

    @Test
    fun submitJoin_emitsOpenDetail() = runTest {
        val fake = RecordingFriendGroups()
        val vm = GroupsListViewModel(fake, testRoundScoreMaskGate(maskWindowActive = false))
        val events = mutableListOf<GroupsOpenDetail>()
        backgroundScope.launch { vm.openDetail.collect { events.add(it) } }
        advanceUntilIdle()

        vm.openJoin()
        vm.onDraftCodeChange("ABCDEFGH")
        vm.submitJoin()
        advanceUntilIdle()

        assertEquals(listOf(GroupsOpenDetail("joined-id")), events)
    }

    private class RecordingFriendGroups : FriendGroups {
        override suspend fun loadMyGroups(): Result<List<FriendGroupSummary>> =
            Result.success(emptyList())

        override suspend fun create(name: String): Result<FriendGroupSummary> =
            Result.success(
                FriendGroupSummary(
                    id = "created-id",
                    name = name,
                    totals = GroupTotals(),
                ),
            )

        override suspend fun join(code: String): Result<FriendGroupSummary> =
            Result.success(
                FriendGroupSummary(
                    id = "joined-id",
                    name = "Joined",
                    totals = GroupTotals(),
                ),
            )

        override suspend fun loadGroup(
            groupId: String,
            period: GroupLeaderboardPeriod,
            weekRankAmong: Int?,
        ): Result<FriendGroupDetail> = Result.failure(IllegalStateException("unused"))

        override suspend fun rename(groupId: String, name: String): Result<Unit> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun leave(groupId: String): Result<Unit> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun removeMember(groupId: String, targetUid: String): Result<Unit> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun deleteGroup(groupId: String): Result<Unit> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun loadGroupsLeaderboard(): Result<GroupsLeaderboardSnapshot> =
            Result.success(GroupsLeaderboardSnapshot())

        override suspend fun loadWeeklyGroupChampion(): Result<GroupWeeklyChampion?> =
            Result.success(null)

        override suspend fun loadMyPendingJoinRequestGroupId(): Result<String?> =
            Result.success(null)

        override suspend fun loadJoinRequestContext(groupId: String): Result<GroupJoinRequestContext> =
            Result.success(GroupJoinRequestContext())

        override suspend fun submitJoinRequest(groupId: String): Result<Unit> =
            Result.success(Unit)

        override suspend fun cancelJoinRequest(groupId: String): Result<Unit> =
            Result.success(Unit)

        override suspend fun acceptJoinRequest(groupId: String, requesterUid: String): Result<Unit> =
            Result.success(Unit)

        override suspend fun rejectJoinRequest(groupId: String, requesterUid: String): Result<Unit> =
            Result.success(Unit)
    }
}
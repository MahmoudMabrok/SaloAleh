package tools.mo3ta.salo.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import tools.mo3ta.salo.data.groups.FriendGroups
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupJoinRequest
import tools.mo3ta.salo.domain.GroupJoinRequestContext
import tools.mo3ta.salo.domain.GroupJoinRequestViewerState
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsException
import tools.mo3ta.salo.domain.GroupsFailure
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GroupDetailViewModelJoinRequestTest {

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
    fun submitJoinRequest_movesViewerToPending() = runTest {
        val fake = JoinRequestFake()
        val vm = GroupDetailViewModel(fake, testRoundScoreMaskGate(false), "g1")
        advanceUntilIdle()

        vm.submitJoinRequest()
        advanceUntilIdle()

        assertEquals(GroupJoinRequestViewerState.Pending, vm.state.value.joinRequests.viewerState)
        assertEquals(GroupsJoinRequestNotice.Sent, vm.state.value.joinRequestNotice)
        assertTrue(fake.submitCalls.contains("g1"))
    }

    @Test
    fun acceptJoinRequest_refreshesDetail() = runTest {
        val fake = JoinRequestFake()
        fake.pendingForOwner = listOf(
            GroupJoinRequest(uid = "req1", displayName = "زائر"),
        )
        val vm = GroupDetailViewModel(fake, testRoundScoreMaskGate(false), "g1")
        advanceUntilIdle()

        vm.acceptJoinRequest("req1")
        advanceUntilIdle()

        assertEquals(1, fake.acceptCalls.size)
        assertTrue(fake.loadGroupCalls >= 2)
    }

    @Test
    fun acceptJoinRequest_surfacesStaleFailure() = runTest {
        val fake = JoinRequestFake()
        fake.acceptResult = Result.failure(GroupsException(GroupsFailure.JoinRequestStale))
        val vm = GroupDetailViewModel(fake, testRoundScoreMaskGate(false), "g1")
        advanceUntilIdle()

        vm.acceptJoinRequest("req1")
        advanceUntilIdle()

        assertEquals(GroupsFailure.JoinRequestStale, vm.state.value.toast)
    }

    private class JoinRequestFake : FriendGroups {
        var submitCalls = mutableListOf<String>()
        var acceptCalls = mutableListOf<String>()
        var loadGroupCalls = 0
        var pendingForOwner: List<GroupJoinRequest> = emptyList()
        var viewerState: GroupJoinRequestViewerState = GroupJoinRequestViewerState.CanRequest
        var acceptResult: Result<Unit> = Result.success(Unit)

        private val detail = FriendGroupDetail(
            id = "g1",
            name = "فريق",
            totals = GroupTotals(),
            viewerUid = "viewer",
            isOwner = true,
            viewerIsMember = false,
        )

        override suspend fun loadMyGroups(): Result<List<FriendGroupSummary>> =
            Result.success(emptyList())

        override suspend fun create(name: String): Result<FriendGroupSummary> =
            Result.failure(IllegalStateException())

        override suspend fun join(code: String): Result<FriendGroupSummary> =
            Result.failure(IllegalStateException())

        override suspend fun loadGroup(
            groupId: String,
            period: GroupLeaderboardPeriod,
            weekRankAmong: Int?,
        ): Result<FriendGroupDetail> {
            loadGroupCalls++
            return Result.success(detail.copy(period = period.wire, viewerIsMember = viewerState == GroupJoinRequestViewerState.Hidden))
        }

        override suspend fun rename(groupId: String, name: String): Result<Unit> =
            Result.failure(IllegalStateException())

        override suspend fun leave(groupId: String): Result<Unit> =
            Result.failure(IllegalStateException())

        override suspend fun removeMember(groupId: String, targetUid: String): Result<Unit> =
            Result.failure(IllegalStateException())

        override suspend fun deleteGroup(groupId: String): Result<Unit> =
            Result.failure(IllegalStateException())

        override suspend fun loadGroupsLeaderboard(): Result<GroupsLeaderboardSnapshot> =
            Result.success(GroupsLeaderboardSnapshot())

        override suspend fun loadWeeklyGroupChampion(): Result<GroupWeeklyChampion?> =
            Result.success(null)

        override suspend fun loadMyPendingJoinRequestGroupId(): Result<String?> =
            Result.success(null)

        override suspend fun loadJoinRequestContext(groupId: String): Result<GroupJoinRequestContext> =
            Result.success(
                GroupJoinRequestContext(
                    viewerState = viewerState,
                    pendingRequests = pendingForOwner,
                ),
            )

        override suspend fun submitJoinRequest(groupId: String): Result<Unit> {
            submitCalls.add(groupId)
            viewerState = GroupJoinRequestViewerState.Pending
            return Result.success(Unit)
        }

        override suspend fun cancelJoinRequest(groupId: String): Result<Unit> {
            viewerState = GroupJoinRequestViewerState.CanRequest
            return Result.success(Unit)
        }

        override suspend fun acceptJoinRequest(groupId: String, requesterUid: String): Result<Unit> {
            acceptCalls.add(requesterUid)
            return acceptResult
        }

        override suspend fun rejectJoinRequest(groupId: String, requesterUid: String): Result<Unit> =
            Result.success(Unit)
    }
}
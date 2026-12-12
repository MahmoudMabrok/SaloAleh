package tools.mo3ta.salo.data.groups

import kotlinx.coroutines.test.runTest
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.GroupJoinRequestContext
import tools.mo3ta.salo.domain.FriendGroupMemberRow
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals

class SessionCachedFriendGroupsTest {

    @Test
    fun hubReads_hitNetworkOncePerResourcePerSession() = runTest {
        val counter = CountingFriendGroups()
        val cache = FriendGroupsSessionCache()
        val groups = SessionCachedFriendGroups(counter, cache)

        repeat(3) { groups.loadMyGroups() }
        repeat(3) { groups.loadGroupsLeaderboard() }
        repeat(3) { groups.loadWeeklyGroupChampion() }

        assertEquals(1, counter.myGroupsCalls)
        assertEquals(1, counter.leaderboardCalls)
        assertEquals(1, counter.championCalls)
    }

    @Test
    fun groupDetail_periodSwitch_usesSingleGroupFetch() = runTest {
        val counter = CountingFriendGroups()
        val cache = FriendGroupsSessionCache()
        val groups = SessionCachedFriendGroups(counter, cache)

        groups.loadGroup("g1", GroupLeaderboardPeriod.WEEK)
        groups.loadGroup("g1", GroupLeaderboardPeriod.TODAY)
        groups.loadGroup("g1", GroupLeaderboardPeriod.WEEK)

        assertEquals(1, counter.groupCalls)
    }

    @Test
    fun writeAction_invalidatesAndRefetchesHub() = runTest {
        val counter = CountingFriendGroups()
        val cache = FriendGroupsSessionCache()
        val groups = SessionCachedFriendGroups(counter, cache)

        groups.loadMyGroups()
        groups.create("New group")
        groups.loadMyGroups()

        assertEquals(2, counter.myGroupsCalls)
        assertEquals(1, counter.createCalls)
    }

    @Test
    fun removeMember_invalidatesOnlyThatGroup() = runTest {
        val counter = CountingFriendGroups()
        val cache = FriendGroupsSessionCache()
        val groups = SessionCachedFriendGroups(counter, cache)

        groups.loadGroup("g1", GroupLeaderboardPeriod.WEEK)
        groups.removeMember("g1", "u2")
        groups.loadGroup("g1", GroupLeaderboardPeriod.WEEK)

        assertEquals(2, counter.groupCalls)
        assertEquals(1, counter.removeMemberCalls)
        assertEquals(0, counter.myGroupsCalls)
    }

    private class CountingFriendGroups : FriendGroups {
        var myGroupsCalls = 0
        var leaderboardCalls = 0
        var championCalls = 0
        var groupCalls = 0
        var createCalls = 0
        var removeMemberCalls = 0

        private val sampleDetail = FriendGroupDetail(
            id = "g1",
            name = "G",
            totals = GroupTotals(today = 1, week = 10, allTime = 100),
            members = listOf(
                FriendGroupMemberRow("a", "A", todayCount = 1, weekCount = 10, rank = 1),
            ),
            viewerUid = "a",
        )

        override suspend fun loadMyGroups(): Result<List<FriendGroupSummary>> {
            myGroupsCalls++
            return Result.success(emptyList())
        }

        override suspend fun loadGroupsLeaderboard(): Result<GroupsLeaderboardSnapshot> {
            leaderboardCalls++
            return Result.success(GroupsLeaderboardSnapshot(rankedGroupCount = 4))
        }

        override suspend fun loadWeeklyGroupChampion(): Result<GroupWeeklyChampion?> {
            championCalls++
            return Result.success(null)
        }

        override suspend fun loadGroup(
            groupId: String,
            period: GroupLeaderboardPeriod,
            weekRankAmong: Int?,
        ): Result<FriendGroupDetail> {
            groupCalls++
            return Result.success(sampleDetail.copy(period = period.wire))
        }

        override suspend fun create(name: String): Result<FriendGroupSummary> {
            createCalls++
            return Result.success(FriendGroupSummary(id = "new", name = name))
        }

        override suspend fun join(code: String): Result<FriendGroupSummary> =
            Result.success(FriendGroupSummary(id = "joined", name = "J"))

        override suspend fun rename(groupId: String, name: String): Result<Unit> =
            Result.success(Unit)

        override suspend fun leave(groupId: String): Result<Unit> =
            Result.success(Unit)

        override suspend fun removeMember(groupId: String, targetUid: String): Result<Unit> {
            removeMemberCalls++
            return Result.success(Unit)
        }

        override suspend fun deleteGroup(groupId: String): Result<Unit> =
            Result.success(Unit)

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
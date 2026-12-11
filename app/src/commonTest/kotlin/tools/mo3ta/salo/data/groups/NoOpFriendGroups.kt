package tools.mo3ta.salo.data.groups

import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot

/** Unused in Mohamed Lovers VM tests after groups decoupled from salawat flush. */
internal object NoOpFriendGroups : FriendGroups {
    override suspend fun loadMyGroups(): Result<List<FriendGroupSummary>> =
        Result.success(emptyList())

    override suspend fun create(name: String): Result<FriendGroupSummary> =
        Result.failure(IllegalStateException("unused"))

    override suspend fun join(code: String): Result<FriendGroupSummary> =
        Result.failure(IllegalStateException("unused"))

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
}
package tools.mo3ta.salo.data.groups

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod

/** Test double — groups network is out of scope for Mohamed Lovers VM unit tests. */
object NoOpFriendGroups : FriendGroups {
    override suspend fun loadMyGroups(): Result<List<FriendGroupSummary>> =
        Result.success(emptyList())

    override suspend fun create(name: String): Result<FriendGroupSummary> =
        Result.failure(IllegalStateException("unused"))

    override suspend fun join(code: String): Result<FriendGroupSummary> =
        Result.failure(IllegalStateException("unused"))

    override suspend fun loadGroup(groupId: String, period: GroupLeaderboardPeriod): Result<FriendGroupDetail> =
        Result.failure(IllegalStateException("unused"))

    override suspend fun rename(groupId: String, name: String): Result<Unit> =
        Result.failure(IllegalStateException("unused"))

    override suspend fun leave(groupId: String): Result<Unit> =
        Result.failure(IllegalStateException("unused"))

    override suspend fun removeMember(groupId: String, targetUid: String): Result<Unit> =
        Result.failure(IllegalStateException("unused"))

    override suspend fun deleteGroup(groupId: String): Result<Unit> =
        Result.failure(IllegalStateException("unused"))

    override fun queueStatsSync(
        today: LocalDate,
        todayCount: Int,
        weekCount: Int,
        allTimeCount: Int,
        roundKey: String,
    ) = Unit

    override suspend fun flushStatsSync() = Unit
}
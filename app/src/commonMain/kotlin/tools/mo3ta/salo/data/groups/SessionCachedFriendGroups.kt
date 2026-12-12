package tools.mo3ta.salo.data.groups

import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupJoinRequestContext
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot

/**
 * [FriendGroups] decorator: at most one successful read per hub resource and per group id
 * per process, until [FriendGroupsSessionCache] is invalidated by a write.
 */
class SessionCachedFriendGroups(
    private val delegate: FriendGroups,
    private val cache: FriendGroupsSessionCache,
) : FriendGroups {

    override suspend fun loadMyGroups(): Result<List<FriendGroupSummary>> {
        cache.myGroups?.let { return Result.success(it) }
        return delegate.loadMyGroups().onSuccess { cache.myGroups = it }
    }

    override suspend fun loadGroupsLeaderboard(): Result<GroupsLeaderboardSnapshot> {
        cache.leaderboard?.let { return Result.success(it) }
        return delegate.loadGroupsLeaderboard().onSuccess { cache.leaderboard = it }
    }

    override suspend fun loadWeeklyGroupChampion(): Result<GroupWeeklyChampion?> {
        if (cache.weeklyChampionFetched) {
            return Result.success(cache.weeklyChampion)
        }
        return delegate.loadWeeklyGroupChampion().onSuccess {
            cache.weeklyChampion = it
            cache.weeklyChampionFetched = true
        }
    }

    override suspend fun loadGroup(
        groupId: String,
        period: GroupLeaderboardPeriod,
        weekRankAmong: Int?,
    ): Result<FriendGroupDetail> {
        if (cache.leaderboard == null) {
            delegate.loadGroupsLeaderboard().onSuccess { cache.leaderboard = it }
        }
        val among = weekRankAmong ?: cache.leaderboard?.rankedGroupCount?.takeIf { it > 0 }
        cache.group(groupId)?.let { entry ->
            return Result.success(entry.toDetail(period, among))
        }
        val fetched = delegate.loadGroup(groupId, GroupLeaderboardPeriod.WEEK, among)
        fetched.onSuccess { detail ->
            cache.putGroup(CachedGroupEntry.fromDetail(detail))
        }
        return fetched.map { _ ->
            cache.group(groupId)!!.toDetail(period, among)
        }
    }

    override suspend fun create(name: String): Result<FriendGroupSummary> =
        delegate.create(name).onSuccess {
            cache.invalidateHub()
            cache.invalidateGroup(it.id)
        }

    override suspend fun join(code: String): Result<FriendGroupSummary> =
        delegate.join(code).onSuccess {
            cache.invalidateHub()
            cache.invalidateGroup(it.id)
        }

    override suspend fun rename(groupId: String, name: String): Result<Unit> =
        delegate.rename(groupId, name).onSuccess {
            cache.invalidateGroup(groupId)
            cache.invalidateHub()
        }

    override suspend fun leave(groupId: String): Result<Unit> =
        delegate.leave(groupId).onSuccess {
            cache.invalidateGroup(groupId)
            cache.invalidateHub()
        }

    override suspend fun removeMember(groupId: String, targetUid: String): Result<Unit> =
        delegate.removeMember(groupId, targetUid).onSuccess {
            cache.invalidateGroup(groupId)
        }

    override suspend fun deleteGroup(groupId: String): Result<Unit> =
        delegate.deleteGroup(groupId).onSuccess {
            cache.invalidateGroup(groupId)
            cache.invalidateHub()
        }

    override suspend fun loadMyPendingJoinRequestGroupId(): Result<String?> =
        delegate.loadMyPendingJoinRequestGroupId()

    override suspend fun loadJoinRequestContext(groupId: String): Result<GroupJoinRequestContext> =
        delegate.loadJoinRequestContext(groupId)

    override suspend fun submitJoinRequest(groupId: String): Result<Unit> =
        delegate.submitJoinRequest(groupId).onSuccess {
            cache.invalidateGroup(groupId)
        }

    override suspend fun cancelJoinRequest(groupId: String): Result<Unit> =
        delegate.cancelJoinRequest(groupId).onSuccess {
            cache.invalidateGroup(groupId)
        }

    override suspend fun acceptJoinRequest(groupId: String, requesterUid: String): Result<Unit> =
        delegate.acceptJoinRequest(groupId, requesterUid).onSuccess {
            cache.invalidateGroup(groupId)
            cache.invalidateHub()
        }

    override suspend fun rejectJoinRequest(groupId: String, requesterUid: String): Result<Unit> =
        delegate.rejectJoinRequest(groupId, requesterUid).onSuccess {
            cache.invalidateGroup(groupId)
        }

}
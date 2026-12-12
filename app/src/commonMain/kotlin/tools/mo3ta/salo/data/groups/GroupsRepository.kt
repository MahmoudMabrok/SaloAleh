package tools.mo3ta.salo.data.groups

import kotlinx.coroutines.CancellationException
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupJoinRequestContext
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import tools.mo3ta.salo.domain.GroupsException
import tools.mo3ta.salo.domain.GroupsFailure
import tools.mo3ta.salo.domain.validateGroupNameInput

interface FriendGroups {
    suspend fun loadMyGroups(): Result<List<FriendGroupSummary>>
    suspend fun create(name: String): Result<FriendGroupSummary>
    suspend fun join(code: String): Result<FriendGroupSummary>
    suspend fun loadGroup(
        groupId: String,
        period: GroupLeaderboardPeriod,
        weekRankAmong: Int? = null,
    ): Result<FriendGroupDetail>
    suspend fun rename(groupId: String, name: String): Result<Unit>
    suspend fun leave(groupId: String): Result<Unit>
    suspend fun removeMember(groupId: String, targetUid: String): Result<Unit>
    suspend fun deleteGroup(groupId: String): Result<Unit>
    suspend fun loadGroupsLeaderboard(): Result<GroupsLeaderboardSnapshot>
    suspend fun loadWeeklyGroupChampion(): Result<GroupWeeklyChampion?>
    suspend fun loadMyPendingJoinRequestGroupId(): Result<String?>
    suspend fun loadJoinRequestContext(groupId: String): Result<GroupJoinRequestContext>
    suspend fun submitJoinRequest(groupId: String): Result<Unit>
    suspend fun cancelJoinRequest(groupId: String): Result<Unit>
    suspend fun acceptJoinRequest(groupId: String, requesterUid: String): Result<Unit>
    suspend fun rejectJoinRequest(groupId: String, requesterUid: String): Result<Unit>
}

class GroupsRepository(
    private val firebase: FriendGroupsFirebaseClient,
) : FriendGroups {

    override suspend fun loadMyGroups(): Result<List<FriendGroupSummary>> = guard {
        firebase.listMyGroups()
    }

    override suspend fun create(name: String): Result<FriendGroupSummary> {
        if (!validateGroupNameInput(name)) {
            return Result.failure(GroupsException(GroupsFailure.Rejected))
        }
        return guard { firebase.createGroup(name) }
    }

    override suspend fun join(code: String): Result<FriendGroupSummary> = guard {
        firebase.joinGroup(code)
    }

    override suspend fun loadGroup(
        groupId: String,
        period: GroupLeaderboardPeriod,
        weekRankAmong: Int?,
    ): Result<FriendGroupDetail> = guard {
        firebase.loadGroup(groupId, period, weekRankAmong)
    }

    override suspend fun rename(groupId: String, name: String): Result<Unit> {
        if (!validateGroupNameInput(name)) {
            return Result.failure(GroupsException(GroupsFailure.Rejected))
        }
        return guard { firebase.renameGroup(groupId, name) }
    }

    override suspend fun leave(groupId: String): Result<Unit> = guard {
        firebase.leaveGroup(groupId)
    }

    override suspend fun removeMember(groupId: String, targetUid: String): Result<Unit> = guard {
        firebase.removeMember(groupId, targetUid)
    }

    override suspend fun deleteGroup(groupId: String): Result<Unit> = guard {
        firebase.deleteGroup(groupId)
    }

    override suspend fun loadGroupsLeaderboard(): Result<GroupsLeaderboardSnapshot> = guard {
        firebase.loadGroupsLeaderboard()
    }

    override suspend fun loadWeeklyGroupChampion(): Result<GroupWeeklyChampion?> = guard {
        firebase.loadWeeklyGroupChampion()
    }

    override suspend fun loadMyPendingJoinRequestGroupId(): Result<String?> = guard {
        firebase.loadMyPendingJoinRequestGroupId()
    }

    override suspend fun loadJoinRequestContext(groupId: String): Result<GroupJoinRequestContext> = guard {
        firebase.loadJoinRequestContext(groupId)
    }

    override suspend fun submitJoinRequest(groupId: String): Result<Unit> = guard {
        firebase.submitJoinRequest(groupId)
    }

    override suspend fun cancelJoinRequest(groupId: String): Result<Unit> = guard {
        firebase.cancelJoinRequest(groupId)
    }

    override suspend fun acceptJoinRequest(groupId: String, requesterUid: String): Result<Unit> = guard {
        firebase.acceptJoinRequest(groupId, requesterUid)
    }

    override suspend fun rejectJoinRequest(groupId: String, requesterUid: String): Result<Unit> = guard {
        firebase.rejectJoinRequest(groupId, requesterUid)
    }

    private suspend fun <T> guard(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: GroupsException) {
        Result.failure(e)
    } catch (_: Throwable) {
        Result.failure(GroupsException(GroupsFailure.Unavailable))
    }
}
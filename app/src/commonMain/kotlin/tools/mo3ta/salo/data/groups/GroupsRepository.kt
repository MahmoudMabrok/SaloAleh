package tools.mo3ta.salo.data.groups

import kotlinx.coroutines.CancellationException
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.community.ExperiencesApiOrigin
import tools.mo3ta.salo.data.community.sanitizeOrigin
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupsException
import tools.mo3ta.salo.domain.GroupsFailure
import tools.mo3ta.salo.domain.validateGroupNameInput

interface FriendGroups {
    suspend fun loadMyGroups(): Result<List<FriendGroupSummary>>
    suspend fun create(name: String): Result<FriendGroupSummary>
    suspend fun join(code: String): Result<FriendGroupSummary>
    suspend fun loadGroup(groupId: String, period: GroupLeaderboardPeriod): Result<FriendGroupDetail>
    suspend fun rename(groupId: String, name: String): Result<Unit>
    suspend fun leave(groupId: String): Result<Unit>
    suspend fun removeMember(groupId: String, targetUid: String): Result<Unit>
    suspend fun deleteGroup(groupId: String): Result<Unit>
    fun queueStatsSync(
        today: LocalDate,
        todayCount: Int,
        weekCount: Int,
        allTimeCount: Int,
        roundKey: String,
    )
    suspend fun flushStatsSync()
}

class GroupsRepository(
    private val remote: GroupsRemote,
    private val origin: ExperiencesApiOrigin,
    private val sessionStore: MohamedLoversSessionStore,
) : FriendGroups {

    private var pendingStats: GroupsStatsPayload? = null

    override suspend fun loadMyGroups(): Result<List<FriendGroupSummary>> = guard {
        remote.listGroups(requireOrigin(), sessionStore.getOrCreateUid())
    }

    override suspend fun create(name: String): Result<FriendGroupSummary> {
        if (!validateGroupNameInput(name)) {
            return Result.failure(GroupsException(GroupsFailure.Rejected))
        }
        return guard {
            remote.createGroup(
                requireOrigin(),
                sessionStore.getOrCreateUid(),
                sessionStore.getPublishedName(),
                name.trim(),
            )
        }
    }

    override suspend fun join(code: String): Result<FriendGroupSummary> {
        val normalized = code.trim().uppercase().replace(Regex("\\s+"), "")
        if (normalized.length != 8) {
            return Result.failure(GroupsException(GroupsFailure.Rejected))
        }
        return guard {
            remote.joinGroup(
                requireOrigin(),
                sessionStore.getOrCreateUid(),
                sessionStore.getPublishedName(),
                normalized,
            )
        }
    }

    override suspend fun loadGroup(
        groupId: String,
        period: GroupLeaderboardPeriod,
    ): Result<FriendGroupDetail> = guard {
        remote.fetchGroup(requireOrigin(), sessionStore.getOrCreateUid(), groupId, period)
    }

    override suspend fun rename(groupId: String, name: String): Result<Unit> {
        if (!validateGroupNameInput(name)) {
            return Result.failure(GroupsException(GroupsFailure.Rejected))
        }
        return guard {
            remote.renameGroup(
                requireOrigin(),
                sessionStore.getOrCreateUid(),
                groupId,
                name.trim(),
            )
        }
    }

    override suspend fun leave(groupId: String): Result<Unit> = guard {
        remote.leaveGroup(requireOrigin(), sessionStore.getOrCreateUid(), groupId)
    }

    override suspend fun removeMember(groupId: String, targetUid: String): Result<Unit> = guard {
        remote.removeMember(
            requireOrigin(),
            sessionStore.getOrCreateUid(),
            groupId,
            targetUid,
        )
    }

    override suspend fun deleteGroup(groupId: String): Result<Unit> = guard {
        remote.deleteGroup(requireOrigin(), sessionStore.getOrCreateUid(), groupId)
    }

    override fun queueStatsSync(
        today: LocalDate,
        todayCount: Int,
        weekCount: Int,
        allTimeCount: Int,
        roundKey: String,
    ) {
        if (roundKey.isBlank()) return
        pendingStats = GroupsStatsPayload(
            uid = sessionStore.getOrCreateUid(),
            displayName = sessionStore.getPublishedName(),
            todayCount = todayCount.coerceAtLeast(0),
            weekCount = weekCount.coerceAtLeast(0),
            allTimeCount = allTimeCount.coerceAtLeast(0),
            dayKey = today.toString(),
            roundKey = roundKey,
        )
    }

    override suspend fun flushStatsSync() {
        val payload = pendingStats ?: return
        pendingStats = null
        try {
            remote.publishStats(requireOrigin(), payload)
        } catch (_: GroupsException) {
            pendingStats = payload
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            pendingStats = payload
        }
    }

    private suspend fun requireOrigin(): String {
        val resolved = sanitizeOrigin(origin.current())
        if (resolved.isEmpty()) throw GroupsException(GroupsFailure.NotConfigured)
        return resolved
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
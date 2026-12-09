package tools.mo3ta.salo.data.groups

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import tools.mo3ta.salo.data.community.sanitizeOrigin
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupsException
import tools.mo3ta.salo.domain.GroupsFailure

interface GroupsRemote {
    suspend fun listGroups(baseUrl: String, uid: String): List<FriendGroupSummary>
    suspend fun createGroup(
        baseUrl: String,
        uid: String,
        displayName: String,
        name: String,
    ): FriendGroupSummary
    suspend fun joinGroup(
        baseUrl: String,
        uid: String,
        displayName: String,
        code: String,
    ): FriendGroupSummary
    suspend fun fetchGroup(
        baseUrl: String,
        uid: String,
        groupId: String,
        period: GroupLeaderboardPeriod,
    ): FriendGroupDetail
    suspend fun renameGroup(baseUrl: String, uid: String, groupId: String, name: String)
    suspend fun leaveGroup(baseUrl: String, uid: String, groupId: String)
    suspend fun removeMember(baseUrl: String, uid: String, groupId: String, targetUid: String)
    suspend fun deleteGroup(baseUrl: String, uid: String, groupId: String)
    suspend fun publishStats(baseUrl: String, payload: GroupsStatsPayload)
}

@Serializable
data class GroupsStatsPayload(
    val uid: String,
    val displayName: String,
    val todayCount: Int,
    val weekCount: Int,
    val allTimeCount: Int,
    val dayKey: String,
    val roundKey: String,
)

class GroupsRemoteDataSource(
    private val client: HttpClient,
) : GroupsRemote {

    override suspend fun listGroups(baseUrl: String, uid: String): List<FriendGroupSummary> {
        val response = client.get("${root(baseUrl)}/groups") { parameter("uid", uid) }
        mapErrors(response)
        return response.body<GroupListDto>().groups
    }

    override suspend fun createGroup(
        baseUrl: String,
        uid: String,
        displayName: String,
        name: String,
    ): FriendGroupSummary {
        val response = client.post("${root(baseUrl)}/groups") {
            contentType(ContentType.Application.Json)
            setBody(GroupCreateDto(uid, displayName, name))
        }
        mapErrors(response)
        return response.body<GroupSingleDto>().group
    }

    override suspend fun joinGroup(
        baseUrl: String,
        uid: String,
        displayName: String,
        code: String,
    ): FriendGroupSummary {
        val response = client.post("${root(baseUrl)}/groups/join") {
            contentType(ContentType.Application.Json)
            setBody(GroupJoinDto(uid, displayName, code))
        }
        mapErrors(response)
        return response.body<GroupSingleDto>().group
    }

    override suspend fun fetchGroup(
        baseUrl: String,
        uid: String,
        groupId: String,
        period: GroupLeaderboardPeriod,
    ): FriendGroupDetail {
        val response = client.get("${root(baseUrl)}/groups/$groupId") {
            parameter("uid", uid)
            parameter("period", period.wire)
        }
        mapErrors(response)
        return response.body<FriendGroupDetail>()
    }

    override suspend fun renameGroup(baseUrl: String, uid: String, groupId: String, name: String) {
        val response = client.post("${root(baseUrl)}/groups/$groupId/rename") {
            contentType(ContentType.Application.Json)
            setBody(GroupRenameDto(uid, name))
        }
        mapErrors(response)
    }

    override suspend fun leaveGroup(baseUrl: String, uid: String, groupId: String) {
        val response = client.post("${root(baseUrl)}/groups/$groupId/leave") {
            contentType(ContentType.Application.Json)
            setBody(GroupUidDto(uid))
        }
        mapErrors(response)
    }

    override suspend fun removeMember(baseUrl: String, uid: String, groupId: String, targetUid: String) {
        val response = client.post("${root(baseUrl)}/groups/$groupId/remove-member") {
            contentType(ContentType.Application.Json)
            setBody(GroupRemoveDto(uid, targetUid))
        }
        mapErrors(response)
    }

    override suspend fun deleteGroup(baseUrl: String, uid: String, groupId: String) {
        val response = client.delete("${root(baseUrl)}/groups/$groupId") {
            parameter("uid", uid)
        }
        mapErrors(response)
    }

    override suspend fun publishStats(baseUrl: String, payload: GroupsStatsPayload) {
        val response = client.post("${root(baseUrl)}/groups/stats") {
            contentType(ContentType.Application.Json)
            setBody(payload)
        }
        mapErrors(response)
        response.bodyAsText()
    }

    private fun root(baseUrl: String): String {
        val origin = sanitizeOrigin(baseUrl)
        if (origin.isEmpty()) throw GroupsException(GroupsFailure.NotConfigured)
        return origin
    }

    private suspend fun mapErrors(response: HttpResponse) {
        when (response.status.value) {
            in 200..299 -> return
            404 -> throw GroupsException(GroupsFailure.NotFound)
            403 -> throw GroupsException(GroupsFailure.Forbidden)
            429 -> throw GroupsException(GroupsFailure.RateLimited)
            409 -> {
                val text = response.bodyAsText()
                throw GroupsException(
                    when {
                        text.contains("group_limit") -> GroupsFailure.GroupLimit
                        text.contains("member_limit") -> GroupsFailure.MemberLimit
                        text.contains("owner_must_delete") -> GroupsFailure.OwnerMustDelete
                        else -> GroupsFailure.Rejected
                    },
                )
            }
            400, 413, 422 -> throw GroupsException(GroupsFailure.Rejected)
            else -> throw GroupsException(GroupsFailure.Unavailable)
        }
    }
}

@Serializable
private data class GroupListDto(val groups: List<FriendGroupSummary> = emptyList())

@Serializable
private data class GroupSingleDto(val group: FriendGroupSummary)

@Serializable
private data class GroupCreateDto(val uid: String, val displayName: String, val name: String)

@Serializable
private data class GroupJoinDto(val uid: String, val displayName: String, val code: String)

@Serializable
private data class GroupRenameDto(val uid: String, val name: String)

@Serializable
private data class GroupUidDto(val uid: String)

@Serializable
private data class GroupRemoveDto(val uid: String, val targetUid: String)
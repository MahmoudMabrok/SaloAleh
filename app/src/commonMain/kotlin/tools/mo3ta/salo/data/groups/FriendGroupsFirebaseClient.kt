package tools.mo3ta.salo.data.groups

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.ServerValue
import dev.gitlive.firebase.database.database
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupMemberRow
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsLeaderboardEntry
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import tools.mo3ta.salo.domain.GroupInviteLink
import tools.mo3ta.salo.domain.GroupLimits
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.domain.GroupsException
import tools.mo3ta.salo.domain.GroupsFailure
import tools.mo3ta.salo.domain.validateGroupNameInput

private const val GROUPS_ROOT = "groups"
private const val GROUP_CODES_ROOT = "groupCodes"
private const val USER_GROUPS_ROOT = "userGroups"
private const val USER_GROUP_COUNT_KEY = "groupCount"
private const val GROUPS_LEADERBOARD_CURRENT = "groupsLeaderboard/current"
private const val GROUP_ROUNDS_LATEST = "groupRounds/latest"

private const val PLAY_STORE_URL =
    "https://play.google.com/store/apps/details?id=tools.mo3ta.salo"

class FriendGroupsFirebaseClient(
    private val sessionStore: MohamedLoversSessionStore,
) {

  private fun uid(): String = sessionStore.getOrCreateUid()

    private fun root() = Firebase.database.reference()

    suspend fun listMyGroups(): List<FriendGroupSummary> {
        val viewer = uid()
        val indexSnap = root().child(USER_GROUPS_ROOT).child(viewer).valueEvents.first()
        if (!indexSnap.exists) return emptyList()

        val summaries = mutableListOf<FriendGroupSummary>()
        indexSnap.children.forEach { child ->
            val groupId = child.key ?: return@forEach
            if (groupId == USER_GROUP_COUNT_KEY) return@forEach
            if (child.value != true) return@forEach
            loadGroupSummary(groupId, viewer)?.let { summaries.add(it) }
        }
        return summaries.sortedWith(compareBy<FriendGroupSummary> { it.name }.thenBy { it.id })
    }

    suspend fun createGroup(name: String): FriendGroupSummary {
        val trimmed = name.trim()
        if (!validateGroupNameInput(trimmed)) throw GroupsException(GroupsFailure.Rejected)
        val owner = uid()
        ensureSingleGroupSlot(owner)

        repeat(8) {
            val groupId = GroupInviteCodes.newGroupId()
            val code = GroupInviteCodes.newInviteCode()
            if (!GroupInviteCodes.isValidInviteCode(code)) return@repeat

            val codeRef = root().child(GROUP_CODES_ROOT).child(code)
            val existingCode = codeRef.valueEvents.first()
            if (existingCode.exists) return@repeat

            val groupRef = root().child(GROUPS_ROOT).child(groupId)
            val existingGroup = groupRef.valueEvents.first()
            if (existingGroup.exists) return@repeat

            val createdAt = isoNow()
            val updates = mapOf(
                "$GROUPS_ROOT/$groupId/name" to trimmed,
                "$GROUPS_ROOT/$groupId/ownerUid" to owner,
                "$GROUPS_ROOT/$groupId/inviteCode" to code,
                "$GROUPS_ROOT/$groupId/createdAt" to createdAt,
                "$GROUPS_ROOT/$groupId/members/$owner" to true,
                "$GROUP_CODES_ROOT/$code" to groupId,
                "$USER_GROUPS_ROOT/$owner/$groupId" to true,
                "$USER_GROUPS_ROOT/$owner/$USER_GROUP_COUNT_KEY" to ServerValue.increment(1.0),
            )
            try {
                root().updateChildren(updates)
            } catch (_: Throwable) {
                return@repeat
            }
            return loadGroupSummary(groupId, owner)
                ?: throw GroupsException(GroupsFailure.Unavailable)
        }
        throw GroupsException(GroupsFailure.Unavailable)
    }

    suspend fun joinGroup(rawCode: String): FriendGroupSummary {
        val code = rawCode.trim().uppercase().replace(Regex("\\s+"), "")
        if (!GroupInviteCodes.isValidInviteCode(code)) throw GroupsException(GroupsFailure.Rejected)
        val member = uid()

        val groupId = root().child(GROUP_CODES_ROOT).child(code).valueEvents.first().value as? String
            ?: throw GroupsException(GroupsFailure.NotFound)

        val groupSnap = root().child(GROUPS_ROOT).child(groupId).valueEvents.first()
        if (!groupSnap.exists) throw GroupsException(GroupsFailure.NotFound)

        if (isMember(groupSnap, member)) {
            return loadGroupSummary(groupId, member) ?: throw GroupsException(GroupsFailure.NotFound)
        }

        ensureSingleGroupSlot(member)

        val memberCount = memberUids(groupSnap).size
        if (memberCount >= GroupLimits.MAX_MEMBERS_PER_GROUP) {
            throw GroupsException(GroupsFailure.MemberLimit)
        }

        val updates = mapOf(
            "$GROUPS_ROOT/$groupId/members/$member" to true,
            "$USER_GROUPS_ROOT/$member/$groupId" to true,
            "$USER_GROUPS_ROOT/$member/$USER_GROUP_COUNT_KEY" to ServerValue.increment(1.0),
        )
        root().updateChildren(updates)
        return loadGroupSummary(groupId, member) ?: throw GroupsException(GroupsFailure.NotFound)
    }

    suspend fun loadGroup(groupId: String, period: GroupLeaderboardPeriod): FriendGroupDetail {
        val viewer = uid()
        val groupSnap = root().child(GROUPS_ROOT).child(groupId).valueEvents.first()
        if (!groupSnap.exists) throw GroupsException(GroupsFailure.NotFound)
        val viewerIsMember = isMember(groupSnap, viewer)

        val groupMap = groupSnap.value as? Map<*, *> ?: throw GroupsException(GroupsFailure.Unavailable)
        val name = groupMap["name"] as? String ?: ""
        val ownerUid = groupMap["ownerUid"] as? String ?: ""
        val inviteCode = groupMap["inviteCode"] as? String ?: ""
        val members = memberUids(groupSnap)

        val statsSnap = root().child(GROUPS_ROOT).child(groupId).child("stats").valueEvents.first()
        val statsMap = statsSnap.value as? Map<*, *>
        val totals = parseTotals(statsMap)
        val statsUpdatedAt = (statsMap?.get("updatedAt") as? Number)?.toLong()
        val memberStats = statsMap?.get("members") as? Map<*, *> ?: emptyMap<Any, Any>()

        val rows = members.map { memberUid ->
            val node = memberStats[memberUid] as? Map<*, *>
            val today = (node?.get("todayCount") as? Number)?.toInt() ?: 0
            val week = (node?.get("weekCount") as? Number)?.toInt() ?: 0
            val allTime = (node?.get("allTimeCount") as? Number)?.toInt() ?: 0
            val displayName = (node?.get("displayName") as? String)?.takeIf { it.isNotBlank() }
                ?: memberUid.takeLast(6)
            FriendGroupMemberRow(
                uid = memberUid,
                displayName = displayName,
                isOwner = memberUid == ownerUid,
                todayCount = today,
                weekCount = week,
                allTimeCount = allTime,
                rank = 0,
            )
        }

        val ranked = rankMembers(rows, period)
        val leaderboard = loadGroupsLeaderboard()
        val weekRankAmong = leaderboard.rankedGroupCount.takeIf { it > 0 }
        return FriendGroupDetail(
            id = groupId,
            name = name,
            inviteCode = if (viewerIsMember) inviteCode else "",
            memberCount = members.size,
            isOwner = viewerIsMember && ownerUid == viewer,
            totals = totals,
            members = ranked,
            viewerUid = viewer,
            period = period.wire,
            inviteUrl = if (viewerIsMember) inviteShareUrl(inviteCode) else "",
            statsUpdatedAtMillis = statsUpdatedAt,
            weekRank = parseWeekRank(statsMap),
            weekRankAmong = weekRankAmong,
            championWins = parseChampionWins(statsMap),
            viewerIsMember = viewerIsMember,
        )
    }

    suspend fun loadGroupsLeaderboard(): GroupsLeaderboardSnapshot {
        val snap = root().child(GROUPS_LEADERBOARD_CURRENT).valueEvents.first()
        if (!snap.exists) return GroupsLeaderboardSnapshot()
        val map = snap.value as? Map<*, *> ?: return GroupsLeaderboardSnapshot()
        val roundId = map["roundId"] as? String ?: ""
        val updatedAt = (map["updatedAt"] as? Number)?.toLong()
        val rankedGroupCount = (map["groupCount"] as? Number)?.toInt() ?: 0
        val entriesNode = map["entries"]
        val entriesRaw = when (entriesNode) {
            is List<*> -> entriesNode
            is Map<*, *> -> entriesNode.values.toList()
            else -> emptyList<Any>()
        }
        val entries = entriesRaw.mapNotNull { item ->
            val row = item as? Map<*, *> ?: return@mapNotNull null
            val groupId = row["groupId"] as? String ?: return@mapNotNull null
            GroupsLeaderboardEntry(
                groupId = groupId,
                name = row["name"] as? String ?: "",
                memberCount = (row["memberCount"] as? Number)?.toInt() ?: 0,
                total = (row["total"] as? Number)?.toInt() ?: 0,
                rank = (row["rank"] as? Number)?.toInt() ?: 0,
            )
        }
        return GroupsLeaderboardSnapshot(
            roundId = roundId,
            updatedAtMillis = updatedAt,
            rankedGroupCount = rankedGroupCount,
            entries = entries,
        )
    }

    suspend fun loadWeeklyGroupChampion(): GroupWeeklyChampion? {
        val snap = root().child(GROUP_ROUNDS_LATEST).valueEvents.first()
        if (!snap.exists) return null
        val map = snap.value as? Map<*, *> ?: return null
        val winnerGroupId = map["winnerGroupId"] as? String ?: return null
        return GroupWeeklyChampion(
            roundId = map["roundId"] as? String ?: "",
            winnerGroupId = winnerGroupId,
            winnerName = map["winnerName"] as? String ?: "",
            total = (map["total"] as? Number)?.toInt() ?: 0,
            memberCount = (map["memberCount"] as? Number)?.toInt() ?: 0,
        )
    }

    suspend fun renameGroup(groupId: String, name: String) {
        val trimmed = name.trim()
        if (!validateGroupNameInput(trimmed)) throw GroupsException(GroupsFailure.Rejected)
        val viewer = uid()
        val groupSnap = root().child(GROUPS_ROOT).child(groupId).valueEvents.first()
        if (!groupSnap.exists) throw GroupsException(GroupsFailure.NotFound)
        val ownerUid = (groupSnap.value as? Map<*, *>)?.get("ownerUid") as? String
        if (ownerUid != viewer) throw GroupsException(GroupsFailure.Forbidden)
        root().child(GROUPS_ROOT).child(groupId).child("name").setValue(trimmed)
    }

    suspend fun leaveGroup(groupId: String) {
        val member = uid()
        val groupSnap = root().child(GROUPS_ROOT).child(groupId).valueEvents.first()
        if (!groupSnap.exists) throw GroupsException(GroupsFailure.NotFound)
        val ownerUid = (groupSnap.value as? Map<*, *>)?.get("ownerUid") as? String
        if (ownerUid == member) throw GroupsException(GroupsFailure.OwnerMustDelete)
        if (!isMember(groupSnap, member)) throw GroupsException(GroupsFailure.Forbidden)
        val updates = mapOf(
            "$GROUPS_ROOT/$groupId/members/$member" to null,
            "$USER_GROUPS_ROOT/$member/$groupId" to null,
            "$USER_GROUPS_ROOT/$member/$USER_GROUP_COUNT_KEY" to ServerValue.increment(-1.0),
        )
        root().updateChildren(updates)
    }

    suspend fun removeMember(groupId: String, targetUid: String) {
        val viewer = uid()
        val groupSnap = root().child(GROUPS_ROOT).child(groupId).valueEvents.first()
        if (!groupSnap.exists) throw GroupsException(GroupsFailure.NotFound)
        val ownerUid = (groupSnap.value as? Map<*, *>)?.get("ownerUid") as? String
        if (ownerUid != viewer) throw GroupsException(GroupsFailure.Forbidden)
        if (targetUid == ownerUid) throw GroupsException(GroupsFailure.Rejected)
        val updates = mapOf(
            "$GROUPS_ROOT/$groupId/members/$targetUid" to null,
            "$USER_GROUPS_ROOT/$targetUid/$groupId" to null,
            "$USER_GROUPS_ROOT/$targetUid/$USER_GROUP_COUNT_KEY" to ServerValue.increment(-1.0),
        )
        root().updateChildren(updates)
    }

    suspend fun deleteGroup(groupId: String) {
        val viewer = uid()
        val groupSnap = root().child(GROUPS_ROOT).child(groupId).valueEvents.first()
        if (!groupSnap.exists) throw GroupsException(GroupsFailure.NotFound)
        val groupMap = groupSnap.value as? Map<*, *> ?: throw GroupsException(GroupsFailure.Unavailable)
        val ownerUid = groupMap["ownerUid"] as? String
        if (ownerUid != viewer) throw GroupsException(GroupsFailure.Forbidden)
        val code = groupMap["inviteCode"] as? String
        val members = memberUids(groupSnap)
        val updates = mutableMapOf<String, Any?>()
        updates["$GROUPS_ROOT/$groupId"] = null
        if (!code.isNullOrBlank()) updates["$GROUP_CODES_ROOT/$code"] = null
        for (memberUid in members) {
            updates["$USER_GROUPS_ROOT/$memberUid/$groupId"] = null
            updates["$USER_GROUPS_ROOT/$memberUid/$USER_GROUP_COUNT_KEY"] = ServerValue.increment(-1.0)
        }
        root().updateChildren(updates)
    }

    private suspend fun loadGroupSummary(groupId: String, viewer: String): FriendGroupSummary? {
        val groupSnap = root().child(GROUPS_ROOT).child(groupId).valueEvents.first()
        if (!groupSnap.exists) return null
        val map = groupSnap.value as? Map<*, *> ?: return null
        val statsSnap = root().child(GROUPS_ROOT).child(groupId).child("stats").valueEvents.first()
        val statsMap = statsSnap.value as? Map<*, *>
        val totals = parseTotals(statsMap)
        return FriendGroupSummary(
            id = groupId,
            name = map["name"] as? String ?: "",
            inviteCode = map["inviteCode"] as? String ?: "",
            memberCount = memberUids(groupSnap).size,
            isOwner = map["ownerUid"] == viewer,
            totals = totals,
            inviteUrl = inviteShareUrl(map["inviteCode"] as? String ?: ""),
            weekRank = parseWeekRank(statsMap),
            championWins = parseChampionWins(statsMap),
        )
    }

    private suspend fun ensureSingleGroupSlot(uid: String) {
        if (countUserGroups(uid) >= GroupLimits.MAX_GROUPS_PER_USER) {
            throw GroupsException(GroupsFailure.GroupLimit)
        }
    }

    private suspend fun countUserGroups(uid: String): Int {
        val snap = root().child(USER_GROUPS_ROOT).child(uid).valueEvents.first()
        if (!snap.exists) return 0
        val fromCounter = (snap.child(USER_GROUP_COUNT_KEY).value as? Number)?.toInt()
        if (fromCounter != null) return fromCounter
        return snap.children.count { it.key != USER_GROUP_COUNT_KEY && it.value == true }
    }

    private fun memberUids(groupSnap: dev.gitlive.firebase.database.DataSnapshot): List<String> {
        val members = (groupSnap.value as? Map<*, *>)?.get("members") as? Map<*, *> ?: return emptyList()
        return members.entries.mapNotNull { (key, value) ->
            if (value == true) key as? String else null
        }
    }

    private fun isMember(groupSnap: dev.gitlive.firebase.database.DataSnapshot, uid: String): Boolean {
        val members = (groupSnap.value as? Map<*, *>)?.get("members") as? Map<*, *> ?: return false
        return members[uid] == true
    }

    private fun parseWeekRank(statsMap: Map<*, *>?): Int? =
        (statsMap?.get("rank") as? Number)?.toInt()?.takeIf { it > 0 }

    private fun parseChampionWins(statsMap: Map<*, *>?): Int =
        (statsMap?.get("championWins") as? Number)?.toInt()?.coerceAtLeast(0) ?: 0

    private fun parseTotals(statsMap: Map<*, *>?): GroupTotals {
        val totals = statsMap?.get("totals") as? Map<*, *>
        return GroupTotals(
            today = (totals?.get("today") as? Number)?.toInt() ?: 0,
            week = (totals?.get("week") as? Number)?.toInt() ?: 0,
            allTime = (totals?.get("allTime") as? Number)?.toInt() ?: 0,
        )
    }

    private fun rankMembers(
        rows: List<FriendGroupMemberRow>,
        period: GroupLeaderboardPeriod,
    ): List<FriendGroupMemberRow> {
        return rows
            .sortedWith(
                compareByDescending<FriendGroupMemberRow> { it.score(period) }
                    .thenBy { it.displayName },
            )
            .mapIndexed { index, row -> row.copy(rank = index + 1) }
    }

    private fun inviteShareUrl(code: String): String =
        if (code.isBlank()) GroupInviteLink.WEB_URL_FALLBACK else GroupInviteLink.webUrl(code)

    private fun isoNow(): String {
        val now = Clock.System.now().toLocalDateTime(TimeZone.UTC)
        return "${now.date}T${now.time.toString().substringBeforeLast('.')}Z"
    }
}
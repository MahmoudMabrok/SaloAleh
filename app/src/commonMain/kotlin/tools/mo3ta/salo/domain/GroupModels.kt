package tools.mo3ta.salo.domain

import kotlinx.serialization.Serializable

enum class GroupLeaderboardPeriod(val wire: String) {
    TODAY("today"),
    WEEK("week"),
    ALL_TIME("alltime"),
    ;

    companion object {
        /** Tabs on group detail — week (current round) default; no all-time. */
        val detailTabs: List<GroupLeaderboardPeriod> = listOf(WEEK, TODAY)

        fun fromWire(raw: String?): GroupLeaderboardPeriod = entries.firstOrNull {
            it.wire == raw?.trim()?.lowercase()
        } ?: WEEK
    }
}

/** Day and week group totals belong to the current competition round (masked pre-close). */
fun GroupLeaderboardPeriod.masksDuringRoundScoreHide(): Boolean =
    this == GroupLeaderboardPeriod.TODAY || this == GroupLeaderboardPeriod.WEEK

@Serializable
data class GroupTotals(
    val today: Int = 0,
    val week: Int = 0,
    val allTime: Int = 0,
)

@Serializable
data class FriendGroupSummary(
    val id: String = "",
    val name: String = "",
    val inviteCode: String = "",
    val memberCount: Int = 0,
    val isOwner: Boolean = false,
    val totals: GroupTotals = GroupTotals(),
    val inviteUrl: String = "",
    val weekRank: Int? = null,
    val championWins: Int = 0,
)

@Serializable
data class FriendGroupMemberRow(
    val uid: String = "",
    val displayName: String = "",
    val isOwner: Boolean = false,
    val todayCount: Int = 0,
    val weekCount: Int = 0,
    val allTimeCount: Int = 0,
    val rank: Int = 0,
) {
    fun score(period: GroupLeaderboardPeriod): Int = when (period) {
        GroupLeaderboardPeriod.TODAY -> todayCount
        GroupLeaderboardPeriod.WEEK -> weekCount
        GroupLeaderboardPeriod.ALL_TIME -> allTimeCount
    }
}

@Serializable
data class FriendGroupDetail(
    val id: String = "",
    val name: String = "",
    val inviteCode: String = "",
    val memberCount: Int = 0,
    val isOwner: Boolean = false,
    val totals: GroupTotals = GroupTotals(),
    val members: List<FriendGroupMemberRow> = emptyList(),
    val viewerUid: String = "",
    val period: String = GroupLeaderboardPeriod.TODAY.wire,
    val inviteUrl: String = "",
    val statsUpdatedAtMillis: Long? = null,
    val weekRank: Int? = null,
    val weekRankAmong: Int? = null,
    val championWins: Int = 0,
    /** False when the viewer opened a group from the public hub without joining. */
    val viewerIsMember: Boolean = true,
)

@Serializable
data class GroupsLeaderboardEntry(
    val groupId: String = "",
    val name: String = "",
    val memberCount: Int = 0,
    val total: Int = 0,
    val rank: Int = 0,
)

@Serializable
data class GroupsLeaderboardSnapshot(
    val roundId: String = "",
    val updatedAtMillis: Long? = null,
    val rankedGroupCount: Int = 0,
    val entries: List<GroupsLeaderboardEntry> = emptyList(),
)

@Serializable
data class GroupWeeklyChampion(
    val roundId: String = "",
    val winnerGroupId: String = "",
    val winnerName: String = "",
    val total: Int = 0,
    val memberCount: Int = 0,
)

sealed class GroupsFailure {
    data object NotConfigured : GroupsFailure()
    data object Unavailable : GroupsFailure()
    data object Rejected : GroupsFailure()
    data object NotFound : GroupsFailure()
    data object Forbidden : GroupsFailure()
    data object GroupLimit : GroupsFailure()
    data object MemberLimit : GroupsFailure()
    data object OwnerMustDelete : GroupsFailure()
    data object RateLimited : GroupsFailure()
    /** Requester already belongs to another group — accept cannot complete. */
    data object JoinRequestStale : GroupsFailure()
    /** User already has a pending request to a different group. */
    data object PendingJoinElsewhere : GroupsFailure()
}

class GroupsException(val failure: GroupsFailure) : Exception(failure.toString())

fun validateGroupNameInput(name: String): Boolean {
    val trimmed = name.trim().replace(Regex("\\s+"), " ")
    if (trimmed.isEmpty() || trimmed.length > GroupLimits.NAME_MAX) return false
    if (trimmed.contains('<') || trimmed.contains('>')) return false
    if (Regex("""(?:https?://|www\.|\.com\b|\.net\b|\.org\b|t\.me\b|telegram\.)""", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)) {
        return false
    }
    return true
}
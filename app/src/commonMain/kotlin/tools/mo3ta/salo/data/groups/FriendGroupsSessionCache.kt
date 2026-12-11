package tools.mo3ta.salo.data.groups

import tools.mo3ta.salo.domain.FriendGroupDetail
import tools.mo3ta.salo.domain.FriendGroupMemberRow
import tools.mo3ta.salo.domain.FriendGroupSummary
import tools.mo3ta.salo.domain.GroupLeaderboardPeriod
import tools.mo3ta.salo.domain.GroupTotals
import tools.mo3ta.salo.domain.GroupWeeklyChampion
import tools.mo3ta.salo.domain.GroupsLeaderboardSnapshot
import tools.mo3ta.salo.domain.rankGroupMembers

/** Process-lifetime cache for friend-groups reads (one hub fetch per launch). */
class FriendGroupsSessionCache {
    var myGroups: List<FriendGroupSummary>? = null
    var leaderboard: GroupsLeaderboardSnapshot? = null
    var weeklyChampion: GroupWeeklyChampion? = null
    var weeklyChampionFetched: Boolean = false

    private val groups = mutableMapOf<String, CachedGroupEntry>()

    internal fun group(groupId: String): CachedGroupEntry? = groups[groupId]

    internal fun putGroup(entry: CachedGroupEntry) {
        groups[entry.id] = entry
    }

    fun invalidateHub() {
        myGroups = null
        leaderboard = null
        weeklyChampion = null
        weeklyChampionFetched = false
    }

    fun invalidateGroup(groupId: String) {
        groups.remove(groupId)
    }

    fun invalidateAll() {
        invalidateHub()
        groups.clear()
    }
}

internal data class CachedGroupEntry(
    val id: String,
    val name: String,
    val inviteCode: String,
    val memberCount: Int,
    val isOwner: Boolean,
    val totals: GroupTotals,
    val membersUnranked: List<FriendGroupMemberRow>,
    val viewerUid: String,
    val inviteUrl: String,
    val statsUpdatedAtMillis: Long?,
    val weekRank: Int?,
    val championWins: Int,
    val viewerIsMember: Boolean,
) {
    fun toDetail(period: GroupLeaderboardPeriod, weekRankAmong: Int?): FriendGroupDetail =
        FriendGroupDetail(
            id = id,
            name = name,
            inviteCode = inviteCode,
            memberCount = memberCount,
            isOwner = isOwner,
            totals = totals,
            members = rankGroupMembers(membersUnranked, period),
            viewerUid = viewerUid,
            period = period.wire,
            inviteUrl = inviteUrl,
            statsUpdatedAtMillis = statsUpdatedAtMillis,
            weekRank = weekRank,
            weekRankAmong = weekRankAmong,
            championWins = championWins,
            viewerIsMember = viewerIsMember,
        )

    companion object {
        fun fromDetail(detail: FriendGroupDetail): CachedGroupEntry =
            CachedGroupEntry(
                id = detail.id,
                name = detail.name,
                inviteCode = detail.inviteCode,
                memberCount = detail.memberCount,
                isOwner = detail.isOwner,
                totals = detail.totals,
                membersUnranked = detail.members.map { it.copy(rank = 0) },
                viewerUid = detail.viewerUid,
                inviteUrl = detail.inviteUrl,
                statsUpdatedAtMillis = detail.statsUpdatedAtMillis,
                weekRank = detail.weekRank,
                championWins = detail.championWins,
                viewerIsMember = detail.viewerIsMember,
            )
    }
}
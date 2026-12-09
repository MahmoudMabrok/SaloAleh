package tools.mo3ta.salo.data.league

import tools.mo3ta.salo.domain.league.LeagueMember
import tools.mo3ta.salo.domain.league.LeagueRules
import tools.mo3ta.salo.domain.league.LeagueStanding
import tools.mo3ta.salo.domain.league.LeagueTier
import tools.mo3ta.salo.domain.league.LeagueZone
import kotlinx.datetime.Clock
import tools.mo3ta.salo.data.time.buildCompetitionWindow

/**
 * Fetches published league standings from `leagues/` on GitHub Pages.
 * Used when [tools.mo3ta.salo.data.billing.FeatureFlags.LEAGUES_ENABLED] is on.
 */
class LeagueRepository(
    private val remote: LeagueRemote,
    private val cache: LeagueCache,
) {
    suspend fun fetchStanding(viewerUid: String): LeagueStanding? {
        val index = runCatching { remote.fetchLatestIndex() }.getOrNull() ?: return null
        val placement = index.placementFor(viewerUid) ?: return null
        val tier = LeagueTier.fromId(placement.tier) ?: return null

        val snapshot = runCatching {
            remote.fetchDivision(index.roundId, placement.divisionId)
        }.getOrElse {
            cache.load(index.roundId, placement.divisionId)
        } ?: return null

        cache.save(snapshot)
        return snapshot.toStanding(viewerUid, tier)
    }
}

private fun LeagueDivisionSnapshot.toStanding(viewerUid: String, tier: LeagueTier): LeagueStanding {
    val domainMembers = members.map { dto ->
        LeagueMember(
            uid = dto.uid,
            displayTag = formatDisplayTag(dto.flag, dto.name, dto.uid == viewerUid),
            weeklyScore = dto.score,
            isCurrentUser = dto.uid == viewerUid,
        )
    }
    val me = members.find { it.uid == viewerUid }
    val myRank = me?.rank ?: domainMembers.indexOfFirst { it.isCurrentUser }.let { if (it < 0) 0 else it + 1 }
    val zone = zoneFromDto(me?.zone, myRank, members.size, promoteCount, relegateCount)
    return LeagueStanding(
        tier = tier,
        groupSize = members.size.coerceAtLeast(groupSize),
        myRank = myRank,
        myWeeklyScore = me?.score ?: 0,
        zone = zone,
        members = domainMembers,
        promoteCount = promoteCount,
        relegateCount = relegateCount,
        roundEndsAtEpochSeconds = buildCompetitionWindow(Clock.System.now()).roundEnd?.epochSeconds
            ?: Clock.System.now().epochSeconds,
    )
}

private fun formatDisplayTag(flag: String?, name: String, isMe: Boolean): String {
    val prefix = flag?.takeIf { it.isNotBlank() }?.let { "$it • " }.orEmpty()
    return prefix + name
}

private fun zoneFromDto(
    zoneId: String?,
    rank: Int,
    groupSize: Int,
    promote: Int,
    relegate: Int,
): LeagueZone {
    return when (zoneId) {
        "promotion" -> LeagueZone.Promotion
        "relegation" -> LeagueZone.Relegation
        "safe" -> LeagueZone.Safe
        else -> LeagueSeedRepository.zoneForRank(rank, groupSize, promote, relegate)
    }
}
package tools.mo3ta.salo.data.league

import kotlinx.datetime.Clock
import tools.mo3ta.salo.domain.league.LeagueMember
import tools.mo3ta.salo.domain.league.LeagueStanding
import tools.mo3ta.salo.domain.league.LeagueRules
import tools.mo3ta.salo.domain.league.LeagueTier
import tools.mo3ta.salo.domain.league.LeagueZone

/** Fake standings for UI prototype only. */
object LeagueSeedRepository {
    fun sampleStanding(): LeagueStanding {
        val meUid = "me"
        val scores = listOf(
            4_820, 4_610, 4_400, 4_200, 3_980, 3_750, 3_520, 3_300, 3_100, 2_950,
            2_800, 2_650, 2_500, 2_360, 2_220, 2_090, 1_960, 1_840, 1_720, 1_610,
            1_500, 1_390, 1_280, 1_170, 1_060, 980, 890, 810, 740, 670,
        )
        val members = scores.mapIndexed { index, score ->
            val rank = index + 1
            val isMe = rank == 11
            LeagueMember(
                uid = if (isMe) meUid else "uid-$rank",
                displayName = if (isMe) "أنا" else "لاعب $rank",
                countryCode = if (rank % 5 == 0) "SA" else "EG",
                weeklyScore = score,
                isCurrentUser = isMe,
            )
        }
        val myRank = 11
        val zone = zoneForRank(
            rank = myRank,
            groupSize = members.size,
            promote = LeagueRules.PROMOTE_COUNT,
            relegate = LeagueRules.RELEGATE_COUNT,
        )
        return LeagueStanding(
            tier = LeagueTier.Fidda,
            groupSize = members.size,
            myRank = myRank,
            myWeeklyScore = members[myRank - 1].weeklyScore,
            zone = zone,
            members = members,
            roundEndsAtEpochSeconds = Clock.System.now().epochSeconds + 3 * 24 * 3600 + 5 * 3600,
        )
    }

    /** Rosters with real Arabic names for Robolectric screenshots (not shipped sample data). */
    fun realisticScreenshotStanding(): LeagueStanding {
        val meUid = "viewer-uid-abcdef1234567890"
        val roster = listOf(
            "يوسف" to "EG", "فاطمة" to "SA", "أحمد" to "DZ", "نور" to "EG", "محمد" to "MA",
            "سارة" to "TN", "خالد" to "EG", "مريم" to "SA", "علي" to "EG", "ليلى" to "JO",
            "عمر" to "EG", "هند" to "AE", "كريم" to "EG", "سلمى" to "LB", "طارق" to "EG",
            "دانة" to "KW", "رامي" to "EG", "جنان" to "QA", "وائل" to "EG", "رهف" to "BH",
            "إياد" to "EG", "لينا" to "OM", "بلال" to "EG", "شهد" to "SD", "مازن" to "EG",
            "رنا" to "PS", "زياد" to "EG", "هدى" to "SY", "عادل" to "EG", "سليم" to "EG",
        )
        val scores = listOf(
            4_820, 4_610, 4_400, 4_200, 3_980, 3_750, 3_520, 3_300, 3_100, 2_950,
            2_800, 2_650, 2_500, 2_360, 2_220, 2_090, 1_960, 1_840, 1_720, 1_610,
            1_500, 1_390, 1_280, 1_170, 1_060, 980, 890, 810, 740, 670,
        )
        val members = roster.mapIndexed { index, (name, country) ->
            val rank = index + 1
            val isMe = rank == 10
            LeagueMember(
                uid = if (isMe) meUid else "uid-$rank-${"a".repeat(60)}",
                displayName = name,
                countryCode = country,
                weeklyScore = scores[index],
                isCurrentUser = isMe,
            )
        }
        return LeagueStanding(
            tier = LeagueTier.Fidda,
            groupSize = members.size,
            myRank = 10,
            myWeeklyScore = members[9].weeklyScore,
            zone = LeagueZone.Safe,
            members = members,
            roundEndsAtEpochSeconds = Clock.System.now().epochSeconds + 3 * 24 * 3600,
        )
    }

    fun zoneForRank(rank: Int, groupSize: Int, promote: Int, relegate: Int): LeagueZone {
        if (rank <= promote) return LeagueZone.Promotion
        if (rank > groupSize - relegate) return LeagueZone.Relegation
        return LeagueZone.Safe
    }
}
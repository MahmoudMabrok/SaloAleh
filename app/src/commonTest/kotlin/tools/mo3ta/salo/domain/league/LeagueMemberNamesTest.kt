package tools.mo3ta.salo.domain.league

import kotlin.test.Test
import kotlin.test.assertEquals

class LeagueMemberNamesTest {

    @Test
    fun uses_nickname_when_present() {
        assertEquals("آلاء", leagueDisplayName("abc123", "آلاء"))
    }

    @Test
    fun falls_back_to_uid_suffix_when_blank() {
        val uid = "023ccb5cd07e0308bdbf6d28c6663e24d53e25bf8ba718bacf52f38e01025e0b"
        assertEquals("025E0B", leagueDisplayName(uid, ""))
    }

    @Test
    fun falls_back_to_uid_suffix_for_anonymous_label() {
        val uid = "106e239ec19f8be9c5857d9c234ae3ab4212b038292c01b9d478f705e19a50ad"
        assertEquals("9A50AD", leagueDisplayName(uid, LEAGUE_ANONYMOUS_NAME_AR))
    }

    @Test
    fun enrich_overlays_leaderboard_hints() {
        val uid = "aaaa1111bbbb2222cccc3333dddd4444eeee5555ffff66667777777788888888"
        val standing = LeagueStanding(
            tier = LeagueTier.Baraka,
            groupSize = 1,
            myRank = 1,
            myWeeklyScore = 10,
            zone = LeagueZone.Safe,
            members = listOf(
                LeagueMember(uid, "OLD", "NA", 10, isCurrentUser = true),
            ),
            roundEndsAtEpochSeconds = 0,
        )
        val enriched = enrichLeagueStanding(
            standing,
            listOf(LeaguePlayerHint(uid, "فاطمة", "SA")),
        )
        assertEquals("فاطمة", enriched.members.single().displayName)
        assertEquals("SA", enriched.members.single().countryCode)
    }
}
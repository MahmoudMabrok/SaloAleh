package tools.mo3ta.salo.data.league

import kotlin.test.Test
import kotlin.test.assertEquals
import tools.mo3ta.salo.domain.league.LeagueRules
import tools.mo3ta.salo.domain.league.LeagueZone

/** Large single-division standings: locked 5↑ / 5↓ when size ≥ reference group size. */
class LeagueLargeDivisionTest {
    @Test
    fun zones_useFiveFiveWhenDivisionHasTwoHundredMembers() {
        val groupSize = 200
        val promote = LeagueRules.PROMOTE_COUNT
        val relegate = LeagueRules.RELEGATE_COUNT
        assertEquals(LeagueZone.Promotion, LeagueSeedRepository.zoneForRank(5, groupSize, promote, relegate))
        assertEquals(LeagueZone.Safe, LeagueSeedRepository.zoneForRank(6, groupSize, promote, relegate))
        assertEquals(LeagueZone.Safe, LeagueSeedRepository.zoneForRank(195, groupSize, promote, relegate))
        assertEquals(LeagueZone.Relegation, LeagueSeedRepository.zoneForRank(196, groupSize, promote, relegate))
    }
}
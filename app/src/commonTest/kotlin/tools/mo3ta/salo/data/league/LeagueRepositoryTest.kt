package tools.mo3ta.salo.data.league

import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import tools.mo3ta.salo.domain.league.LeagueTier
import tools.mo3ta.salo.domain.league.LeagueZone

class LeagueRepositoryTest {

  private class FakeRemote(
      private val index: LeagueLatestIndex,
      private val division: LeagueDivisionSnapshot,
  ) : LeagueRemote {
    override suspend fun fetchLatestIndex(): LeagueLatestIndex = index
    override suspend fun fetchDivision(roundId: String, divisionId: String): LeagueDivisionSnapshot =
        division
  }

  @Test
  fun maps_division_json_to_standing() = runTest {
    val viewer = "uid-me"
    val division = LeagueDivisionSnapshot(
        roundId = "2026-12-12",
        tier = "fidda",
        divisionId = "fidda-0",
        members = listOf(
            LeagueMemberDto("a", "أول", "EG", 100, 1, "promotion"),
            LeagueMemberDto(viewer, "أنا", "EG", 50, 2, "promotion"),
        ),
    )
    val repo = LeagueRepository(
        FakeRemote(
            LeagueLatestIndex(
                roundId = "2026-12-12",
                userIndex = mapOf(viewer to LeagueUserPlacementDto("fidda", "fidda-0")),
            ),
            division,
        ),
        LeagueCache(MapSettings()),
    )
    val standing = repo.fetchStanding(viewer)
    assertNotNull(standing)
    assertEquals(LeagueTier.Fidda, standing.tier)
    assertEquals(2, standing.myRank)
    assertEquals(LeagueZone.Promotion, standing.zone)
    assertEquals(2, standing.members.size)
    assertEquals("أول", standing.members.first().displayName)
  }

  @Test
  fun maps_blank_name_to_uid_suffix() = runTest {
    val uid = "023ccb5cd07e0308bdbf6d28c6663e24d53e25bf8ba718bacf52f38e01025e0b"
    val division = LeagueDivisionSnapshot(
        members = listOf(LeagueMemberDto(uid, "", "EG", 5, 1, "safe")),
    )
    val repo = LeagueRepository(
        FakeRemote(LeagueLatestIndex(userIndex = mapOf(uid to LeagueUserPlacementDto("baraka", "baraka-0"))), division),
        LeagueCache(MapSettings()),
    )
    val standing = repo.fetchStanding(uid)
    assertNotNull(standing)
    assertEquals("025E0B", standing.members.single().displayName)
  }
}
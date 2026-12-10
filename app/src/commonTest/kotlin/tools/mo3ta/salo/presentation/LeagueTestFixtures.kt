package tools.mo3ta.salo.presentation

import tools.mo3ta.salo.data.league.LeagueCache
import tools.mo3ta.salo.data.league.LeagueRepository
import tools.mo3ta.salo.data.league.LeaguesFeatureGate
import tools.mo3ta.salo.data.league.LeaguesRemoteConfigReader
import com.russhwolf.settings.MapSettings

class FakeLeaguesRemoteConfigReader(private val enabled: Boolean = false) : LeaguesRemoteConfigReader {
    override suspend fun getBoolean(key: String): Boolean = enabled
}

fun testLeaguesFeatureGate(enabled: Boolean = false): LeaguesFeatureGate =
    LeaguesFeatureGate(FakeLeaguesRemoteConfigReader(enabled))

fun testLeagueRepository(): LeagueRepository =
    LeagueRepository(FakeLeagueRemote(), LeagueCache(MapSettings()))

private class FakeLeagueRemote : tools.mo3ta.salo.data.league.LeagueRemote {
    override suspend fun fetchLatestIndex() =
        throw UnsupportedOperationException("not used in unit tests")

    override suspend fun fetchDivision(roundId: String, divisionId: String) =
        throw UnsupportedOperationException("not used in unit tests")
}

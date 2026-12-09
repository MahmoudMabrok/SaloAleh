package tools.mo3ta.salo.presentation

import tools.mo3ta.salo.data.league.LeaguesFeatureGate
import tools.mo3ta.salo.data.league.LeaguesRemoteConfigReader

class FakeLeaguesRemoteConfigReader(private val enabled: Boolean = false) : LeaguesRemoteConfigReader {
    override suspend fun getBoolean(key: String): Boolean = enabled
}

fun testLeaguesFeatureGate(enabled: Boolean = false): LeaguesFeatureGate =
    LeaguesFeatureGate(FakeLeaguesRemoteConfigReader(enabled))
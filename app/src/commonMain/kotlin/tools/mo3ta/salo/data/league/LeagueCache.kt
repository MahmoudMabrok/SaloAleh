package tools.mo3ta.salo.data.league

import com.russhwolf.settings.Settings
import kotlinx.serialization.encodeToString

/** Offline cache for the viewer's last successfully loaded division snapshot. */
class LeagueCache(private val settings: Settings) {

    fun load(roundId: String, divisionId: String): LeagueDivisionSnapshot? {
        if (settings.getStringOrNull(KEY_ROUND) != roundId) return null
        if (settings.getStringOrNull(KEY_DIVISION) != divisionId) return null
        val json = settings.getStringOrNull(KEY_JSON) ?: return null
        return runCatching { LEAGUES_JSON.decodeFromString<LeagueDivisionSnapshot>(json) }.getOrNull()
    }

    fun save(snapshot: LeagueDivisionSnapshot) {
        settings.putString(KEY_ROUND, snapshot.roundId)
        settings.putString(KEY_DIVISION, snapshot.divisionId)
        settings.putString(KEY_JSON, LEAGUES_JSON.encodeToString(LeagueDivisionSnapshot.serializer(), snapshot))
        settings.putString(KEY_UPDATED_AT, snapshot.roundId)
    }

    private companion object {
        const val KEY_ROUND = "league_cache_round"
        const val KEY_DIVISION = "league_cache_division"
        const val KEY_JSON = "league_cache_json"
        const val KEY_UPDATED_AT = "league_cache_saved_round"
    }
}
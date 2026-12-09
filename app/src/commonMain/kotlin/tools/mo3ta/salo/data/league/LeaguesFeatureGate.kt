package tools.mo3ta.salo.data.league

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.remoteconfig.remoteConfig
import kotlin.time.Duration.Companion.hours

/** Firebase Remote Config parameter (project kamapp-3b3ac). Default off when missing or offline. */
const val LEAGUES_REMOTE_CONFIG_KEY = "leagues_enabled"

fun interface LeaguesRemoteConfigReader {
    suspend fun getBoolean(key: String): Boolean
}

class GitLiveLeaguesRemoteConfigReader(
    private val minimumFetchIntervalHours: Long = 1,
) : LeaguesRemoteConfigReader {
    override suspend fun getBoolean(key: String): Boolean {
        val config = Firebase.remoteConfig
        config.settings {
            minimumFetchInterval = minimumFetchIntervalHours.hours
        }
        config.setDefaults(key to "false")
        runCatching { config.fetchAndActivate() }
        val raw = config.getValue(key).asString().trim()
        return raw.equals("true", ignoreCase = true) || raw == "1"
    }
}

class LeaguesFeatureGate(private val reader: LeaguesRemoteConfigReader) {
    suspend fun isEnabled(): Boolean =
        runCatching { reader.getBoolean(LEAGUES_REMOTE_CONFIG_KEY) }.getOrDefault(false)
}
package tools.mo3ta.salo.data.league

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Live league index — committed under `leagues/` (GitHub Pages). */
const val LEAGUES_LATEST_URL =
    "https://mahmoudmabrok.github.io/SaloAleh/leagues/latest.json"

fun leaguesDivisionUrl(roundId: String, divisionId: String): String =
    "https://mahmoudmabrok.github.io/SaloAleh/leagues/divisions/$roundId/$divisionId.json"

internal val LEAGUES_JSON = Json { ignoreUnknownKeys = true }

interface LeagueRemote {
    suspend fun fetchLatestIndex(): LeagueLatestIndex
    suspend fun fetchDivision(roundId: String, divisionId: String): LeagueDivisionSnapshot
}

@Serializable
data class LeagueUserPlacementDto(
    val tier: String = "",
    val divisionId: String = "",
)

@Serializable
data class LeagueLatestIndex(
    val schemaVersion: Int = 1,
    val roundId: String = "",
    val updatedAt: String = "",
    val closed: Boolean = false,
    val promoteCount: Int = 5,
    val relegateCount: Int = 5,
    val groupSize: Int = 30,
    val userIndex: Map<String, LeagueUserPlacementDto> = emptyMap(),
    val closedAt: String? = null,
) {
    fun placementFor(uid: String): LeagueUserPlacementDto? = userIndex[uid]
}

@Serializable
data class LeagueMemberDto(
    val uid: String = "",
    val name: String = "",
    val flag: String? = null,
    val score: Int = 0,
    val rank: Int = 0,
    val zone: String = "safe",
)

@Serializable
data class LeagueDivisionSnapshot(
    val roundId: String = "",
    val tier: String = "",
    val divisionId: String = "",
    val groupSize: Int = 30,
    val promoteCount: Int = 5,
    val relegateCount: Int = 5,
    val members: List<LeagueMemberDto> = emptyList(),
)

class LeagueRemoteDataSource(private val client: HttpClient) : LeagueRemote {
    override suspend fun fetchLatestIndex(): LeagueLatestIndex {
        val response = client.get(LEAGUES_LATEST_URL)
        if (response.status.value !in 200..299) {
            throw LeagueRemoteException("leagues latest fetch HTTP ${response.status.value}")
        }
        return LEAGUES_JSON.decodeFromString(response.bodyAsText())
    }

    override suspend fun fetchDivision(roundId: String, divisionId: String): LeagueDivisionSnapshot {
        val response = client.get(leaguesDivisionUrl(roundId, divisionId))
        if (response.status.value !in 200..299) {
            throw LeagueRemoteException("leagues division fetch HTTP ${response.status.value}")
        }
        return LEAGUES_JSON.decodeFromString(response.bodyAsText())
    }
}

class LeagueRemoteException(message: String) : Exception(message)
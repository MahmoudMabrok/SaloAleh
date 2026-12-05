package tools.mo3ta.salo.data.roundresults

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import tools.mo3ta.salo.domain.RoundResultsSnapshot
import tools.mo3ta.salo.domain.RoundResultsTopEntry

/** Published snapshot URL — GitHub Pages, committed after Aggregate All-Time closes a round. */
const val ROUND_RESULTS_LATEST_URL =
    "https://mahmoudmabrok.github.io/SaloAleh/round-results/latest.json"

internal val ROUND_RESULTS_JSON = Json { ignoreUnknownKeys = true }

interface RoundResultsRemote {
    suspend fun fetchLatest(): RoundResultsSnapshot
}

@Serializable
private data class RoundResultsTopEntryDto(
    val rank: Int = 0,
    val name: String = "",
    val countryCode: String? = null,
    val total: Int? = null,
    val scoreMasked: Boolean = false,
) {
    fun toDomain(): RoundResultsTopEntry? =
        if (rank <= 0) null
        else RoundResultsTopEntry(
            rank = rank,
            name = name,
            countryCode = countryCode.orEmpty(),
            total = total,
            scoreMasked = scoreMasked,
        )
}

@Serializable
private data class RoundResultsSnapshotDto(
    val round: String = "",
    val closedAt: String = "",
    val roundTotal: Int = 0,
    val playerCount: Int = 0,
    val top10: List<RoundResultsTopEntryDto> = emptyList(),
) {
    fun toDomain(): RoundResultsSnapshot = RoundResultsSnapshot(
        round = round,
        closedAt = closedAt,
        roundTotal = roundTotal,
        playerCount = playerCount,
        top10 = top10.mapNotNull { it.toDomain() },
    )
}

class RoundResultsRemoteDataSource(private val client: HttpClient) : RoundResultsRemote {
    override suspend fun fetchLatest(): RoundResultsSnapshot {
        val response = client.get(ROUND_RESULTS_LATEST_URL)
        if (response.status.value !in 200..299) {
            throw RoundResultsException("round-results fetch returned HTTP ${response.status.value}")
        }
        val text = response.bodyAsText()
        return ROUND_RESULTS_JSON.decodeFromString<RoundResultsSnapshotDto>(text).toDomain()
    }
}

class RoundResultsException(message: String) : Exception(message)
package tools.mo3ta.salo.data.rajab

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

const val RAJAB_MONTHLY_STATS_URL_BASE = "https://mo3ta.top/SaloAleh/rajab/monthly"

@Serializable
data class RajabMonthlyStatsFileDto(
    @SerialName("hijriMonthKey") val hijriMonthKey: String = "",
    val users: Map<String, RajabMonthlyUserDto> = emptyMap(),
)

@Serializable
data class RajabMonthlyUserDto(
    val wirdCounts: Map<String, Int> = emptyMap(),
)

interface RajabMonthlyStatsRemote {
    suspend fun fetchMonth(hijriMonthKey: String): Map<String, Int>
}

class RajabMonthlyStatsRemoteDataSource(
    private val client: HttpClient,
) : RajabMonthlyStatsRemote {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun fetchMonth(hijriMonthKey: String): Map<String, Int> {
        val url = "$RAJAB_MONTHLY_STATS_URL_BASE/$hijriMonthKey.json"
        val response = runCatching { client.get(url) }.getOrNull() ?: return emptyMap()
        if (response.status.value != 200) return emptyMap()
        val text = response.bodyAsText()
        val dto = runCatching { json.decodeFromString<RajabMonthlyStatsFileDto>(text) }.getOrNull()
            ?: return emptyMap()
        return dto.users.values
            .flatMap { it.wirdCounts.entries }
            .groupBy({ it.key }, { it.value })
            .mapValues { (_, counts) -> counts.maxOrNull() ?: 0 }
    }

    /** Per-user slice keyed by public id (sha256hex). */
    suspend fun fetchMonthForUser(hijriMonthKey: String, publicUidHex: String): Map<String, Int> {
        val url = "$RAJAB_MONTHLY_STATS_URL_BASE/$hijriMonthKey.json"
        val response = runCatching { client.get(url) }.getOrNull() ?: return emptyMap()
        if (response.status.value != 200) return emptyMap()
        val text = response.bodyAsText()
        val dto = runCatching { json.decodeFromString<RajabMonthlyStatsFileDto>(text) }.getOrNull()
            ?: return emptyMap()
        return dto.users[publicUidHex]?.wirdCounts.orEmpty()
    }
}
package tools.mo3ta.salo.data.rajab

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import tools.mo3ta.salo.domain.rajab.RajabLatestCounts
import tools.mo3ta.salo.domain.rajab.RajabLatestSnapshot

/** Published hourly snapshot — committed to main by `rajab-hourly.yml`. */
const val RAJAB_LATEST_URL = "https://mahmoudmabrok.github.io/SaloAleh/rajab/latest.json"

internal val RAJAB_LATEST_JSON = Json { ignoreUnknownKeys = true }

interface RajabLatestRemote {
    suspend fun fetchLatest(): RajabLatestSnapshot
}

@Serializable
internal data class RajabLatestCountsDto(
    val khatmaWird: Int = 0,
    val baqara: Int = 0,
    val salawat1000: Int = 0,
    val adhkarSabah: Int = 0,
    val adhkarMasa: Int = 0,
) {
    fun toDomain() = RajabLatestCounts(
        khatmaWird = khatmaWird.coerceAtLeast(0),
        baqara = baqara.coerceAtLeast(0),
        salawat1000 = salawat1000.coerceAtLeast(0),
        adhkarSabah = adhkarSabah.coerceAtLeast(0),
        adhkarMasa = adhkarMasa.coerceAtLeast(0),
    )
}

@Serializable
internal data class RajabLatestSnapshotDto(
    val generatedAt: String = "",
    val cairoDate: String = "",
    val counts: RajabLatestCountsDto = RajabLatestCountsDto(),
) {
    fun toDomain() = RajabLatestSnapshot(
        generatedAt = generatedAt,
        cairoDate = cairoDate,
        counts = counts.toDomain(),
    )
}

class RajabLatestRemoteDataSource(private val client: HttpClient) : RajabLatestRemote {
    override suspend fun fetchLatest(): RajabLatestSnapshot {
        val response = client.get(RAJAB_LATEST_URL)
        if (response.status.value !in 200..299) {
            throw RajabLatestException("rajab/latest fetch returned HTTP ${response.status.value}")
        }
        val text = response.bodyAsText()
        return RAJAB_LATEST_JSON.decodeFromString<RajabLatestSnapshotDto>(text).toDomain()
    }
}

class RajabLatestException(message: String) : Exception(message)
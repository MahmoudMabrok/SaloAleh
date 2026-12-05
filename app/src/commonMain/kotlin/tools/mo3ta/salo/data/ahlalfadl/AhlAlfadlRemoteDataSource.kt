package tools.mo3ta.salo.data.ahlalfadl

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import tools.mo3ta.salo.domain.AhlAlfadlEntry
import tools.mo3ta.salo.domain.AhlAlfadlSnapshot
import tools.mo3ta.salo.domain.sortAhlAlfadlEntries

/** Published snapshot URL — GitHub Pages, committed by the Ahl Al-Fadl / referral-stats workflows. */
const val AHL_ALFADL_URL = "https://mahmoudmabrok.github.io/SaloAleh/ahl-alfadl/latest.json"

internal val AHL_ALFADL_JSON = Json { ignoreUnknownKeys = true }

interface AhlAlfadlRemote {
    suspend fun fetchSnapshot(): AhlAlfadlSnapshot
}

@Serializable
internal data class AhlAlfadlEntryDto(
    val id: String = "",
    val name: String = "",
    val referralCount: Int = 0,
    val salawatTotal: Long = 0L,
    val countryCode: String = "",
) {
    fun toDomain(): AhlAlfadlEntry? =
        if (id.isBlank() || referralCount <= 0) {
            null
        } else {
            AhlAlfadlEntry(
                id = id,
                name = name.ifBlank { id },
                referralCount = referralCount,
                salawatTotal = salawatTotal.coerceAtLeast(0L),
                countryCode = countryCode,
            )
        }
}

@Serializable
internal data class AhlAlfadlSnapshotDto(
    val generatedAt: String = "",
    val date: String = "",
    val referrers: List<AhlAlfadlEntryDto> = emptyList(),
) {
    fun toDomain(): AhlAlfadlSnapshot = AhlAlfadlSnapshot(
        generatedAt = generatedAt,
        date = date,
        referrers = sortAhlAlfadlEntries(referrers.mapNotNull { it.toDomain() }),
    )
}

class AhlAlfadlRemoteDataSource(private val client: HttpClient) : AhlAlfadlRemote {

    override suspend fun fetchSnapshot(): AhlAlfadlSnapshot {
        val response = client.get(AHL_ALFADL_URL)
        if (response.status.value !in 200..299) {
            throw AhlAlfadlException("snapshot fetch returned HTTP ${response.status.value}")
        }
        val text = response.bodyAsText()
        return AHL_ALFADL_JSON.decodeFromString<AhlAlfadlSnapshotDto>(text).toDomain()
    }
}

class AhlAlfadlException(message: String) : Exception(message)

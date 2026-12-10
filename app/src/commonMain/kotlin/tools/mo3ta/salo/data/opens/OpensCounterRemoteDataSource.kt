package tools.mo3ta.salo.data.opens

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

const val APP_OPENS_COUNTER_URL = "https://visits.mo3ta.top/c/0KbzXLkF.json"

internal val OPENS_COUNTER_JSON = Json { ignoreUnknownKeys = true }

interface OpensCounterRemote {
    suspend fun fetchViews(): Long
}

@Serializable
internal data class OpensCounterResponseDto(
    val views: Long = 0L,
)

class OpensCounterRemoteDataSource(
    private val client: HttpClient,
) : OpensCounterRemote {

    override suspend fun fetchViews(): Long {
        val response = client.get(APP_OPENS_COUNTER_URL)
        if (response.status.value !in 200..299) {
            error("Opens counter HTTP ${response.status.value}")
        }
        return OPENS_COUNTER_JSON.decodeFromString<OpensCounterResponseDto>(response.bodyAsText())
            .views
            .coerceAtLeast(0L)
    }
}
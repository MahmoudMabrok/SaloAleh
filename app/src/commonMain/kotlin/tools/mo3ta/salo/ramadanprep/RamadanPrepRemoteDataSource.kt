package tools.mo3ta.salo.ramadanprep

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

class RamadanPrepRemoteDataSource(
    private val client: HttpClient,
    private val url: String = RamadanPrepConfig.REMOTE_JSON_URL,
) {
    suspend fun fetchJson(): String {
        val response = client.get(url)
        if (response.status.value !in 200..299) {
            error("HTTP ${response.status.value}")
        }
        return response.bodyAsText()
    }
}
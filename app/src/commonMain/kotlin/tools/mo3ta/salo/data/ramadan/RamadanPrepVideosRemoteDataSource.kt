package tools.mo3ta.salo.data.ramadan

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import tools.mo3ta.salo.domain.ramadan.RamadanPrepCatalog

class RamadanPrepVideosRemoteDataSource(
    private val client: HttpClient,
) {
    suspend fun fetch(): RamadanPrepCatalog =
        client.get(RamadanPrepVideosApi.REMOTE_URL).body<RamadanPrepVideosDto>().toDomain()
}
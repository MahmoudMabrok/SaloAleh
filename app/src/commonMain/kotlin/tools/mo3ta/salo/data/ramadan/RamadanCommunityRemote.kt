package tools.mo3ta.salo.data.ramadan

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import tools.mo3ta.salo.data.community.sanitizeOrigin
import tools.mo3ta.salo.domain.ramadan.RamadanRemoteConfig
import tools.mo3ta.salo.domain.ramadan.RamadanRemoteWindowMode

interface RamadanCommunityRemote {
    suspend fun fetchConfig(baseUrl: String): RamadanRemoteConfig?
    suspend fun fetchCommunityToday(baseUrl: String, dayKey: String): RamadanCommunityToday?
    suspend fun incrementCommunityToday(baseUrl: String, dayKey: String): RamadanCommunityToday?
}

data class RamadanCommunityToday(
    val enabled: Boolean,
    val count: Int = 0,
    val dayKey: String? = null,
)

class RamadanCommunityRemoteDataSource(
    private val client: HttpClient,
) : RamadanCommunityRemote {

    override suspend fun fetchConfig(baseUrl: String): RamadanRemoteConfig? {
        val root = sanitizeOrigin(baseUrl)
        if (root.isEmpty()) return null
        val response = client.get("$root/ramadan/config")
        if (response.status.value !in 200..299) return null
        return response.body<RamadanConfigDto>().toDomain()
    }

    override suspend fun fetchCommunityToday(baseUrl: String, dayKey: String): RamadanCommunityToday? {
        val root = sanitizeOrigin(baseUrl)
        if (root.isEmpty()) return null
        val response = client.get("$root/ramadan/community/today?dayKey=$dayKey")
        if (response.status.value !in 200..299) return null
        return response.body<RamadanCommunityTodayDto>().toDomain()
    }

    override suspend fun incrementCommunityToday(baseUrl: String, dayKey: String): RamadanCommunityToday? {
        val root = sanitizeOrigin(baseUrl)
        if (root.isEmpty()) return null
        val response = client.post("$root/ramadan/community/today") {
            contentType(ContentType.Application.Json)
            setBody(RamadanCommunityPostDto(dayKey))
        }
        if (response.status.value !in 200..299) return null
        return response.body<RamadanCommunityTodayDto>().toDomain()
    }

}

@Serializable
private data class RamadanConfigDto(
    val windowMode: String? = null,
    val manualStart: String? = null,
    val manualEnd: String? = null,
    val communityCounterEnabled: Boolean = false,
) {
    fun toDomain(): RamadanRemoteConfig = RamadanRemoteConfig(
        windowMode = RamadanRemoteWindowMode.fromWire(windowMode),
        manualStart = manualStart?.takeIf { it.isNotBlank() }?.let { kotlinx.datetime.LocalDate.parse(it) },
        manualEnd = manualEnd?.takeIf { it.isNotBlank() }?.let { kotlinx.datetime.LocalDate.parse(it) },
        communityCounterEnabled = communityCounterEnabled,
    )
}

@Serializable
private data class RamadanCommunityTodayDto(
    val enabled: Boolean = false,
    val count: Int = 0,
    val dayKey: String? = null,
) {
    fun toDomain() = RamadanCommunityToday(enabled, count, dayKey)
}

@Serializable
private data class RamadanCommunityPostDto(val dayKey: String)
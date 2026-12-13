package tools.mo3ta.salo.data.rajab

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import tools.mo3ta.salo.data.community.sanitizeOrigin
import tools.mo3ta.salo.domain.rajab.RajabWirdId

interface RajabCommunityRemote {
    suspend fun fetchCompletionCount(baseUrl: String, dayKey: String, wirdId: RajabWirdId): RajabWirdCompletionCount?
    suspend fun incrementCompletion(baseUrl: String, dayKey: String, wirdId: RajabWirdId): RajabWirdCompletionCount?
}

data class RajabWirdCompletionCount(
    val enabled: Boolean,
    val count: Int = 0,
    val dayKey: String? = null,
    val wirdId: String? = null,
)

class RajabCommunityRemoteDataSource(
    private val client: HttpClient,
) : RajabCommunityRemote {

    override suspend fun fetchCompletionCount(
        baseUrl: String,
        dayKey: String,
        wirdId: RajabWirdId,
    ): RajabWirdCompletionCount? {
        val root = sanitizeOrigin(baseUrl)
        if (root.isEmpty()) return null
        val response = client.get("$root/rajab/wird/completion?dayKey=$dayKey&wirdId=${wirdId.wire}")
        if (response.status.value !in 200..299) return null
        return response.body<RajabWirdCompletionDto>().toDomain()
    }

    override suspend fun incrementCompletion(
        baseUrl: String,
        dayKey: String,
        wirdId: RajabWirdId,
    ): RajabWirdCompletionCount? {
        val root = sanitizeOrigin(baseUrl)
        if (root.isEmpty()) return null
        val response = client.post("$root/rajab/wird/completion") {
            contentType(ContentType.Application.Json)
            setBody(RajabWirdCompletionPostDto(dayKey, wirdId.wire))
        }
        if (response.status.value !in 200..299) return null
        return response.body<RajabWirdCompletionDto>().toDomain()
    }
}

@Serializable
private data class RajabWirdCompletionDto(
    val enabled: Boolean = false,
    val count: Int = 0,
    val dayKey: String? = null,
    val wirdId: String? = null,
) {
    fun toDomain() = RajabWirdCompletionCount(enabled, count, dayKey, wirdId)
}

@Serializable
private data class RajabWirdCompletionPostDto(
    val dayKey: String,
    val wirdId: String,
)
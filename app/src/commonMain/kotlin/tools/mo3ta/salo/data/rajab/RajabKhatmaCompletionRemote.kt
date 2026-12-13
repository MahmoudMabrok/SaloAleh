package tools.mo3ta.salo.data.rajab

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import tools.mo3ta.salo.data.community.sanitizeOrigin

data class RajabKhatmaCompletionPayload(
    val uid: String,
    val khatmaId: String,
    val displayName: String,
    val countryCode: String?,
)

interface RajabKhatmaCompletionRemote {
    suspend fun reportCompletion(baseUrl: String, payload: RajabKhatmaCompletionPayload): Boolean
}

class RajabKhatmaCompletionRemoteDataSource(
    private val client: HttpClient,
) : RajabKhatmaCompletionRemote {

    override suspend fun reportCompletion(baseUrl: String, payload: RajabKhatmaCompletionPayload): Boolean {
        val root = sanitizeOrigin(baseUrl)
        if (root.isEmpty()) return false
        val response = client.post("$root/rajab/khatma/completion") {
            contentType(ContentType.Application.Json)
            setBody(
                RajabKhatmaCompletionPostDto(
                    uid = payload.uid,
                    khatmaId = payload.khatmaId,
                    displayName = payload.displayName,
                    countryCode = payload.countryCode,
                ),
            )
        }
        return response.status.value in 200..299
    }
}

@Serializable
private data class RajabKhatmaCompletionPostDto(
    val uid: String,
    val khatmaId: String,
    val displayName: String,
    val countryCode: String? = null,
)
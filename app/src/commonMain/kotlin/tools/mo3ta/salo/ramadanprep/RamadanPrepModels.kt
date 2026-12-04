package tools.mo3ta.salo.ramadanprep

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class RamadanPrepManifestDto(
    val version: Int = 0,
    val updatedAt: String = "",
    val sections: List<RamadanPrepSectionDto> = emptyList(),
    val videos: List<RamadanPrepVideoDto> = emptyList(),
)

@Serializable
data class RamadanPrepSectionDto(
    val id: String = "",
    val title: String = "",
    val order: Int = 0,
)

@Serializable
data class RamadanPrepVideoDto(
    val id: String = "",
    val title: String = "",
    val speaker: String = "",
    val durationSec: Int = 0,
    val youtubeId: String? = null,
    val url: String? = null,
    val thumbnailUrl: String? = null,
    val sectionId: String = "",
    @SerialName("order") val sortOrder: Int = 0,
)

data class RamadanPrepSection(
    val id: String,
    val title: String,
    val order: Int,
    val videos: List<RamadanPrepVideo>,
)

data class RamadanPrepVideo(
    val id: String,
    val title: String,
    val speaker: String,
    val durationSec: Int,
    val youtubeId: String?,
    val url: String?,
    val thumbnailUrl: String?,
    val sectionId: String,
    val sortOrder: Int,
)

data class RamadanPrepManifest(
    val version: Int,
    val updatedAt: String,
    val sections: List<RamadanPrepSection>,
)

enum class RamadanPrepContentSource {
    REMOTE,
    CACHE,
    BUNDLED,
}

data class RamadanPrepLoadResult(
    val manifest: RamadanPrepManifest?,
    val source: RamadanPrepContentSource,
    val usedStaleCacheOnFailure: Boolean = false,
)

val RAMADAN_PREP_JSON = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

fun parseRamadanPrepManifest(json: String): RamadanPrepManifest {
    val dto = RAMADAN_PREP_JSON.decodeFromString<RamadanPrepManifestDto>(json)
  return dto.toDomain()
}

private fun RamadanPrepManifestDto.toDomain(): RamadanPrepManifest {
    val grouped = videos
        .filter { it.id.isNotBlank() && it.sectionId.isNotBlank() }
        .map { it.toDomain() }
        .groupBy { it.sectionId }
    val builtSections = sections
        .filter { it.id.isNotBlank() }
        .sortedBy { it.order }
        .map { sectionDto ->
            RamadanPrepSection(
                id = sectionDto.id,
                title = sectionDto.title.ifBlank { sectionDto.id },
                order = sectionDto.order,
                videos = grouped[sectionDto.id].orEmpty().sortedBy { it.sortOrder },
            )
        }
    return RamadanPrepManifest(
        version = version,
        updatedAt = updatedAt,
        sections = builtSections,
    )
}

private fun RamadanPrepVideoDto.toDomain() = RamadanPrepVideo(
    id = id,
    title = title,
    speaker = speaker,
    durationSec = durationSec.coerceAtLeast(0),
    youtubeId = youtubeId?.trim()?.takeIf { it.isNotEmpty() },
    url = url?.trim()?.takeIf { it.isNotEmpty() },
    thumbnailUrl = thumbnailUrl?.trim()?.takeIf { it.isNotEmpty() },
    sectionId = sectionId,
    sortOrder = sortOrder,
)

fun RamadanPrepVideo.watchUrl(): String? {
    val id = youtubeId?.takeIf { isUsableVideoId(it) }
    if (id != null) return "https://www.youtube.com/watch?v=$id"
    return url?.takeIf { it.startsWith("http") }
}

fun RamadanPrepVideo.displayThumbnailUrl(): String? {
    thumbnailUrl?.let { if (it.startsWith("http")) return it }
    val id = youtubeId?.takeIf { isUsableVideoId(it) }
    if (id != null) return "https://img.youtube.com/vi/$id/hqdefault.jpg"
    return null
}

private fun isUsableVideoId(id: String): Boolean {
    val trimmed = id.trim()
    if (trimmed.isEmpty()) return false
    if (trimmed.startsWith("TODO", ignoreCase = true)) return false
    return true
}

fun formatDurationSec(totalSec: Int): String {
    val sec = totalSec.coerceAtLeast(0)
    val minutes = sec / 60
    val seconds = sec % 60
    return "%d:%02d".format(minutes, seconds)
}
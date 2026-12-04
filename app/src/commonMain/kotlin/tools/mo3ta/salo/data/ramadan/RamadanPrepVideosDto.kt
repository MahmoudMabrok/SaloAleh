package tools.mo3ta.salo.data.ramadan

import kotlinx.serialization.Serializable
import tools.mo3ta.salo.domain.ramadan.RamadanPrepCatalog
import tools.mo3ta.salo.domain.ramadan.RamadanPrepSection
import tools.mo3ta.salo.domain.ramadan.RamadanPrepVideo

@Serializable
data class RamadanPrepVideosDto(
    val version: Int = 1,
    val updatedAt: String = "",
    val sections: List<RamadanPrepSectionDto> = emptyList(),
    val videos: List<RamadanPrepVideoDto> = emptyList(),
)

@Serializable
data class RamadanPrepSectionDto(
    val id: String = "",
    val title: String = "",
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
    val order: Int = 0,
)

fun RamadanPrepVideosDto.toDomain(): RamadanPrepCatalog = RamadanPrepCatalog(
    version = version,
    updatedAt = updatedAt,
    sections = sections.map { RamadanPrepSection(it.id, it.title) }.filter { it.id.isNotBlank() },
    videos = videos.map {
        RamadanPrepVideo(
            id = it.id,
            title = it.title,
            speaker = it.speaker,
            durationSec = it.durationSec.coerceAtLeast(0),
            youtubeId = it.youtubeId?.takeIf { id -> id.isNotBlank() },
            url = it.url?.takeIf { u -> u.isNotBlank() },
            thumbnailUrl = it.thumbnailUrl?.takeIf { t -> t.isNotBlank() },
            sectionId = it.sectionId,
            order = it.order,
        )
    }.filter { it.id.isNotBlank() && it.sectionId.isNotBlank() },
)

fun parseRamadanPrepCatalogJson(json: String): RamadanPrepCatalog {
    val dto = kotlinx.serialization.json.Json {
        ignoreUnknownKeys = true
        isLenient = true
    }.decodeFromString(RamadanPrepVideosDto.serializer(), json)
    return dto.toDomain()
}
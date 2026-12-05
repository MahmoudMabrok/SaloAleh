package tools.mo3ta.salo.ramadanprep

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class RamadanPrepManifestDto(
    val version: Int = 0,
    val updatedAt: String = "",
    val title: String = "",
    val series: List<RamadanPrepSeriesDto> = emptyList(),
    val weeklyPlan: List<RamadanPrepWeekPlanDto> = emptyList(),
)

@Serializable
data class RamadanPrepSeriesDto(
    val id: String = "",
    val title: String = "",
    val speaker: String = "",
    val description: String = "",
    val order: Int = 0,
    val items: List<RamadanPrepItemDto> = emptyList(),
)

@Serializable
data class RamadanPrepItemDto(
    val id: String = "",
    val title: String = "",
    val type: String = "video",
    val url: String = "",
    val youtubeId: String? = null,
    val durationMinutes: Int? = null,
    val lessonCount: Int? = null,
    @SerialName("order") val sortOrder: Int = 0,
)

@Serializable
data class RamadanPrepWeekPlanDto(
    val week: Int = 0,
    val speaker: String = "",
    val topic: String = "",
)

enum class RamadanPrepItemType {
    VIDEO,
    PLAYLIST,
    SERIES,
    COURSE,
    WEBPAGE,
    ;

    companion object {
        fun fromRaw(raw: String): RamadanPrepItemType = when (raw.trim().lowercase()) {
            "playlist" -> PLAYLIST
            "series" -> SERIES
            "course" -> COURSE
            "webpage" -> WEBPAGE
            else -> VIDEO
        }
    }
}

data class RamadanPrepSeries(
    val id: String,
    val title: String,
    val speaker: String,
    val description: String,
    val order: Int,
    val items: List<RamadanPrepItem>,
)

data class RamadanPrepItem(
    val id: String,
    val title: String,
    val type: RamadanPrepItemType,
    val url: String,
    val youtubeId: String?,
    val durationMinutes: Int?,
    val lessonCount: Int?,
    val sortOrder: Int,
)

data class RamadanPrepWeekPlan(
    val week: Int,
    val speaker: String,
    val topic: String,
)

data class RamadanPrepManifest(
    val version: Int,
    val updatedAt: String,
    val title: String,
    val series: List<RamadanPrepSeries>,
    val weeklyPlan: List<RamadanPrepWeekPlan>,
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
    val builtSeries = series
        .filter { it.id.isNotBlank() }
        .sortedBy { it.order }
        .map { it.toDomain() }
    return RamadanPrepManifest(
        version = version,
        updatedAt = updatedAt,
        title = title,
        series = builtSeries,
        weeklyPlan = weeklyPlan
            .filter { it.week > 0 }
            .sortedBy { it.week }
            .map {
                RamadanPrepWeekPlan(
                    week = it.week,
                    speaker = it.speaker,
                    topic = it.topic,
                )
            },
    )
}

private fun RamadanPrepSeriesDto.toDomain() = RamadanPrepSeries(
    id = id,
    title = title.ifBlank { speaker.ifBlank { id } },
    speaker = speaker,
    description = description,
    order = order,
    items = items
        .filter { it.id.isNotBlank() && it.url.isNotBlank() }
        .map { it.toDomain() }
        .sortedBy { it.sortOrder },
)

private fun RamadanPrepItemDto.toDomain() = RamadanPrepItem(
    id = id,
    title = title,
    type = RamadanPrepItemType.fromRaw(type),
    url = url.trim(),
    youtubeId = youtubeId?.trim()?.takeIf { it.isNotEmpty() && !it.startsWith("TODO", ignoreCase = true) },
    durationMinutes = durationMinutes?.takeIf { it > 0 },
    lessonCount = lessonCount?.takeIf { it > 0 },
    sortOrder = sortOrder,
)

/** Opens the resource in an external browser; always uses the manifest URL. */
fun RamadanPrepItem.openUrl(): String? = url.takeIf { it.startsWith("http") }

fun formatDurationMinutes(minutes: Int): String {
    val m = minutes.coerceAtLeast(0)
    return if (m >= 60) {
        val h = m / 60
        val rem = m % 60
        if (rem == 0) "${h}:00:00" else "$h:${rem.toString().padStart(2, '0')}"
    } else {
        m.toString()
    }
}
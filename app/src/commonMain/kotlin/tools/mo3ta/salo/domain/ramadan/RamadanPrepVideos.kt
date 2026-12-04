package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalDate

data class RamadanPrepSection(
    val id: String,
    val title: String,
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
    val order: Int,
)

data class RamadanPrepCatalog(
    val version: Int,
    val updatedAt: String,
    val sections: List<RamadanPrepSection>,
    val videos: List<RamadanPrepVideo>,
) {
    fun sectionsWithVideos(): List<Pair<RamadanPrepSection, List<RamadanPrepVideo>>> {
        val bySection = videos.groupBy { it.sectionId }
        return sections.mapNotNull { section ->
            val list = bySection[section.id]?.sortedBy { it.order }.orEmpty()
            if (list.isEmpty()) null else section to list
        }
    }
}

fun shouldRefreshRamadanPrepCatalog(lastFetchedDate: LocalDate?, today: LocalDate): Boolean =
    lastFetchedDate == null || lastFetchedDate < today

fun formatRamadanPrepDuration(totalSec: Int): String {
    if (totalSec <= 0) return "—"
    val minutes = totalSec / 60
    val seconds = totalSec % 60
    return if (seconds == 0) "${minutes} د" else "${minutes}:${seconds.toString().padStart(2, '0')}"
}

fun ramadanPrepVideoWatchUrl(video: RamadanPrepVideo): String? {
    val direct = video.url?.trim().orEmpty()
    if (direct.startsWith("http")) return direct
    val id = video.youtubeId?.trim().orEmpty()
    if (id.isNotEmpty()) return "https://www.youtube.com/watch?v=$id"
    return null
}

/** Decorative thumbnail when no remote image loader is used; YouTube standard URL when id is set. */
fun ramadanPrepVideoThumbnailUrl(video: RamadanPrepVideo): String? {
    val custom = video.thumbnailUrl?.trim().orEmpty()
    if (custom.startsWith("http") && !custom.contains("TODO_")) return custom
    val id = video.youtubeId?.trim().orEmpty()
    if (id.isNotEmpty() && !id.startsWith("TODO_")) {
        return "https://img.youtube.com/vi/$id/hqdefault.jpg"
    }
    return null
}
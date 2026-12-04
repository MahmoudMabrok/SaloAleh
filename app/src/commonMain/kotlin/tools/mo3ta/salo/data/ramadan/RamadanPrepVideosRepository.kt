package tools.mo3ta.salo.data.ramadan

import kotlinx.datetime.LocalDate
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import tools.mo3ta.salo.domain.ramadan.RamadanPrepCatalog
import tools.mo3ta.salo.domain.ramadan.shouldRefreshRamadanPrepCatalog

class RamadanPrepVideosRepository(
    private val remote: RamadanPrepVideosRemoteDataSource,
    private val store: RamadanPrepVideosStore,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun loadCatalog(today: LocalDate, forceRefresh: Boolean = false): RamadanPrepCatalog {
        if (!forceRefresh && !shouldRefreshRamadanPrepCatalog(store.lastFetchedDate(), today)) {
            readCacheOrBundled()?.let { return it }
        }
        return try {
            val catalog = remote.fetch()
            persistCatalog(catalog, today)
            catalog
        } catch (_: Exception) {
            readCacheOrBundled()
                ?: RamadanPrepVideosBundled.loadFromComposeResources()
                ?: RamadanPrepVideosBundled.loadCatalog()
        }
    }

    fun markWatched(videoId: String) {
        store.markWatched(videoId)
    }

    fun isWatched(videoId: String): Boolean = store.isWatched(videoId)

    private fun readCacheOrBundled(): RamadanPrepCatalog? {
        val cached = store.cachedJson() ?: return null
        return runCatching { parseRamadanPrepCatalogJson(cached) }.getOrNull()
    }

    private fun persistCatalog(catalog: RamadanPrepCatalog, fetchedOn: LocalDate) {
        val dto = RamadanPrepVideosDto(
            version = catalog.version,
            updatedAt = catalog.updatedAt,
            sections = catalog.sections.map { RamadanPrepSectionDto(it.id, it.title) },
            videos = catalog.videos.map {
                RamadanPrepVideoDto(
                    id = it.id,
                    title = it.title,
                    speaker = it.speaker,
                    durationSec = it.durationSec,
                    youtubeId = it.youtubeId,
                    url = it.url,
                    thumbnailUrl = it.thumbnailUrl,
                    sectionId = it.sectionId,
                    order = it.order,
                )
            },
        )
        store.saveCache(json.encodeToString(dto), fetchedOn)
    }
}
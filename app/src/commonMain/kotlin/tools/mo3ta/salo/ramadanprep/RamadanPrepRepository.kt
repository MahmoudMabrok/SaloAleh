package tools.mo3ta.salo.ramadanprep

import kotlinx.coroutines.CancellationException
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

class RamadanPrepRepository(
    private val remote: RamadanPrepRemoteDataSource,
    private val store: RamadanPrepStore,
    private val todayCairoDay: () -> String = {
        Clock.System.todayIn(TimeZone.of("Africa/Cairo")).toString()
    },
    private val bundledJson: suspend () -> String = { readRamadanPrepBundledJson() },
) {

    suspend fun loadManifest(): RamadanPrepLoadResult {
        val today = todayCairoDay()
        val refresh = shouldRefreshRamadanPrepRemote(store.lastFetchedCairoDay, today)
        if (refresh) {
            try {
                val json = remote.fetchJson()
                val manifest = parseRamadanPrepManifest(json)
                store.cachedJson = json
                store.lastFetchedCairoDay = today
                return RamadanPrepLoadResult(
                    manifest = manifest,
                    source = RamadanPrepContentSource.REMOTE,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                return loadFromCacheOrBundled(usedStale = store.cachedJson != null)
            }
        }
        return loadFromCacheOrBundled(usedStale = false)
    }

    private suspend fun loadFromCacheOrBundled(usedStale: Boolean): RamadanPrepLoadResult {
        store.cachedJson?.let { cached ->
            return try {
                RamadanPrepLoadResult(
                    manifest = parseRamadanPrepManifest(cached),
                    source = RamadanPrepContentSource.CACHE,
                    usedStaleCacheOnFailure = usedStale,
                )
            } catch (_: Exception) {
                store.clearCache()
                loadBundled(usedStale)
            }
        }
        return loadBundled(usedStale)
    }

    private suspend fun loadBundled(usedStale: Boolean): RamadanPrepLoadResult {
        return try {
            val json = bundledJson()
            RamadanPrepLoadResult(
                manifest = parseRamadanPrepManifest(json),
                source = RamadanPrepContentSource.BUNDLED,
                usedStaleCacheOnFailure = usedStale,
            )
        } catch (_: Exception) {
            RamadanPrepLoadResult(null, RamadanPrepContentSource.BUNDLED, usedStale)
        }
    }
}
package tools.mo3ta.salo.featuredapps

import kotlinx.coroutines.CancellationException
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

class FeaturedAppsRepository(
    private val remote: FeaturedAppsRemoteDataSource,
    private val store: FeaturedAppsStore,
    private val todayCairoDay: () -> String = {
        Clock.System.todayIn(TimeZone.of("Africa/Cairo")).toString()
    },
    private val bundledJson: suspend () -> String = { readFeaturedAppsBundledJson() },
) {

    suspend fun loadManifest(): FeaturedAppsLoadResult {
        val today = todayCairoDay()
        val refresh = shouldRefreshFeaturedAppsRemote(store.lastFetchedCairoDay, today)
        if (refresh) {
            try {
                val json = remote.fetchJson()
                val manifest = parseFeaturedAppsManifest(json)
                store.cachedJson = json
                store.lastFetchedCairoDay = today
                return FeaturedAppsLoadResult(
                    manifest = manifest,
                    source = FeaturedAppsContentSource.REMOTE,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                return loadFromCacheOrBundled(usedStale = store.cachedJson != null)
            }
        }
        return loadFromCacheOrBundled(usedStale = false)
    }

    private suspend fun loadFromCacheOrBundled(usedStale: Boolean): FeaturedAppsLoadResult {
        store.cachedJson?.let { cached ->
            return try {
                FeaturedAppsLoadResult(
                    manifest = parseFeaturedAppsManifest(cached),
                    source = FeaturedAppsContentSource.CACHE,
                    usedStaleCacheOnFailure = usedStale,
                )
            } catch (_: Exception) {
                store.clearCache()
                loadBundled(usedStale)
            }
        }
        return loadBundled(usedStale)
    }

    private suspend fun loadBundled(usedStale: Boolean): FeaturedAppsLoadResult {
        return try {
            val json = bundledJson()
            FeaturedAppsLoadResult(
                manifest = parseFeaturedAppsManifest(json),
                source = FeaturedAppsContentSource.BUNDLED,
                usedStaleCacheOnFailure = usedStale,
            )
        } catch (_: Exception) {
            FeaturedAppsLoadResult(null, FeaturedAppsContentSource.BUNDLED, usedStale)
        }
    }
}
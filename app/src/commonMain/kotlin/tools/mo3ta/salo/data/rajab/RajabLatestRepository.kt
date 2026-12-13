package tools.mo3ta.salo.data.rajab

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import tools.mo3ta.salo.domain.rajab.RajabLatestSnapshot
import tools.mo3ta.salo.domain.rajab.RajabLatestSource

data class RajabLatestResult(
    val snapshot: RajabLatestSnapshot?,
    val source: RajabLatestSource,
)

class RajabLatestRepository(
    private val remote: RajabLatestRemote,
    private val store: RajabLatestStore,
) {

    suspend fun load(): RajabLatestResult {
        return try {
            val snapshot = withTimeout(FETCH_TIMEOUT_MS) { remote.fetchLatest() }
            store.cachedJson = RAJAB_LATEST_JSON.encodeToString(
                RajabLatestSnapshotDto.serializer(),
                RajabLatestSnapshotDto(
                    generatedAt = snapshot.generatedAt,
                    cairoDate = snapshot.cairoDate,
                    counts = RajabLatestCountsDto(
                        khatmaWird = snapshot.counts.khatmaWird,
                        baqara = snapshot.counts.baqara,
                        salawat1000 = snapshot.counts.salawat1000,
                        adhkarSabah = snapshot.counts.adhkarSabah,
                        adhkarMasa = snapshot.counts.adhkarMasa,
                    ),
                ),
            )
            RajabLatestResult(snapshot, RajabLatestSource.REMOTE)
        } catch (e: TimeoutCancellationException) {
            cachedResult() ?: RajabLatestResult(null, RajabLatestSource.EMPTY)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            cachedResult() ?: RajabLatestResult(null, RajabLatestSource.EMPTY)
        }
    }

    private fun cachedResult(): RajabLatestResult? {
        val cached = store.cachedJson ?: return null
        return try {
            val snapshot = RAJAB_LATEST_JSON.decodeFromString<RajabLatestSnapshotDto>(cached).toDomain()
            RajabLatestResult(snapshot, RajabLatestSource.CACHE)
        } catch (_: Exception) {
            store.clear()
            null
        }
    }

    companion object {
        const val FETCH_TIMEOUT_MS = 15_000L
    }
}
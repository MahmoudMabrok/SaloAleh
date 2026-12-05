package tools.mo3ta.salo.data.ahlalfadl

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import tools.mo3ta.salo.domain.AhlAlfadlSnapshot
import tools.mo3ta.salo.domain.AhlAlfadlSource

data class AhlAlfadlResult(
    val snapshot: AhlAlfadlSnapshot?,
    val source: AhlAlfadlSource,
)

/**
 * Remote-first reader for the published أهل الفضل snapshot:
 * REMOTE → CACHE → EMPTY. Never throws for ordinary failures.
 */
class AhlAlfadlRepository(
    private val remote: AhlAlfadlRemote,
    private val store: AhlAlfadlStore,
) {

    suspend fun load(): AhlAlfadlResult {
        return try {
            val snapshot = withTimeout(FETCH_TIMEOUT_MS) { remote.fetchSnapshot() }
            store.cachedJson = AHL_ALFADL_JSON.encodeToString(
                AhlAlfadlSnapshotDto.serializer(),
                toDto(snapshot),
            )
            AhlAlfadlResult(snapshot, AhlAlfadlSource.REMOTE)
        } catch (e: TimeoutCancellationException) {
            cachedResult() ?: AhlAlfadlResult(null, AhlAlfadlSource.EMPTY)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            cachedResult() ?: AhlAlfadlResult(null, AhlAlfadlSource.EMPTY)
        }
    }

    private fun cachedResult(): AhlAlfadlResult? {
        val cached = store.cachedJson ?: return null
        return try {
            val snapshot = AHL_ALFADL_JSON.decodeFromString<AhlAlfadlSnapshotDto>(cached).toDomain()
            AhlAlfadlResult(snapshot, AhlAlfadlSource.CACHE)
        } catch (_: Exception) {
            store.clear()
            null
        }
    }

    private fun toDto(snapshot: AhlAlfadlSnapshot): AhlAlfadlSnapshotDto = AhlAlfadlSnapshotDto(
        generatedAt = snapshot.generatedAt,
        date = snapshot.date,
        referrers = snapshot.referrers.map {
            AhlAlfadlEntryDto(it.id, it.name, it.referralCount, it.salawatTotal, it.countryCode)
        },
    )

    companion object {
        const val FETCH_TIMEOUT_MS = 15_000L
    }
}

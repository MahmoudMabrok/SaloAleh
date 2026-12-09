package tools.mo3ta.salo.data.opens

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Records one cold-start increment against the remote counter and exposes the latest
 * cached count for Settings. Network failures keep the last cached value.
 */
class OpensCounterRepository(
    private val remote: OpensCounterRemote,
    private val store: OpensCounterStore,
    private val fetchEnabled: () -> Boolean = { isOpensCounterFetchEnabled() },
) {

    private val _views = MutableStateFlow(store.cachedViews())
    val views: StateFlow<Long?> = _views.asStateFlow()

    suspend fun recordColdStart() {
        if (!fetchEnabled()) return
        try {
            val updated = remote.fetchViews()
            store.saveViews(updated)
            _views.value = updated
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Keep showing the cached value; cold start must never surface errors.
        }
    }

    /** Syncs [views] from [store] — used when tests seed cache before composition. */
    fun refreshFromStore() {
        _views.value = store.cachedViews()
    }
}
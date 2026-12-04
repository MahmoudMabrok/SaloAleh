package tools.mo3ta.salo.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tools.mo3ta.salo.ramadanprep.RamadanPrepContentSource
import tools.mo3ta.salo.ramadanprep.RamadanPrepManifest
import tools.mo3ta.salo.ramadanprep.RamadanPrepRepository
import tools.mo3ta.salo.ramadanprep.RamadanPrepStore
import tools.mo3ta.salo.ramadanprep.RamadanPrepVideo
import tools.mo3ta.salo.ramadanprep.isRamadanPrepEntryVisible

data class RamadanPrepUiState(
    val loading: Boolean = true,
    val manifest: RamadanPrepManifest? = null,
    val watchedIds: Set<String> = emptySet(),
    val offlineNotice: Boolean = false,
    val empty: Boolean = false,
    val loadFailed: Boolean = false,
)

class RamadanPrepViewModel(
    private val repository: RamadanPrepRepository,
    private val store: RamadanPrepStore,
) : ViewModel() {

    private val _state = MutableStateFlow(RamadanPrepUiState())
    val state: StateFlow<RamadanPrepUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(loading = true, loadFailed = false) }
        viewModelScope.launch {
            val result = repository.loadManifest()
            val manifest = result.manifest
            _state.update {
                it.copy(
                    loading = false,
                    manifest = manifest,
                    watchedIds = store.watchedIds(),
                    offlineNotice = result.usedStaleCacheOnFailure ||
                        result.source == RamadanPrepContentSource.BUNDLED,
                    empty = manifest?.sections?.all { s -> s.videos.isEmpty() } == true,
                    loadFailed = manifest == null,
                )
            }
        }
    }

    fun markWatched(video: RamadanPrepVideo) {
        store.markWatched(video.id)
        _state.update { it.copy(watchedIds = store.watchedIds()) }
    }

    fun shouldShowEntry(): Boolean =
        isRamadanPrepEntryVisible(forceVisible = store.isForceVisible())
}
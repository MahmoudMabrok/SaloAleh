package tools.mo3ta.salo.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tools.mo3ta.salo.featuredapps.FeaturedApp
import tools.mo3ta.salo.featuredapps.FeaturedAppsContentSource
import tools.mo3ta.salo.featuredapps.FeaturedAppsRepository

data class FeaturedAppsUiState(
    val loading: Boolean = true,
    val apps: List<FeaturedApp> = emptyList(),
    val offlineNotice: Boolean = false,
    val loadFailed: Boolean = false,
)

class FeaturedAppsViewModel(
    private val repository: FeaturedAppsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(FeaturedAppsUiState())
    val state: StateFlow<FeaturedAppsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(loading = true, loadFailed = false) }
        viewModelScope.launch {
            val result = repository.loadManifest()
            val apps = result.manifest?.apps.orEmpty()
            _state.update {
                it.copy(
                    loading = false,
                    apps = apps,
                    offlineNotice = result.usedStaleCacheOnFailure ||
                        result.source == FeaturedAppsContentSource.BUNDLED,
                    loadFailed = result.manifest == null,
                )
            }
        }
    }
}
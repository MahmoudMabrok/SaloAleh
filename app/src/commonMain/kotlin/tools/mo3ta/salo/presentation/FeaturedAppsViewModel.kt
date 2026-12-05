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
    val apps: List<FeaturedApp> = emptyList(),
    val offlineNotice: Boolean = false,
    val loadFailed: Boolean = false,
)

class FeaturedAppsViewModel(
    private val repository: FeaturedAppsRepository,
    bundledApps: List<FeaturedApp>,
) : ViewModel() {

    private val _state = MutableStateFlow(
        FeaturedAppsUiState(
            apps = bundledApps,
            offlineNotice = false,
        ),
    )
    val state: StateFlow<FeaturedAppsUiState> = _state.asStateFlow()

    init {
        refreshFromNetwork()
    }

    /** Keeps bundled apps on screen; updates in place when remote/cache returns. */
    fun refreshFromNetwork() {
        viewModelScope.launch {
            val result = repository.loadManifest()
            val fetched = result.manifest?.apps
            _state.update { current ->
                current.copy(
                    apps = fetched?.takeIf { it.isNotEmpty() } ?: current.apps,
                    offlineNotice = when (result.source) {
                        FeaturedAppsContentSource.REMOTE -> false
                        else -> result.usedStaleCacheOnFailure ||
                            result.source == FeaturedAppsContentSource.BUNDLED
                    },
                    loadFailed = fetched == null && current.apps.isEmpty(),
                )
            }
        }
    }
}
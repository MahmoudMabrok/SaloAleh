package tools.mo3ta.salo.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tools.mo3ta.salo.data.ahlalfadl.AhlAlfadlRepository
import tools.mo3ta.salo.data.ahlalfadl.AhlAlfadlResult
import tools.mo3ta.salo.domain.AhlAlfadlSnapshot
import tools.mo3ta.salo.domain.AhlAlfadlSource

data class AhlAlfadlUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val snapshotDate: String = "",
    val source: AhlAlfadlSource = AhlAlfadlSource.EMPTY,
    val snapshot: AhlAlfadlSnapshot? = null,
) {
    val showingStale: Boolean get() = source == AhlAlfadlSource.CACHE
}

class AhlAlfadlViewModel(
    private val repository: AhlAlfadlRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AhlAlfadlUiState())
    val uiState: StateFlow<AhlAlfadlUiState> = _uiState.asStateFlow()

    init {
        load(initial = true)
    }

    fun load(initial: Boolean = false) {
        _uiState.update {
            it.copy(isLoading = initial, isRefreshing = !initial)
        }
        viewModelScope.launch {
            val result: AhlAlfadlResult = try {
                repository.load()
            } catch (_: Exception) {
                AhlAlfadlResult(null, AhlAlfadlSource.EMPTY)
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    snapshotDate = result.snapshot?.date ?: "",
                    source = result.source,
                    snapshot = result.snapshot,
                )
            }
        }
    }
}

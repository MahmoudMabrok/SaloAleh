package tools.mo3ta.salo.presentation.ramadan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import tools.mo3ta.salo.data.ramadan.RamadanPrepVideosRepository
import tools.mo3ta.salo.domain.ramadan.RamadanPrepCatalog
import tools.mo3ta.salo.domain.ramadan.RamadanPrepVideo
import tools.mo3ta.salo.domain.ramadan.ramadanPrepVideoThumbnailUrl
import tools.mo3ta.salo.domain.ramadan.formatRamadanPrepDuration
import tools.mo3ta.salo.domain.ramadan.ramadanPrepVideoWatchUrl

data class RamadanPrepVideoRowUi(
    val id: String,
    val title: String,
    val speaker: String,
    val durationLabel: String,
    val thumbnailUrl: String?,
    val watched: Boolean,
    val watchUrl: String?,
)

data class RamadanPrepSectionUi(
    val id: String,
    val title: String,
    val videos: List<RamadanPrepVideoRowUi>,
)

data class RamadanPrepUiState(
    val loading: Boolean = true,
    val sections: List<RamadanPrepSectionUi> = emptyList(),
    val error: Boolean = false,
)

class RamadanPrepViewModel(
    private val repository: RamadanPrepVideosRepository,
) : ViewModel() {

    private val cairoTz = TimeZone.of("Africa/Cairo")
    private val _state = MutableStateFlow(RamadanPrepUiState())
    val state: StateFlow<RamadanPrepUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = false) }
            val today = Clock.System.todayIn(cairoTz)
            runCatching { repository.loadCatalog(today) }
                .onSuccess { catalog ->
                    _state.value = RamadanPrepUiState(
                        loading = false,
                        sections = catalog.toSectionUi(repository),
                        error = false,
                    )
                }
                .onFailure {
                    _state.value = RamadanPrepUiState(loading = false, sections = emptyList(), error = true)
                }
        }
    }

    fun onVideoOpened(videoId: String) {
        repository.markWatched(videoId)
        _state.update { current ->
            current.copy(
                sections = current.sections.map { section ->
                    section.copy(
                        videos = section.videos.map { row ->
                            if (row.id == videoId) row.copy(watched = true) else row
                        },
                    )
                },
            )
        }
    }

    private fun RamadanPrepCatalog.toSectionUi(
        repository: RamadanPrepVideosRepository,
    ): List<RamadanPrepSectionUi> =
        sectionsWithVideos().map { (section, videos) ->
            RamadanPrepSectionUi(
                id = section.id,
                title = section.title,
                videos = videos.map { it.toRowUi(repository) },
            )
        }

    private fun RamadanPrepVideo.toRowUi(repository: RamadanPrepVideosRepository): RamadanPrepVideoRowUi =
        RamadanPrepVideoRowUi(
            id = id,
            title = title,
            speaker = speaker,
            durationLabel = formatRamadanPrepDuration(durationSec),
            thumbnailUrl = ramadanPrepVideoThumbnailUrl(this),
            watched = repository.isWatched(id),
            watchUrl = ramadanPrepVideoWatchUrl(this),
        )
}
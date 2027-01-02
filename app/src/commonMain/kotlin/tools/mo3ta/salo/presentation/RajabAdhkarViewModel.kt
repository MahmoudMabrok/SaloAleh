package tools.mo3ta.salo.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import tools.mo3ta.salo.data.rajab.RajabAdhkarCatalog
import tools.mo3ta.salo.data.rajab.RajabAdhkarItem
import tools.mo3ta.salo.data.rajab.RajabAdhkarPeriod
import tools.mo3ta.salo.data.engagement.DailyGoalHapticFeedback
import tools.mo3ta.salo.data.rajab.RajabAdhkarStore

data class RajabAdhkarUiState(
    val period: RajabAdhkarPeriod = RajabAdhkarPeriod.Morning,
    val counts: Map<String, Int> = emptyMap(),
    val items: List<RajabAdhkarItem> = RajabAdhkarCatalog.forPeriod(RajabAdhkarPeriod.Morning),
) {
    val periodComplete: Boolean
        get() = items.all { (counts[it.id] ?: 0) >= it.targetCount }
}

class RajabAdhkarViewModel(
    private val store: RajabAdhkarStore,
    private val rajabPrepViewModel: RajabPrepViewModel,
    private val dailyGoalHaptic: DailyGoalHapticFeedback,
) : ViewModel() {

    private val today get() = Clock.System.todayIn(TimeZone.of("Africa/Cairo"))

    private val _state = MutableStateFlow(RajabAdhkarUiState())
    val state: StateFlow<RajabAdhkarUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun selectPeriod(period: RajabAdhkarPeriod) {
        _state.update {
            it.copy(
                period = period,
                items = RajabAdhkarCatalog.forPeriod(period),
                counts = loadCounts(period),
            )
        }
    }

    fun tapDhikr(itemId: String) {
        val item = _state.value.items.firstOrNull { it.id == itemId }
            ?: RajabAdhkarCatalog.forPeriod(_state.value.period).firstOrNull { it.id == itemId }
        val target = item?.targetCount ?: return
        val before = store.count(today, itemId)
        store.increment(today, itemId)
        dailyGoalHaptic.onCountIncreased(before, before + 1, target)
        refreshCounts()
        rajabPrepViewModel.refresh()
    }

    fun refresh() {
        val period = _state.value.period
        _state.update {
            it.copy(items = RajabAdhkarCatalog.forPeriod(period), counts = loadCounts(period))
        }
    }

    private fun refreshCounts() {
        _state.update { it.copy(counts = loadCounts(it.period)) }
    }

    private fun loadCounts(period: RajabAdhkarPeriod): Map<String, Int> =
        RajabAdhkarCatalog.forPeriod(period).associate { it.id to store.count(today, it.id) }
}
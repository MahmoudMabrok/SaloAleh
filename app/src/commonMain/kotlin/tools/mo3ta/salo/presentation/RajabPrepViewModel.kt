package tools.mo3ta.salo.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore
import tools.mo3ta.salo.data.community.ExperiencesApiOrigin
import tools.mo3ta.salo.data.engagement.DailyGoalStore
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.rajab.RajabAdhkarPeriod
import tools.mo3ta.salo.data.rajab.RajabAdhkarStore
import tools.mo3ta.salo.data.rajab.RajabCommunityRemote
import tools.mo3ta.salo.data.rajab.RajabWirdAttestationStore
import tools.mo3ta.salo.domain.ALBAQARA_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.dailyWirdTarget
import tools.mo3ta.salo.domain.isWirdDone
import tools.mo3ta.salo.domain.rajab.RAJAB_SALAWAT_DAILY_TARGET
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.isRajabMonthOn
import tools.mo3ta.salo.domain.rajab.isRajabPrepSeasonOn
import tools.mo3ta.salo.domain.rajab.khatmaPlanForRajabEnd
import tools.mo3ta.salo.domain.rajab.previewRajabKhatmaPagesPerDay
import tools.mo3ta.salo.domain.rajab.rajabHijriYearForPrep

data class RajabWorksUiState(
    val visible: Boolean = false,
    val teaserOnChallenges: Boolean = false,
    val today: LocalDate = LocalDate.fromEpochDays(0),
    val khatmaReadCount: Int = 0,
    val khatmaTodayNew: Int = 0,
    val khatmaWirdTarget: Int = 0,
    val khatmaWirdDone: Boolean = false,
    val khatmaRajabPagesPreview: Int? = null,
    val khatmaGoalIsRajabEnd: Boolean = false,
    val alBaqaraToday: Int = 0,
    val alBaqaraDone: Boolean = false,
    val salawatToday: Int = 0,
    val salawatDone: Boolean = false,
    val adhkarMorningDone: Boolean = false,
    val adhkarEveningDone: Boolean = false,
    val communityCounts: Map<RajabWirdId, Int> = emptyMap(),
)

class RajabPrepViewModel(
    private val khatmaStore: KhatmaStore,
    private val alBaqaraStore: AlBaqaraChallengeStore,
    private val dailyGoalStore: DailyGoalStore,
    private val adhkarStore: RajabAdhkarStore,
    private val attestationStore: RajabWirdAttestationStore,
    private val communityRemote: RajabCommunityRemote,
    private val apiOrigin: ExperiencesApiOrigin,
) : ViewModel() {

    private val cairoToday: LocalDate
        get() = Clock.System.todayIn(TimeZone.of("Africa/Cairo"))

    private val _state = MutableStateFlow(RajabWorksUiState())
    val state: StateFlow<RajabWorksUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val today = cairoToday
        val visible = isRajabPrepSeasonOn(today)
        val teaser = isRajabMonthOn(today)
        if (!visible) {
            _state.value = RajabWorksUiState(visible = false, teaserOnChallenges = teaser, today = today)
            return
        }
        val khatma = khatmaStore.current(today)
        val readCount = khatma.pages.size
        val todayNew = khatmaStore.todayNewCount(today)
        val hijriYear = rajabHijriYearForPrep(today)
        val goalDate = hijriYear?.let { khatmaStore.goalDate(khatma.number) }
        val rajabEnd = hijriYear?.let { tools.mo3ta.salo.domain.rajab.lastDayOfRajabGregorian(it) }
        val goalIsRajab = goalDate != null && rajabEnd != null && goalDate == rajabEnd
        val wirdTarget = if (goalDate != null && !khatma.isComplete) {
            dailyWirdTarget(readCount, todayNew, today, goalDate)
        } else {
            0
        }
        val khatmaDone = isWirdDone(todayNew, wirdTarget)
        val preview = hijriYear?.let {
            if (isRajabMonthOn(today)) previewRajabKhatmaPagesPerDay(today, it, readCount) else null
        }
        val alBaqara = alBaqaraStore.todayCount(today)
        val salawat = dailyGoalStore.todayProgress(today)
        _state.update {
            it.copy(
                visible = true,
                teaserOnChallenges = teaser,
                today = today,
                khatmaReadCount = readCount,
                khatmaTodayNew = todayNew,
                khatmaWirdTarget = wirdTarget,
                khatmaWirdDone = khatmaDone,
                khatmaRajabPagesPreview = preview,
                khatmaGoalIsRajabEnd = goalIsRajab,
                alBaqaraToday = alBaqara,
                alBaqaraDone = alBaqara >= ALBAQARA_CHALLENGE_DAILY_GOAL,
                salawatToday = salawat,
                salawatDone = salawat >= RAJAB_SALAWAT_DAILY_TARGET,
                adhkarMorningDone = adhkarStore.isPeriodComplete(today, RajabAdhkarPeriod.Morning),
                adhkarEveningDone = adhkarStore.isPeriodComplete(today, RajabAdhkarPeriod.Evening),
            )
        }
        loadCommunityCounts(today)
    }

    fun applyRajabKhatmaGoal() {
        val today = cairoToday
        val hijriYear = rajabHijriYearForPrep(today) ?: return
        if (!isRajabMonthOn(today)) return
        val plan = khatmaPlanForRajabEnd(
            today = today,
            hijriYear = hijriYear,
            uniquePagesRead = khatmaStore.current(today).pages.size,
            newUniquePagesToday = khatmaStore.todayNewCount(today),
        ) ?: return
        val khatma = khatmaStore.current(today)
        khatmaStore.setGoal(khatma.number, plan.goalDate)
        refresh()
    }

    fun attestWird(wirdId: RajabWirdId, objectiveDone: Boolean) {
        if (!objectiveDone) return
        val today = cairoToday
        if (attestationStore.isAttested(today, wirdId)) return
        attestationStore.attest(today, wirdId)
        viewModelScope.launch {
            publishCommunityOnce(today, wirdId)
            refresh()
        }
    }

    fun isAttested(wirdId: RajabWirdId): Boolean =
        attestationStore.isAttested(cairoToday, wirdId)

    private suspend fun publishCommunityOnce(today: LocalDate, wirdId: RajabWirdId) {
        if (attestationStore.communityPosted(today, wirdId)) return
        val origin = apiOrigin.current() ?: return
        val result = communityRemote.incrementCompletion(origin, today.toString(), wirdId) ?: return
        if (result.enabled) {
            attestationStore.markCommunityPosted(today, wirdId)
            _state.update { s ->
                s.copy(communityCounts = s.communityCounts + (wirdId to result.count))
            }
        }
    }

    private fun loadCommunityCounts(today: LocalDate) {
        viewModelScope.launch {
            val origin = apiOrigin.current() ?: return@launch
            val dayKey = today.toString()
            val ids = RajabWirdId.entries
            val counts = mutableMapOf<RajabWirdId, Int>()
            for (id in ids) {
                val row = communityRemote.fetchCompletionCount(origin, dayKey, id) ?: continue
                if (row.enabled && row.count > 0) counts[id] = row.count
            }
            if (counts.isNotEmpty()) {
                _state.update { it.copy(communityCounts = it.communityCounts + counts) }
            }
        }
    }
}
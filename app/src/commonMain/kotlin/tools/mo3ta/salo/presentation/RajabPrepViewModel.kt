package tools.mo3ta.salo.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tools.mo3ta.salo.data.rajab.RajabWirdCompletionsWriter
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore
import tools.mo3ta.salo.data.engagement.DailyGoalStore
import tools.mo3ta.salo.data.quran.HijriMonthDistinctMushafPagesStore
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.rajab.RajabAdhkarPeriod
import tools.mo3ta.salo.data.rajab.RajabAdhkarStore
import tools.mo3ta.salo.data.rajab.RajabLatestRepository
import tools.mo3ta.salo.data.rajab.RajabMonthlyStatsRemoteDataSource
import tools.mo3ta.salo.data.rajab.RajabSadaqaRepository
import tools.mo3ta.salo.data.rajab.RajabWirdAttestationStore
import tools.mo3ta.salo.data.rajab.RajabWirdMonthlyStatsStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.rajab.RajabPrepMonthStatsSnapshot
import tools.mo3ta.salo.domain.rajab.hasHijriMonthEnded
import tools.mo3ta.salo.domain.rajab.hijriMonthKeyForPrepMonth
import tools.mo3ta.salo.domain.rajab.isInLastThreeDaysOfHijriMonth
import tools.mo3ta.salo.domain.rajab.parseHijriMonthKey
import tools.mo3ta.salo.domain.rajab.rajabAlBaqaraDayProgress
import tools.mo3ta.salo.domain.rajab.rajabKhatmaWirdProgress
import tools.mo3ta.salo.domain.rajab.RajabPrepMonth
import tools.mo3ta.salo.domain.rajab.rajabSalawatDayProgress
import tools.mo3ta.salo.domain.rajab.RajabFinishersSnapshot
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.firstDayOfShabanGregorian
import tools.mo3ta.salo.domain.rajab.formatFirstShabanHijriLine
import tools.mo3ta.salo.domain.rajab.RajabSadaqaCardSnapshot
import tools.mo3ta.salo.domain.rajab.rajabHijriMonthForPrepMonth
import tools.mo3ta.salo.domain.rajab.rajabSadaqaCardSnapshot
import tools.mo3ta.salo.domain.rajab.formatGregorianDateLine
import tools.mo3ta.salo.domain.rajab.isRajabMonthOn
import tools.mo3ta.salo.domain.rajab.isRajabPrepSeasonOn
import tools.mo3ta.salo.domain.rajab.isShabanMonthOn
import tools.mo3ta.salo.domain.rajab.khatmaPlanForRajabEnd
import tools.mo3ta.salo.domain.rajab.khatmaPlanForShabanEnd
import tools.mo3ta.salo.domain.rajab.lastDayOfRajabGregorian
import tools.mo3ta.salo.domain.rajab.lastDayOfShabanGregorian
import tools.mo3ta.salo.domain.rajab.previewRajabKhatmaPagesPerDay
import tools.mo3ta.salo.domain.rajab.previewShabanKhatmaPagesPerDay
import tools.mo3ta.salo.domain.rajab.rajabHijriYearForPrep
import tools.mo3ta.salo.domain.rajab.shabanHijriYearForPrep

data class RajabWorksUiState(
    val visible: Boolean = false,
    val teaserOnChallenges: Boolean = false,
    val showRajabSection: Boolean = false,
    val showShabanSection: Boolean = false,
    val shabanUnlocked: Boolean = false,
    val shabanOpensOnHijriLine: String = "",
    val shabanOpensOnGregorianLine: String = "",
    val today: LocalDate = LocalDate.fromEpochDays(0),
    val khatmaReadCount: Int = 0,
    val khatmaLastPage: Int? = null,
    val khatmaTodayNew: Int = 0,
    val khatmaWirdTarget: Int = 0,
    val khatmaWirdDone: Boolean = false,
    val khatmaRajabPagesPreview: Int? = null,
    val khatmaShabanPagesPreview: Int? = null,
    val khatmaGoalIsRajabEnd: Boolean = false,
    val khatmaGoalIsShabanEnd: Boolean = false,
    /** Distinct Mushaf pages credited in the Rajab Hijri month (for the Rajab works card). */
    val khatmaDistinctPagesRajabMonth: Int = 0,
    /** Distinct Mushaf pages credited in the Shaʿbān Hijri month (for the Shaʿbān works card). */
    val khatmaDistinctPagesShabanMonth: Int = 0,
    val alBaqaraToday: Int = 0,
    val alBaqaraDone: Boolean = false,
    val salawatToday: Int = 0,
    val salawatDone: Boolean = false,
    val adhkarMorningDone: Boolean = false,
    val adhkarEveningDone: Boolean = false,
    val communityCounts: Map<RajabWirdId, Int> = emptyMap(),
    val communityFinishers: RajabFinishersSnapshot = RajabFinishersSnapshot(),
    val communityCountsLoading: Boolean = false,
    val attestedWirdIds: Set<RajabWirdId> = emptySet(),
    val pendingCelebration: RajabWirdId? = null,
    val sadaqaDailyTotal: Long = 0,
    val communitySadaqaTodayTotal: Long = 0,
    /** Raw community month sum from `latest.json` (current Cairo Hijri month on the server). */
    val communitySadaqaMonthTotal: Long = 0,
    val sadaqaRajabCard: RajabSadaqaCardSnapshot = RajabSadaqaCardSnapshot(),
    val sadaqaShabanCard: RajabSadaqaCardSnapshot = RajabSadaqaCardSnapshot(),
)

fun RajabWorksUiState.sadaqaCardFor(prepMonth: RajabPrepMonth): RajabSadaqaCardSnapshot =
    when (prepMonth) {
        RajabPrepMonth.Rajab -> sadaqaRajabCard
        RajabPrepMonth.Shaban -> sadaqaShabanCard
    }

class RajabPrepViewModel(
    private val khatmaStore: KhatmaStore,
    private val hijriMonthDistinctPages: HijriMonthDistinctMushafPagesStore,
    private val alBaqaraStore: AlBaqaraChallengeStore,
    private val dailyGoalStore: DailyGoalStore,
    private val adhkarStore: RajabAdhkarStore,
    private val attestationStore: RajabWirdAttestationStore,
    private val monthlyStatsStore: RajabWirdMonthlyStatsStore,
    private val monthlyStatsRemote: RajabMonthlyStatsRemoteDataSource,
    private val sessionStore: MohamedLoversSessionStore,
    private val completionsClient: RajabWirdCompletionsWriter,
    private val latestRepository: RajabLatestRepository,
    private val sadaqaRepository: RajabSadaqaRepository,
) : ViewModel() {

    private val cairoToday: LocalDate
        get() = Clock.System.todayIn(TimeZone.of("Africa/Cairo"))

    private val _activePrepMonth = MutableStateFlow(RajabPrepMonth.Rajab)
    val activePrepMonth: StateFlow<RajabPrepMonth> = _activePrepMonth.asStateFlow()

    private val _state = MutableStateFlow(RajabWorksUiState())
    val state: StateFlow<RajabWorksUiState> = _state.asStateFlow()

    private var lastObjectiveSnapshot: Map<RajabWirdId, Boolean> = emptyMap()
    private var objectiveBaselineSeeded = false

    private val restoredMonthKeys = mutableSetOf<String>()

    init {
        refresh()
        viewModelScope.launch {
            merge(
                dailyGoalStore.progressEvents,
                khatmaStore.progressEvents,
                alBaqaraStore.progressEvents,
                adhkarStore.progressEvents,
                sadaqaRepository.progressEvents,
            ).collect { refresh() }
        }
    }

    fun onScreenEntered() {
        refresh()
        maybeRestoreMonthlyStatsFromRemote()
    }

    private fun maybeRestoreMonthlyStatsFromRemote() {
        val today = cairoToday
        for (prepMonth in RajabPrepMonth.entries) {
            val monthKey = hijriMonthKeyForPrepMonth(prepMonth, today) ?: continue
            if (monthKey in restoredMonthKeys) continue
            restoredMonthKeys.add(monthKey)
            viewModelScope.launch {
                val publicId = sessionStore.getOrCreateUid()
                val floors = monthlyStatsRemote.fetchMonthForUser(monthKey, publicId)
                monthlyStatsStore.mergeRestoredFloors(monthKey, floors)
            }
        }
    }

    fun setActivePrepMonth(month: RajabPrepMonth) {
        _activePrepMonth.value = month
    }

    fun refresh() {
        val today = cairoToday
        val inPrepSeason = isRajabPrepSeasonOn(today)
        val inRajab = isRajabMonthOn(today)
        val inShaban = isShabanMonthOn(today)
        val teaser = inRajab
        if (!inPrepSeason) {
            _state.value = RajabWorksUiState(visible = false, teaserOnChallenges = teaser, today = today)
            return
        }
        val khatma = khatmaStore.current(today)
        val readCount = khatma.pages.size
        val todayNew = khatmaStore.todayNewCount(today)
        val rajabHijriYear = rajabHijriYearForPrep(today)
        val shabanHijriYear = shabanHijriYearForPrep(today)
        val goalDate = khatmaStore.goalDate(khatma.number)
        val rajabEnd = rajabHijriYear?.let { lastDayOfRajabGregorian(it) }
        val shabanEnd = shabanHijriYear?.let { lastDayOfShabanGregorian(it) }
        val goalIsRajab = goalDate != null && rajabEnd != null && goalDate == rajabEnd
        val goalIsShaban = goalDate != null && shabanEnd != null && goalDate == shabanEnd
        val khatmaProgress = rajabKhatmaWirdProgress(
            uniquePagesRead = readCount,
            todayNew = todayNew,
            today = today,
            goalDate = goalDate,
            khatmaComplete = khatma.isComplete,
        )
        val rajabPreview = rajabHijriYear?.let {
            if (inRajab) previewRajabKhatmaPagesPerDay(today, it, readCount) else null
        }
        val shabanPreview = shabanHijriYear?.let {
            if (inShaban) previewShabanKhatmaPagesPerDay(today, it, readCount) else null
        }
        val rajabMonthKey = hijriMonthKeyForPrepMonth(RajabPrepMonth.Rajab, today)
        val shabanMonthKey = hijriMonthKeyForPrepMonth(RajabPrepMonth.Shaban, today)
        val distinctRajab = rajabMonthKey?.let { hijriMonthDistinctPages.distinctCount(it) } ?: 0
        val distinctShaban = shabanMonthKey?.let { hijriMonthDistinctPages.distinctCount(it) } ?: 0
        val shabanStartGregorian = shabanHijriYear?.let { firstDayOfShabanGregorian(it) }
        val shabanOpensLine = shabanHijriYear?.let { formatFirstShabanHijriLine(it) }.orEmpty()
        val shabanOpensGregorianLine =
            shabanStartGregorian?.let { formatGregorianDateLine(it) }.orEmpty()
        val alBaqaraProgress = rajabAlBaqaraDayProgress(alBaqaraStore.todayCount(today))
        val salawatProgress = rajabSalawatDayProgress(dailyGoalStore.todayProgress(today))
        if (inShaban) {
            _activePrepMonth.value = RajabPrepMonth.Shaban
        } else if (inRajab) {
            _activePrepMonth.value = RajabPrepMonth.Rajab
        }
        val prepMonth = _activePrepMonth.value
        val attestedIds = RajabWirdId.entries.filter { id ->
            attestationStore.isAttested(today, id, prepMonth)
        }.toSet()
        val objectives = buildObjectiveMap(
            khatmaDone = khatmaProgress.objectiveMet,
            alBaqaraDone = alBaqaraProgress.objectiveMet,
            salawatDone = salawatProgress.objectiveMet,
            adhkarMorningDone = adhkarStore.isPeriodComplete(today, RajabAdhkarPeriod.Morning),
            adhkarEveningDone = adhkarStore.isPeriodComplete(today, RajabAdhkarPeriod.Evening),
        )
        val pendingCelebration = if (!objectiveBaselineSeeded) {
            objectiveBaselineSeeded = true
            lastObjectiveSnapshot = objectives
            objectives.filter { (id, done) -> done && id !in attestedIds }.keys.firstOrNull()
        } else {
            val newlyCompleted = objectives.filter { (id, done) ->
                done && lastObjectiveSnapshot[id] != true && id !in attestedIds
            }.keys
            lastObjectiveSnapshot = objectives
            _state.value.pendingCelebration ?: newlyCompleted.firstOrNull()
        }
        _state.update {
            it.copy(
                visible = true,
                teaserOnChallenges = teaser,
                showRajabSection = inRajab,
                showShabanSection = true,
                shabanUnlocked = inShaban,
                shabanOpensOnHijriLine = shabanOpensLine,
                shabanOpensOnGregorianLine = shabanOpensGregorianLine,
                today = today,
                khatmaReadCount = readCount,
                khatmaLastPage = khatma.lastPage,
                khatmaTodayNew = khatmaProgress.todayNew,
                khatmaWirdTarget = khatmaProgress.target,
                khatmaWirdDone = khatmaProgress.objectiveMet,
                khatmaRajabPagesPreview = rajabPreview,
                khatmaShabanPagesPreview = shabanPreview,
                khatmaGoalIsRajabEnd = goalIsRajab,
                khatmaGoalIsShabanEnd = goalIsShaban,
                khatmaDistinctPagesRajabMonth = distinctRajab,
                khatmaDistinctPagesShabanMonth = distinctShaban,
                alBaqaraToday = alBaqaraProgress.count,
                alBaqaraDone = alBaqaraProgress.objectiveMet,
                salawatToday = salawatProgress.count,
                salawatDone = salawatProgress.objectiveMet,
                adhkarMorningDone = adhkarStore.isPeriodComplete(today, RajabAdhkarPeriod.Morning),
                adhkarEveningDone = adhkarStore.isPeriodComplete(today, RajabAdhkarPeriod.Evening),
                attestedWirdIds = attestedIds,
                pendingCelebration = pendingCelebration,
                sadaqaDailyTotal = sadaqaRepository.dailySadaqaTotal(today),
                sadaqaRajabCard = buildSadaqaCardSnapshot(RajabPrepMonth.Rajab, today, it.communitySadaqaMonthTotal),
                sadaqaShabanCard = buildSadaqaCardSnapshot(RajabPrepMonth.Shaban, today, it.communitySadaqaMonthTotal),
            )
        }
        loadCommunityCounts(today)
    }

    fun acknowledgeCelebration(wirdId: RajabWirdId) {
        if (wirdId !in _state.value.attestedWirdIds) {
            attestWird(wirdId, objectiveDone = true)
        }
    }

    fun dismissCelebration() {
        _state.update { it.copy(pendingCelebration = null) }
    }

    fun applyRajabKhatmaGoal() {
        applySeasonKhatmaGoal(RajabPrepMonth.Rajab)
    }

    fun applyShabanKhatmaGoal() {
        applySeasonKhatmaGoal(RajabPrepMonth.Shaban)
    }

    private fun applySeasonKhatmaGoal(prepMonth: RajabPrepMonth) {
        val today = cairoToday
        val khatma = khatmaStore.current(today)
        val plan = when (prepMonth) {
            RajabPrepMonth.Rajab -> {
                val hijriYear = rajabHijriYearForPrep(today) ?: return
                if (!isRajabMonthOn(today)) return
                khatmaPlanForRajabEnd(
                    today = today,
                    hijriYear = hijriYear,
                    uniquePagesRead = khatma.pages.size,
                    newUniquePagesToday = khatmaStore.todayNewCount(today),
                )
            }
            RajabPrepMonth.Shaban -> {
                val hijriYear = shabanHijriYearForPrep(today) ?: return
                if (!isShabanMonthOn(today)) return
                khatmaPlanForShabanEnd(
                    today = today,
                    hijriYear = hijriYear,
                    uniquePagesRead = khatma.pages.size,
                    newUniquePagesToday = khatmaStore.todayNewCount(today),
                )
            }
        } ?: return
        khatmaStore.setGoal(khatma.number, plan.goalDate)
        refresh()
    }

    fun attestWird(wirdId: RajabWirdId, objectiveDone: Boolean) {
        if (!objectiveDone) return
        val today = cairoToday
        val prepMonth = _activePrepMonth.value
        if (attestationStore.isAttested(today, wirdId, prepMonth)) return
        attestationStore.attest(today, wirdId, prepMonth)
        monthlyStatsStore.recordCompletion(today, wirdId)
        _state.update { it.copy(attestedWirdIds = it.attestedWirdIds + wirdId) }
        viewModelScope.launch {
            uploadWirdCompletionWithRetry(today, wirdId, prepMonth)
        }
    }

    fun isAttested(wirdId: RajabWirdId): Boolean =
        wirdId in _state.value.attestedWirdIds

    /**
     * One-tap self-attestation for a deed wird that has no underlying progress store
     * (الصدقة، صلة الرحم). Attesting is itself the completion, so no goal / celebration.
     */
    fun attestDeed(wirdId: RajabWirdId, prepMonth: RajabPrepMonth, sadaqaAmount: Long? = null) {
        val today = cairoToday
        if (wirdId == RajabWirdId.Sadaqah) {
            recordSadaqaAmount(sadaqaAmount)
        }
        if (attestationStore.isAttested(today, wirdId, prepMonth)) return
        attestationStore.attest(today, wirdId, prepMonth)
        monthlyStatsStore.recordCompletion(today, wirdId)
        _state.update { it.copy(attestedWirdIds = it.attestedWirdIds + wirdId) }
        viewModelScope.launch {
            uploadWirdCompletionWithRetry(today, wirdId, prepMonth)
        }
    }

    fun monthCertificateSnapshot(prepMonth: RajabPrepMonth): RajabPrepMonthStatsSnapshot? {
        val monthKey = hijriMonthKeyForPrepMonth(prepMonth, cairoToday) ?: return null
        return monthlyStatsStore.snapshot(monthKey)
    }

    fun monthCertificateHighlight(prepMonth: RajabPrepMonth): Boolean {
        val today = cairoToday
        val monthKey = hijriMonthKeyForPrepMonth(prepMonth, today) ?: return false
        val (year, month) = parseHijriMonthKey(monthKey) ?: return false
        return isInLastThreeDaysOfHijriMonth(today, year, month) ||
            hasHijriMonthEnded(today, year, month)
    }

    fun addSadaqaAmount(amount: Long) {
        recordSadaqaAmount(amount)
        refresh()
        viewModelScope.launch {
            syncSadaqaDayTotalToFirebase(cairoToday)
        }
    }

    private fun recordSadaqaAmount(amount: Long?) {
        val value = amount ?: return
        if (value <= 0) return
        sadaqaRepository.addAmount(cairoToday, value)
    }

    private suspend fun uploadWirdCompletionWithRetry(
        today: LocalDate,
        wirdId: RajabWirdId,
        prepMonth: RajabPrepMonth,
    ) {
        if (attestationStore.communityPosted(today, wirdId, prepMonth)) return
        val dayKey = today.toString()
        val backoffMs = listOf(0L, 2_000L, 8_000L, 30_000L)
        for (wait in backoffMs) {
            if (wait > 0) delay(wait)
            val dayTotal = if (wirdId == RajabWirdId.Sadaqah) {
                sadaqaRepository.dailySadaqaTotal(today)
            } else {
                null
            }
            if (completionsClient.recordWirdCompletion(dayKey, wirdId, dayTotal)) {
                attestationStore.markCommunityPosted(today, wirdId, prepMonth)
                if (wirdId == RajabWirdId.Sadaqah) {
                    markSadaqaUploadedIfNeeded(today)
                }
                refreshCommunityCounts(today)
                return
            }
        }
    }

    private suspend fun syncSadaqaDayTotalToFirebase(today: LocalDate) {
        val dayKey = today.toString()
        val localTotal = sadaqaRepository.dailySadaqaTotal(today)
        if (localTotal <= 0) return
        if (localTotal == sadaqaRepository.lastUploadedTotal(today)) return
        val backoffMs = listOf(0L, 2_000L, 8_000L)
        for (wait in backoffMs) {
            if (wait > 0) delay(wait)
            val ok = completionsClient.syncSadaqaDayTotal(dayKey, localTotal) ||
                completionsClient.recordWirdCompletion(dayKey, RajabWirdId.Sadaqah, localTotal)
            if (ok) {
                markSadaqaUploadedIfNeeded(today)
                refreshCommunityCounts(today)
                return
            }
        }
    }

    private fun markSadaqaUploadedIfNeeded(today: LocalDate) {
        val localTotal = sadaqaRepository.dailySadaqaTotal(today)
        sadaqaRepository.markUploaded(today, localTotal)
    }

    private fun loadCommunityCounts(today: LocalDate) {
        viewModelScope.launch {
            _state.update { it.copy(communityCountsLoading = true) }
            try {
                refreshCommunityCounts(today)
            } finally {
                _state.update { it.copy(communityCountsLoading = false) }
            }
        }
    }

    private fun buildSadaqaCardSnapshot(
        prepMonth: RajabPrepMonth,
        today: LocalDate,
        communityMonthFromServer: Long,
    ): RajabSadaqaCardSnapshot {
        val hijriMonth = rajabHijriMonthForPrepMonth(prepMonth, today)
        val personal = hijriMonth?.let { sadaqaRepository.monthlySadaqaTotal(it) } ?: 0L
        return rajabSadaqaCardSnapshot(
            prepMonth = prepMonth,
            today = today,
            personalMonthTotal = personal,
            communityMonthFromServer = communityMonthFromServer,
        )
    }

    private suspend fun refreshCommunityCounts(today: LocalDate) {
        val dayKey = today.toString()
        val snapshot = latestRepository.load().snapshot ?: return
        if (snapshot.cairoDate != dayKey) return
        val counts = RajabWirdId.entries.mapNotNull { id ->
            val n = snapshot.countFor(id)
            if (n > 0) id to n else null
        }.toMap()
        val communityMonth = snapshot.sadaqaCommunity.monthAmount
        _state.update {
            it.copy(
                communityCounts = counts,
                communityFinishers = snapshot.finishers,
                communitySadaqaTodayTotal = snapshot.sadaqaCommunity.todayAmount,
                communitySadaqaMonthTotal = communityMonth,
                sadaqaRajabCard = buildSadaqaCardSnapshot(RajabPrepMonth.Rajab, today, communityMonth),
                sadaqaShabanCard = buildSadaqaCardSnapshot(RajabPrepMonth.Shaban, today, communityMonth),
            )
        }
    }

    private fun buildObjectiveMap(
        khatmaDone: Boolean,
        alBaqaraDone: Boolean,
        salawatDone: Boolean,
        adhkarMorningDone: Boolean,
        adhkarEveningDone: Boolean,
    ): Map<RajabWirdId, Boolean> = mapOf(
        RajabWirdId.KhatmaWird to khatmaDone,
        RajabWirdId.AlBaqara to alBaqaraDone,
        RajabWirdId.Salawat1000 to salawatDone,
        RajabWirdId.AdhkarMorning to adhkarMorningDone,
        RajabWirdId.AdhkarEvening to adhkarEveningDone,
    )
}
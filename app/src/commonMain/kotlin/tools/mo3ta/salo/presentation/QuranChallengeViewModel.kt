package tools.mo3ta.salo.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import tools.mo3ta.salo.data.country.CountryCodeProvider
import tools.mo3ta.salo.data.engagement.ChallengeBadgeStore
import tools.mo3ta.salo.domain.ChallengeManualCap
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.QuranLeaderboardEntry
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.quran.MushafLastPageReader
import tools.mo3ta.salo.data.quran.QuranChallengeFirebaseClient
import tools.mo3ta.salo.data.quran.QuranChallengeStore
import tools.mo3ta.salo.data.quran.MushafLettersTodayStore
import tools.mo3ta.salo.data.quran.MushafPageLetterCounts
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.data.quran.QuranMushafMilestoneStore
import tools.mo3ta.salo.data.quran.QuranReadActivityStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.domain.MushafPageCreditFeedback
import tools.mo3ta.salo.domain.QURAN_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.planKhatmaLog
import tools.mo3ta.salo.notification.KhatmaReminderScheduler
import tools.mo3ta.salo.notification.QuranAbandonmentReminderScheduler
import tools.mo3ta.salo.data.rajab.RajabCompletionsFirebaseClient
import tools.mo3ta.salo.data.rajab.RajabKhatmaReportStore
import tools.mo3ta.salo.domain.rajab.RajabKhatmaCompletionReporter

class QuranChallengeViewModel(
    private val store: QuranChallengeStore,
    private val firebaseClient: QuranChallengeFirebaseClient,
    private val sessionStore: MohamedLoversSessionStore,
    private val countryCodeProvider: CountryCodeProvider,
    private val challengeBadgeStore: ChallengeBadgeStore,
    private val khatmaStore: KhatmaStore,
    private val mushafLastPage: MushafLastPageReader,
    private val quranReadActivityStore: QuranReadActivityStore,
    private val mushafMilestoneStore: QuranMushafMilestoneStore,
    private val mushafLettersTodayStore: MushafLettersTodayStore,
    private val mushafReaderPreferences: MushafReaderPreferences,
    private val rajabKhatmaReportStore: RajabKhatmaReportStore,
    private val rajabCompletionsClient: RajabCompletionsFirebaseClient,
) : ViewModel() {

    private val rajabKhatmaReporter = RajabKhatmaCompletionReporter(
        scope = viewModelScope,
        khatmaStore = khatmaStore,
        reportStore = rajabKhatmaReportStore,
        completions = rajabCompletionsClient,
    )

    // Property initializers run in source order, and init blocks run as they
    // are reached. today() and refreshKhatma() need the zone and the state
    // flow already assigned; reading either before that throws on open.
    private val cairoZone = TimeZone.of("Africa/Cairo")
    private val syncMutex = Mutex()
    private val _state = MutableStateFlow(QuranChallengeUiState())
    val state: StateFlow<QuranChallengeUiState> = _state.asStateFlow()

    init {
        refreshKhatma(today())
        rescheduleKhatmaReminder()
    }

    fun onLeaderboardOpened() {
        _state.update { it.copy(showLeaderboard = true) }
    }

    private fun loadLeaderboard() {
        viewModelScope.launch {
            val uid = sessionStore.getOrCreateUid()
            _state.update { it.copy(currentUid = uid) }
            if (!firebaseClient.isConfigured()) return@launch

            val dateKey = today().toString()
            _state.update { it.copy(isLeaderboardLoading = true) }
            firebaseClient.fetchLeaderboard(dateKey)
                .onSuccess { entries ->
                    _state.update { it.copy(leaderboard = entries, isLeaderboardLoading = false, currentUid = uid) }
                }
                .onFailure {
                    _state.update { it.copy(isLeaderboardLoading = false) }
                }
        }
    }

    fun onLeaderboardClosed() {
        _state.update { it.copy(showLeaderboard = false) }
    }

    fun onScreenEntered() {
        publishLifetimeTotal()
        loadLeaderboard()
        val today = today()
        refreshKhatma(today)
        viewModelScope.launch {
            val uid = sessionStore.getOrCreateUid()

            val prev = store.previousEntry(today)
            if (prev != null && firebaseClient.isConfigured()) {
                val (prevDate, prevTotal) = prev
                val countryCode = countryCodeProvider.get()
                val result = firebaseClient.writeUserDay(prevDate, uid, prevTotal, countryCode, sessionStore.getPublishedName())
                if (result.isSuccess) store.clearPreviousPending()
            }

            _state.update {
                it.copy(
                    dateKey = today.toString(),
                    todayCount = store.todayCount(today),
                    lifetimeCount = store.lifetimeCount(),
                    manualRemainingToday = store.manualRemainingToday(today, manualCapToday(today)),
                    currentStreak = challengeBadgeStore.getCurrentStreak(ChallengeType.QURAN, today),
                    isLoading = false,
                    errorMessage = null,
                )
            }

            if (!firebaseClient.isConfigured()) return@launch

            val remoteCount = firebaseClient.fetchUserCount(today.toString(), uid).getOrNull()
            if (remoteCount != null) {
                store.updateRemoteBaseline(today, remoteCount)
                _state.update { it.copy(todayCount = store.todayCount(today),
                    lifetimeCount = store.lifetimeCount()) }
            }
            maybeRecordWin(today, store.todayCount(today))

            refreshStats(today.toString(), uid)
        }
    }

    fun onQuranPageTap() {
        val today = today()
        val updated = store.incrementToday(today)
        publishPageCount(today, updated)
    }

    /** Pages already credited from the Mushaf today, so a reopened reader does not count them again. */
    fun countedPagesToday(): Set<Int> = store.countedPages(today())

    /**
     * A Mushaf page that stayed rendered longer than [tools.mo3ta.salo.data.quran.PageDwellCounter.MIN_VISIBLE_MS].
     * Duplicates — the same page again today — are ignored.
     */
    fun onMushafPageQualified(page: Int): MushafPageCreditFeedback? {
        val today = today()
        val updated = store.countRenderedPage(today, page) ?: return null
        val mark = khatmaStore.markPages(today, listOf(page))
        val pagesCountedToday = store.countedPages(today).size
        val milestone = mushafMilestoneStore.consumeThresholdIfDue(today, pagesCountedToday)
        val todayLetters = mushafLettersTodayStore.addLetters(
            today,
            MushafPageLetterCounts.letterCount(page),
        )
        publishPageCount(today, updated)
        refreshKhatma(today, celebrate = mark.newlyCompleted)
        return MushafPageCreditFeedback.forCreditedPage(
            milestoneThreshold = milestone,
            page = page,
            todayLetters = todayLetters,
            showLetterChip = mushafReaderPreferences.showPageLettersAfterCredit,
        )
    }

    private fun publishPageCount(today: LocalDate, updated: Int) {
        touchQuranRead()
        maybeRecordWin(today, updated)
        // Celebrate once when today's goal is first reached, not on every extra page.
        val isMilestone = updated == QURAN_CHALLENGE_DAILY_GOAL
        _state.update {
            it.copy(
                dateKey = today.toString(),
                todayCount = updated,
                lifetimeCount = store.lifetimeCount(),
                errorMessage = null,
                showCelebration = isMilestone || it.showCelebration,
                celebrationMilestone = if (isMilestone) updated else it.celebrationMilestone,
            )
        }
        recalculateLocalLeaderboard()
    }

    fun onCelebrationDismissed() {
        _state.update { it.copy(showCelebration = false) }
    }

    fun showManualQuranSheet() {
        _state.update { it.copy(showManualQuranSheet = true) }
    }

    fun dismissManualQuranSheet() {
        _state.update { it.copy(showManualQuranSheet = false) }
    }

    /**
     * Log an explicit page list. Every accepted page counts toward today's
     * challenge; only pages new to this khatma advance it.
     */
    fun submitKhatmaPages(pages: List<Int>) {
        if (pages.isEmpty()) return
        val today = today()
        val cap = manualCapToday(today)
        val plan = planKhatmaLog(
            pages,
            khatmaStore.current(today).pages,
            store.manualRemainingToday(today, cap),
        )
        if (plan.challengeCount <= 0) {
            _state.update { it.copy(showManualQuranSheet = false) }
            return
        }
        val before = store.todayCount(today)
        val updated = store.addToday(today, plan.challengeCount, cap)
        val applied = (updated - before).coerceAtLeast(0)
        val mark = khatmaStore.markPages(today, plan.pages.take(applied))
        if (applied > 0) touchQuranRead()
        maybeRecordWin(today, updated)
        val crossedMilestone = before < QURAN_CHALLENGE_DAILY_GOAL && updated >= QURAN_CHALLENGE_DAILY_GOAL
        _state.update {
            it.copy(
                dateKey = today.toString(),
                todayCount = updated,
                lifetimeCount = store.lifetimeCount(),
                manualRemainingToday = store.manualRemainingToday(today, cap),
                showManualQuranSheet = false,
                isSubmittingManualQuran = true,
                errorMessage = null,
                showCelebration = crossedMilestone || it.showCelebration,
                celebrationMilestone = if (crossedMilestone) QURAN_CHALLENGE_DAILY_GOAL else it.celebrationMilestone,
            )
        }
        refreshKhatma(today, celebrate = mark.newlyCompleted)
        recalculateLocalLeaderboard()
        syncManualToday(today)
    }

    fun acceptKhatmaSeed() {
        val page = _state.value.khatmaSeedPage ?: return
        val today = today()
        val mark = khatmaStore.seedThrough(today, page)
        refreshKhatma(today, celebrate = mark.newlyCompleted)
    }

    fun declineKhatmaSeed() {
        khatmaStore.resolveSeed()
        _state.update { it.copy(khatmaSeedPage = null) }
    }

    fun startNewKhatma() {
        val today = today()
        khatmaStore.startNext(today)
        _state.update { it.copy(showKhatmaCelebration = false) }
        refreshKhatma(today)
    }

    fun dismissKhatmaCelebration() {
        _state.update { it.copy(showKhatmaCelebration = false) }
    }

    fun submitManualQuran(count: Int) {
        if (count <= 0) return
        val today = today()
        val before = store.todayCount(today)
        val updated = store.addToday(today, count, manualCapToday(today))
        maybeRecordWin(today, updated)
        val crossedMilestone = before < QURAN_CHALLENGE_DAILY_GOAL && updated >= QURAN_CHALLENGE_DAILY_GOAL
        val milestone = QURAN_CHALLENGE_DAILY_GOAL
        _state.update {
            it.copy(
                dateKey = today.toString(),
                todayCount = updated,
                lifetimeCount = store.lifetimeCount(),
                manualRemainingToday = store.manualRemainingToday(today, manualCapToday(today)),
                showManualQuranSheet = false,
                isSubmittingManualQuran = true,
                errorMessage = null,
                showCelebration = (crossedMilestone && milestone > 0) || it.showCelebration,
                celebrationMilestone = if (crossedMilestone && milestone > 0) milestone else it.celebrationMilestone,
            )
        }
        recalculateLocalLeaderboard()
        viewModelScope.launch {
            syncMutex.withLock {
                if (!firebaseClient.isConfigured()) {
                    _state.update { it.copy(isSubmittingManualQuran = false) }
                    return@withLock
                }
                val total = store.todayCount(today)
                val uid = sessionStore.getOrCreateUid()
                val countryCode = countryCodeProvider.get()
                val result = firebaseClient.writeUserDay(today.toString(), uid, total, countryCode, sessionStore.getPublishedName(), challengeBadgeStore.getCurrentStreak(ChallengeType.QURAN, today))
                if (result.isSuccess) store.onSyncSuccess(today, total)
                refreshStats(today.toString(), uid)
                _state.update {
                    it.copy(
                        isSubmittingManualQuran = false,
                        errorMessage = result.exceptionOrNull()?.message,
                    )
                }
            }
        }
    }

    /** Subtract a mistakenly-entered batch from today's count. Floored at 0; syncs the corrected total. */
    fun subtractManualQuran(count: Int) {
        if (count <= 0) return
        val today = today()
        val updated = store.subtractToday(today, count)
        _state.update {
            it.copy(
                dateKey = today.toString(),
                todayCount = updated,
                lifetimeCount = store.lifetimeCount(),
                manualRemainingToday = store.manualRemainingToday(today, manualCapToday(today)),
                showManualQuranSheet = false,
                isSubmittingManualQuran = true,
                errorMessage = null,
            )
        }
        recalculateLocalLeaderboard()
        viewModelScope.launch {
            syncMutex.withLock {
                if (!firebaseClient.isConfigured()) {
                    _state.update { it.copy(isSubmittingManualQuran = false) }
                    return@withLock
                }
                val total = store.todayCount(today)
                val uid = sessionStore.getOrCreateUid()
                val countryCode = countryCodeProvider.get()
                val result = firebaseClient.writeUserDay(today.toString(), uid, total, countryCode, sessionStore.getPublishedName(), challengeBadgeStore.getCurrentStreak(ChallengeType.QURAN, today))
                if (result.isSuccess) store.onSyncSuccess(today, total)
                refreshStats(today.toString(), uid)
                _state.update {
                    it.copy(
                        isSubmittingManualQuran = false,
                        errorMessage = result.exceptionOrNull()?.message,
                    )
                }
            }
        }
    }

    fun resetToday() {
        val today = today()
        val updated = store.resetToday(today)
        _state.update {
            it.copy(
                dateKey = today.toString(),
                todayCount = updated,
                lifetimeCount = store.lifetimeCount(),
                rank = 0,
                errorMessage = null,
            )
        }
    }

    fun onScreenLeft() {
        publishLifetimeTotal()
        viewModelScope.launch {
            syncMutex.withLock {
                if (!firebaseClient.isConfigured()) return@withLock
                val today = today()
                val total = store.todayCount(today)
                if (total == 0) return@withLock
                val uid = sessionStore.getOrCreateUid()
                val countryCode = countryCodeProvider.get()
                _state.update { it.copy(isSyncing = true) }
                val result = firebaseClient.writeUserDay(today.toString(), uid, total, countryCode, sessionStore.getPublishedName(), challengeBadgeStore.getCurrentStreak(ChallengeType.QURAN, today))
                if (result.isSuccess) store.onSyncSuccess(today, total)
                _state.update {
                    it.copy(
                        isSyncing = false,
                        errorMessage = result.exceptionOrNull()?.message,
                    )
                }
            }
        }
    }

    private fun recalculateLocalLeaderboard() {
        val current = _state.value
        val uid = current.currentUid
        if (uid.isEmpty()) return

        val localCount = current.todayCount
        val localStreak = challengeBadgeStore.getCurrentStreak(ChallengeType.QURAN, today())
        val entries = current.leaderboard.toMutableList()

        val existingIndex = entries.indexOfFirst { it.uid == uid }
        if (existingIndex >= 0) {
            entries[existingIndex] = entries[existingIndex].copy(count = localCount, streak = localStreak)
        } else if (localCount > 0) {
            entries.add(
                QuranLeaderboardEntry(
                    uid = uid, countryCode = "", count = localCount,
                    rank = 0, rankChange = "new", streak = localStreak,
                )
            )
        }

        val ranked = entries.sortedByDescending { it.count }
            .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
        val newRank = ranked.firstOrNull { it.uid == uid }?.rank ?: current.rank
        _state.update { it.copy(leaderboard = ranked, rank = newRank) }
    }

    private suspend fun refreshStats(dateKey: String, uid: String) {
        firebaseClient.fetchDayStats(dateKey, uid)
            .onSuccess { stats ->
                _state.update {
                    it.copy(
                        rank = stats.rank,
                        participantCount = stats.participantCount,
                        totalTodayQuran = stats.totalTodayQuran,
                    )
                }
            }
            .onFailure { error ->
                _state.update { it.copy(errorMessage = error.message) }
            }
    }

    private fun refreshKhatma(today: LocalDate, celebrate: Boolean = false) {
        val khatma = khatmaStore.toKhatmaUi(today)
        val phase2 = khatma.phase2.copy(
            abandonmentReminderEnabled = quranReadActivityStore.abandonmentReminderEnabled(),
        )
        _state.update {
            it.copy(
                khatma = khatma.copy(phase2 = phase2),
                showKhatmaCelebration = it.showKhatmaCelebration || celebrate,
                khatmaSeedPage = offerKhatmaSeed(today),
            )
        }
        if (celebrate) {
            rajabKhatmaReporter.onKhatmaNewlyCompleted(today)
        }
    }

    fun saveKhatmaGoalSettings(
        goalDate: LocalDate?,
        reminderEnabled: Boolean,
        hour: Int,
        minute: Int,
        abandonmentReminderEnabled: Boolean,
    ) {
        val today = today()
        val number = khatmaStore.current(today).number
        khatmaStore.setGoal(number, goalDate)
        khatmaStore.setWirdReminderEnabled(reminderEnabled)
        khatmaStore.setWirdReminderTime(hour, minute)
        quranReadActivityStore.setAbandonmentReminderEnabled(abandonmentReminderEnabled)
        rescheduleKhatmaReminder()
        rescheduleAbandonmentReminder()
        refreshKhatma(today)
    }

    fun saveKhatmaWirdEdit(
        goalDate: LocalDate,
        reminderEnabled: Boolean,
        hour: Int,
        minute: Int,
        abandonmentReminderEnabled: Boolean,
    ) {
        val today = today()
        if (goalDate < today) return
        val number = khatmaStore.current(today).number
        khatmaStore.setGoal(number, goalDate)
        khatmaStore.setWirdReminderEnabled(reminderEnabled)
        khatmaStore.setWirdReminderTime(hour, minute)
        quranReadActivityStore.setAbandonmentReminderEnabled(abandonmentReminderEnabled)
        rescheduleKhatmaReminder()
        rescheduleAbandonmentReminder()
        refreshKhatma(today)
    }

    private fun rescheduleKhatmaReminder() {
        val enabled = khatmaStore.wirdReminderEnabled()
        val (hour, minute) = khatmaStore.wirdReminderTime()
        KhatmaReminderScheduler.apply(enabled, hour, minute)
    }

    private fun rescheduleAbandonmentReminder() {
        QuranAbandonmentReminderScheduler.apply(quranReadActivityStore.abandonmentReminderEnabled())
    }

    private fun touchQuranRead() {
        quranReadActivityStore.recordQuranRead(Clock.System.now().toEpochMilliseconds())
    }

    private fun offerKhatmaSeed(today: LocalDate): Int? {
        if (khatmaStore.seedResolved()) return null
        val current = khatmaStore.current(today)
        if (current.number != 1 || current.pages.isNotEmpty() || khatmaStore.archived().isNotEmpty()) return null
        return mushafLastPage.lastOpenedPage()?.takeIf { it in 1..KHATMA_PAGE_COUNT }
    }

    private fun syncManualToday(today: LocalDate) {
        viewModelScope.launch {
            syncMutex.withLock {
                if (!firebaseClient.isConfigured()) {
                    _state.update { it.copy(isSubmittingManualQuran = false) }
                    return@withLock
                }
                val total = store.todayCount(today)
                val uid = sessionStore.getOrCreateUid()
                val countryCode = countryCodeProvider.get()
                val result = firebaseClient.writeUserDay(
                    today.toString(),
                    uid,
                    total,
                    countryCode,
                    sessionStore.getPublishedName(),
                    challengeBadgeStore.getCurrentStreak(ChallengeType.QURAN, today),
                )
                if (result.isSuccess) store.onSyncSuccess(today, total)
                refreshStats(today.toString(), uid)
                _state.update {
                    it.copy(
                        isSubmittingManualQuran = false,
                        errorMessage = result.exceptionOrNull()?.message,
                    )
                }
            }
        }
    }

    private fun maybeRecordWin(today: LocalDate, total: Int) {
        if (total > 0) {
            challengeBadgeStore.recordActivity(ChallengeType.QURAN, today)
        }
        if (total >= QURAN_CHALLENGE_DAILY_GOAL) {
            challengeBadgeStore.recordWin(ChallengeType.QURAN, today)
        }
        _state.update {
            it.copy(
                currentStreak = challengeBadgeStore.getCurrentStreak(ChallengeType.QURAN, today),
                manualRemainingToday = store.manualRemainingToday(today, manualCapToday(today)),
            )
        }
    }

    /**
     * Publish the device's lifetime total for this challenge to the persistent DB user node
     * ({root}/users/{uid}/totalCount). Fire-and-forget and batched on screen enter/leave rather
     * than per-tap, so it never spams the network. A failure never affects the daily-count sync.
     */
    private fun publishLifetimeTotal() {
        viewModelScope.launch {
            if (!firebaseClient.isConfigured()) return@launch
            firebaseClient.writeUserTotal(sessionStore.getOrCreateUid(), store.lifetimeCount())
        }
    }

    private fun manualCapToday(today: LocalDate): Int =
        ChallengeManualCap.dailyCap(ChallengeType.QURAN, challengeBadgeStore.getCurrentStreak(ChallengeType.QURAN, today))

    private fun today(): LocalDate = Clock.System.todayIn(cairoZone)
}

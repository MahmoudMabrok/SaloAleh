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
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeFirebaseClient
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore
import tools.mo3ta.salo.data.country.CountryCodeProvider
import tools.mo3ta.salo.data.engagement.ChallengeBadgeStore
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.quran.QuranChallengeFirebaseClient
import tools.mo3ta.salo.data.quran.QuranChallengeStore
import tools.mo3ta.salo.data.quran.MushafLettersTodayStore
import tools.mo3ta.salo.data.quran.MushafPageLetterCounts
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.data.quran.QuranMushafMilestoneStore
import tools.mo3ta.salo.data.quran.QuranReadActivityStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.ALBAQARA_PAGE_COUNT
import tools.mo3ta.salo.domain.AlBaqaraLeaderboardEntry
import tools.mo3ta.salo.domain.BaqaraMushafCompletion
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.MushafPageCreditFeedback
import tools.mo3ta.salo.domain.QURAN_CHALLENGE_DAILY_GOAL

class AlBaqaraChallengeViewModel(
    private val store: AlBaqaraChallengeStore,
    private val firebaseClient: AlBaqaraChallengeFirebaseClient,
    private val sessionStore: MohamedLoversSessionStore,
    private val countryCodeProvider: CountryCodeProvider,
    private val quranStore: QuranChallengeStore,
    private val quranFirebaseClient: QuranChallengeFirebaseClient,
    private val challengeBadgeStore: ChallengeBadgeStore,
    private val khatmaStore: KhatmaStore,
    private val quranReadActivityStore: QuranReadActivityStore,
    private val mushafMilestoneStore: QuranMushafMilestoneStore,
    private val mushafLettersTodayStore: MushafLettersTodayStore,
    private val mushafReaderPreferences: MushafReaderPreferences,
) : ViewModel() {

    private val cairoZone = TimeZone.of("Africa/Cairo")
    private val syncMutex = Mutex()

    private val _state = MutableStateFlow(AlBaqaraChallengeUiState())
    val state: StateFlow<AlBaqaraChallengeUiState> = _state.asStateFlow()

    /** Baqara today count when the previous mushaf session closed (manual-before-mushaf guard). */
    private var todayCountAtLastMushafClose: Int = 0
    private var mushafSessionOpen: Boolean = false
    private var baqaraRecordedThisMushafSession: Boolean = false

    fun onLeaderboardOpened() {
        _state.update { it.copy(showLeaderboard = true) }
    }

    fun onLeaderboardClosed() {
        _state.update { it.copy(showLeaderboard = false) }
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

    fun onScreenEntered() {
        publishLifetimeTotal()
        loadLeaderboard()
        val today = today()
        viewModelScope.launch {
            val uid = sessionStore.getOrCreateUid()

            // Flush any previous day's pending that wasn't synced before the day rolled over
            val prev = store.previousEntry(today)
            if (prev != null && firebaseClient.isConfigured()) {
                val (prevDate, prevTotal) = prev
                val countryCode = countryCodeProvider.get()
                val result = firebaseClient.writeUserDay(prevDate, uid, prevTotal, countryCode, sessionStore.getPublishedName())
                if (result.isSuccess) store.clearPreviousPending()
            }

            // Show local total immediately — tapping is never gated on network.
            // Seed the Quran count too so a credit dialog opens against a real number.
            _state.update {
                it.copy(
                    dateKey = today.toString(),
                    todayCount = store.todayCount(today),
                    lifetimeCount = store.lifetimeCount(),
                    quranTodayCount = quranStore.todayCount(today),
                    isLoading = false,
                    errorMessage = null,
                )
            }

            if (!firebaseClient.isConfigured()) return@launch

            // Background: fetch remote baseline and advance local if remote is higher
            // (e.g. user counted on another device or the previous session synced more)
            val remoteCount = firebaseClient.fetchUserCount(today.toString(), uid).getOrNull()
            if (remoteCount != null) {
                store.updateRemoteBaseline(today, remoteCount)
                _state.update { it.copy(todayCount = store.todayCount(today),
                    lifetimeCount = store.lifetimeCount()) }
            }

            // Refresh the Quran baseline so the before→after row is accurate, not stale.
            if (quranFirebaseClient.isConfigured()) {
                val quranRemote = quranFirebaseClient.fetchUserCount(today.toString(), uid).getOrNull()
                if (quranRemote != null) {
                    quranStore.updateRemoteBaseline(today, quranRemote)
                    _state.update { it.copy(quranTodayCount = quranStore.todayCount(today)) }
                }
            }

            refreshStats(today.toString(), uid)
        }
    }

    fun onReadTap() {
        if (mushafSessionOpen && baqaraRecordedThisMushafSession) {
            _state.update {
                it.copy(showQuranCreditDialog = true, errorMessage = null)
            }
            return
        }
        recordBaqaraReading(showCelebration = false, closeMushaf = false)
    }

    fun onMushafReaderOpened() {
        mushafSessionOpen = true
        baqaraRecordedThisMushafSession = false
    }

    fun onCompletionCelebrationDismissed() {
        _state.update {
            it.copy(
                showCompletionCelebration = false,
                showQuranCreditDialog = true,
            )
        }
    }

    fun onMushafDismissConsumed() {
        // Auto-completion closes the reader without onMushafReaderClosed(), so
        // refresh the manual-before-mushaf baseline here; otherwise a second
        // completed reading later today would be wrongly suppressed.
        todayCountAtLastMushafClose = store.todayCount(today())
        _state.update { it.copy(dismissMushafReader = false) }
    }

    private fun recordBaqaraReading(showCelebration: Boolean, closeMushaf: Boolean) {
        val today = today()
        val updated = store.incrementToday(today)
        baqaraRecordedThisMushafSession = true
        _state.update {
            it.copy(
                dateKey = today.toString(),
                todayCount = updated,
                lifetimeCount = store.lifetimeCount(),
                quranTodayCount = quranStore.todayCount(today),
                showQuranCreditDialog = !showCelebration,
                showCompletionCelebration = showCelebration,
                dismissMushafReader = closeMushaf,
                errorMessage = null,
            )
        }
        recalculateLocalLeaderboard()
    }

    fun onQuranCreditDismissed() {
        _state.update { it.copy(showQuranCreditDialog = false) }
    }

    /**
     * Credit the 48 pages of Al-Baqara to the Quran challenge. Runs under [syncMutex] so a
     * second credit can't corrupt the pending ledger while the first write is in flight.
     *
     * Order matters: fetch the Quran remote baseline *before* writing, because [writeUserDay]
     * is a blind overwrite with no server-side max — writing on a stale local count would
     * destroy a higher remote total. If the baseline fetch fails (or Firebase is unconfigured),
     * the 48 pages still land in the local pending ledger and reconcile on the next Quran-screen
     * visit, but no immediate write is issued.
     */
    fun creditQuranPages() {
        val today = today()
        _state.update { it.copy(isCreditingQuran = true) }
        viewModelScope.launch {
            syncMutex.withLock {
                val uid = sessionStore.getOrCreateUid()

                // 1. Fetch the Quran remote baseline first — the correctness constraint.
                val configured = quranFirebaseClient.isConfigured()
                val baselineFetched = if (configured) {
                    val remote = quranFirebaseClient.fetchUserCount(today.toString(), uid)
                    remote.getOrNull()?.let { quranStore.updateRemoteBaseline(today, it) }
                    remote.isSuccess
                } else {
                    false
                }

                // 2. Add the pages locally (offline-safe; always happens).
                quranStore.addToday(today, ALBAQARA_PAGE_COUNT)
                touchQuranRead()

                // 3. 48 clears the Quran daily goal — record the win and keep the streak alive.
                challengeBadgeStore.recordActivity(ChallengeType.QURAN, today)
                challengeBadgeStore.recordWin(ChallengeType.QURAN, today)

                // 4. Only write when the baseline was actually fetched — never on a stale count.
                if (configured && baselineFetched) {
                    val total = quranStore.todayCount(today)
                    val countryCode = countryCodeProvider.get()
                    val streak = challengeBadgeStore.getCurrentStreak(ChallengeType.QURAN, today)
                    val result = quranFirebaseClient.writeUserDay(
                        today.toString(), uid, total, countryCode, sessionStore.getPublishedName(), streak,
                    )
                    if (result.isSuccess) quranStore.onSyncSuccess(today, total)
                }

                // 5. Refresh the count so a subsequent reading's dialog is accurate.
                _state.update {
                    it.copy(
                        quranTodayCount = quranStore.todayCount(today),
                        isCreditingQuran = false,
                        showQuranCreditDialog = false,
                    )
                }
            }
        }
    }

    /** Pages already credited from the Mushaf today (shared with the Quran challenge ledger). */
    fun countedPagesToday(): Set<Int> = quranStore.countedPages(today())

    /**
     * A Mushaf page held on screen long enough to qualify. Credits the Quran challenge and
     * advances the local khatma — same rules as [QuranChallengeViewModel.onMushafPageQualified].
     * Returns Mushaf reader feedback when the page was newly credited to the Quran challenge today.
     */
    fun onMushafPageQualified(page: Int): MushafPageCreditFeedback? {
        val today = today()
        // A page already credited to the Quran challenge today (duplicate) must not
        // double-count, but it must not block the Baqara completion check below:
        // reaching the end page in a Baqara session still records + celebrates.
        var feedback: MushafPageCreditFeedback? = null
        val updated = quranStore.countRenderedPage(today, page)
        if (updated != null) {
            touchQuranRead()
            khatmaStore.markPages(today, listOf(page))
            maybeRecordQuranWin(today, updated)
            _state.update { it.copy(quranTodayCount = updated) }
            val pagesCountedToday = quranStore.countedPages(today).size
            val milestone = mushafMilestoneStore.consumeThresholdIfDue(today, pagesCountedToday)
            val todayLetters = mushafLettersTodayStore.addLetters(
                today,
                MushafPageLetterCounts.letterCount(page),
            )
            feedback = MushafPageCreditFeedback.forCreditedPage(
                milestoneThreshold = milestone,
                page = page,
                todayLetters = todayLetters,
                showLetterChip = mushafReaderPreferences.showPageLettersAfterCredit,
            )
        }

        val suppressAuto = store.todayCount(today) > todayCountAtLastMushafClose
        if (
            BaqaraMushafCompletion.shouldAutoRecord(
                qualifiedPage = page,
                mushafSessionOpen = mushafSessionOpen,
                suppressAutoBecauseCountedSinceLastMushafClose = suppressAuto,
                alreadyRecordedThisMushafSession = baqaraRecordedThisMushafSession,
            )
        ) {
            recordBaqaraReading(showCelebration = true, closeMushaf = true)
        }
        return feedback
    }

    /** Flush Quran-day progress after closing the in-app Mushaf from this screen. */
    fun onMushafReaderClosed() {
        mushafSessionOpen = false
        todayCountAtLastMushafClose = store.todayCount(today())
        publishQuranLifetimeTotal()
        viewModelScope.launch {
            syncMutex.withLock {
                if (!quranFirebaseClient.isConfigured()) return@withLock
                val today = today()
                val total = quranStore.todayCount(today)
                if (total == 0) return@withLock
                val uid = sessionStore.getOrCreateUid()
                val countryCode = countryCodeProvider.get()
                val streak = challengeBadgeStore.getCurrentStreak(ChallengeType.QURAN, today)
                val result = quranFirebaseClient.writeUserDay(
                    today.toString(), uid, total, countryCode, sessionStore.getPublishedName(), streak,
                )
                if (result.isSuccess) quranStore.onSyncSuccess(today, total)
            }
        }
    }

    /** Undo a mistaken tap. Floored at 0; the corrected total syncs on screen exit. */
    fun onUndoTap() {
        val today = today()
        val updated = store.decrementToday(today)
        _state.update {
            it.copy(
                dateKey = today.toString(),
                todayCount = updated,
                lifetimeCount = store.lifetimeCount(),
                errorMessage = null,
            )
        }
        recalculateLocalLeaderboard()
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
                val result = firebaseClient.writeUserDay(today.toString(), uid, total, countryCode, sessionStore.getPublishedName())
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
        val entries = current.leaderboard.toMutableList()

        val existingIndex = entries.indexOfFirst { it.uid == uid }
        if (existingIndex >= 0) {
            entries[existingIndex] = entries[existingIndex].copy(count = localCount)
        } else if (localCount > 0) {
            entries.add(
                AlBaqaraLeaderboardEntry(
                    uid = uid, countryCode = "", count = localCount,
                    rank = 0, rankChange = "new",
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
                        totalTodayAlBaqara = stats.totalTodayAlBaqara,
                    )
                }
            }
            .onFailure { error ->
                _state.update { it.copy(errorMessage = error.message) }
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

    private fun publishQuranLifetimeTotal() {
        viewModelScope.launch {
            if (!quranFirebaseClient.isConfigured()) return@launch
            quranFirebaseClient.writeUserTotal(sessionStore.getOrCreateUid(), quranStore.lifetimeCount())
        }
    }

    private fun maybeRecordQuranWin(today: LocalDate, total: Int) {
        if (total > 0) {
            challengeBadgeStore.recordActivity(ChallengeType.QURAN, today)
        }
        if (total >= QURAN_CHALLENGE_DAILY_GOAL) {
            challengeBadgeStore.recordWin(ChallengeType.QURAN, today)
        }
    }

    private fun today(): LocalDate = Clock.System.todayIn(cairoZone)

    private fun touchQuranRead() {
        quranReadActivityStore.recordQuranRead(Clock.System.now().toEpochMilliseconds())
    }
}

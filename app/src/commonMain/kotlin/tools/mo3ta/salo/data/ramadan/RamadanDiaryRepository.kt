package tools.mo3ta.salo.data.ramadan

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.community.ExperiencesApiOrigin
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.plus
import tools.mo3ta.salo.domain.ramadan.RamadanRemoteConfig
import tools.mo3ta.salo.domain.ramadan.RamadanWindow
import tools.mo3ta.salo.domain.ramadan.RamadanYearSummary
import tools.mo3ta.salo.domain.ramadan.mergeRemoteRamadanWindow
import tools.mo3ta.salo.domain.ramadan.resolveRamadanWindow
import tools.mo3ta.salo.domain.ramadan.ramadanCountsForStreak

class RamadanDiaryRepository(
    private val store: RamadanDiaryStore,
    private val remote: RamadanCommunityRemote,
    private val apiOrigin: ExperiencesApiOrigin,
) {
    suspend fun refreshRemoteConfig(): RamadanRemoteConfig {
        val cached = store.cachedRemoteConfig()
        val base = runCatching { apiOrigin.current() }.getOrNull().orEmpty()
        if (base.isEmpty()) return cached
        val fetched = runCatching { remote.fetchConfig(base) }.getOrNull() ?: return cached
        store.saveRemoteConfig(fetched)
        return fetched
    }

    fun effectiveWindow(today: LocalDate, remote: RamadanRemoteConfig = store.cachedRemoteConfig()) =
        mergeRemoteRamadanWindow(
            resolveRamadanWindow(today, store.startOffsetDays(), store.explicitStart()),
            remote,
        )

    suspend fun refreshCommunityCount(dayKey: String): RamadanCommunityToday? {
        val base = runCatching { apiOrigin.current() }.getOrNull().orEmpty()
        if (base.isEmpty()) return null
        return runCatching { remote.fetchCommunityToday(base, dayKey) }.getOrNull()
    }

    suspend fun maybeIncrementCommunity(dayKey: String, score: Int) {
        if (!store.communityCounterOptIn()) return
        if (!store.cachedRemoteConfig().communityCounterEnabled) return
        if (!ramadanCountsForStreak(score)) return
        val base = runCatching { apiOrigin.current() }.getOrNull().orEmpty()
        if (base.isEmpty()) return
        runCatching { remote.incrementCommunityToday(base, dayKey) }
    }

    fun archiveYearIfNeeded(
        window: RamadanWindow,
        today: LocalDate,
        pagesRead: Int,
    ) {
        val scores = (0 until window.length).mapNotNull { index ->
            val date = window.adjustedStart.plus(DatePeriod(days = index))
            store.historyScore(date.toString())
        }
        val average = scores.takeIf { it.isNotEmpty() }?.average()
        val summary = RamadanYearSummary(
            hijriYear = window.hijriYear,
            completedProgramDays = store.completedProgramDays(),
            khatmaDone = store.khatmaCompletedRamadan(),
            pagesRead = pagesRead,
            longestStreak = store.streakState().longest,
            charityDays = store.charityDays(),
            salawatMonth = store.salawatMonthTotal(),
            archivedAtEpochDay = today.toEpochDays().toLong(),
            ramadanLength = window.length,
            averageDailyScore = average,
        )
        store.appendYearSummary(summary)
    }
}
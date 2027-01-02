package tools.mo3ta.salo.presentation

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.quran.MushafPageIndex
import tools.mo3ta.salo.domain.CHALLENGE_MANUAL_DAILY_CAP
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.domain.QURAN_CHALLENGE_DAILY_GOAL
import tools.mo3ta.salo.domain.QuranLeaderboardEntry
import tools.mo3ta.salo.domain.buildKhatmaDailyPagesLog
import tools.mo3ta.salo.domain.firstUnreadPage
import tools.mo3ta.salo.domain.khatmaDays
import tools.mo3ta.salo.domain.khatmaPace
import tools.mo3ta.salo.domain.ratioLabel
import tools.mo3ta.salo.domain.unreadBehindLast
import tools.mo3ta.salo.domain.KhatmaDailyPagesLogModel

data class QuranChallengeUiState(
    val dateKey: String = "",
    val todayCount: Int = 0,
    val dailyGoal: Int = QURAN_CHALLENGE_DAILY_GOAL,
    val lifetimeCount: Int = 0,
    val rank: Int = 0,
    val participantCount: Int = 0,
    val totalTodayQuran: Int = 0,
    val isLoading: Boolean = true,
    val isSyncing: Boolean = false,
    val errorMessage: String? = null,
    val showCelebration: Boolean = false,
    val celebrationMilestone: Int = 0,
    val showLeaderboard: Boolean = false,
    val showManualQuranSheet: Boolean = false,
    val isSubmittingManualQuran: Boolean = false,
    val manualRemainingToday: Int = CHALLENGE_MANUAL_DAILY_CAP,
    val leaderboard: List<QuranLeaderboardEntry> = emptyList(),
    val isLeaderboardLoading: Boolean = false,
    val currentUid: String = "",
    val currentStreak: Int = 0,
    val khatma: KhatmaUi = KhatmaUi(),
    val showKhatmaCelebration: Boolean = false,
    val khatmaSeedPage: Int? = null,
)

data class KhatmaHistoryUi(
    val number: Int,
    val start: LocalDate,
    val end: LocalDate?,
    val days: Int,
    val pageCount: Int,
    val pagesPerDay: String,
    val inProgress: Boolean,
)

data class KhatmaUi(
    val number: Int = 1,
    val start: LocalDate? = null,
    val days: Int = 1,
    val readCount: Int = 0,
    val remaining: Int = KHATMA_PAGE_COUNT,
    val percent: Int = 0,
    val lastPage: Int? = null,
    val juz: Int? = null,
    val hizb: Int? = null,
    val surahName: String? = null,
    val firstUnread: Int? = 1,
    val isComplete: Boolean = false,
    val pages: Set<Int> = emptySet(),
    val readToday: Set<Int> = emptySet(),
    val history: List<KhatmaHistoryUi> = emptyList(),
    val fastestDays: Int? = null,
    val averageDaysLabel: String? = null,
    val phase2: KhatmaPhase2Ui = KhatmaPhase2Ui(),
    val missedBehind: Int = 0,
    val todayNewForKhatma: Int = 0,
    val dailyPagesLog: KhatmaDailyPagesLogModel = buildKhatmaDailyPagesLog(
        dailyNewPages = emptyMap(),
        today = LocalDate(1970, 1, 1),
        khatmaStart = LocalDate(1970, 1, 1),
    ),
)

fun KhatmaStore.toKhatmaUi(today: LocalDate): KhatmaUi {
    val current = current(today)
    val days = current.daysOn(today)
    val place = current.lastPage?.let { MushafPageIndex.place(it) }
    val archivedRows = archived().map { item ->
        val span = khatmaDays(item.start, item.end)
        KhatmaHistoryUi(
            number = item.number,
            start = item.start,
            end = item.end,
            days = span,
            pageCount = KHATMA_PAGE_COUNT,
            pagesPerDay = ratioLabel(KHATMA_PAGE_COUNT, span),
            inProgress = false,
        )
    }.asReversed()
    val currentRow = KhatmaHistoryUi(
        number = current.number,
        start = current.start,
        end = current.end,
        days = days,
        pageCount = current.pages.size,
        pagesPerDay = ratioLabel(current.pages.size, days),
        inProgress = !current.isComplete,
    )
    val completedDays = archivedRows.map { it.days } + if (current.isComplete) listOf(days) else emptyList()
    val pace = khatmaPace(completedDays)
    val ui = KhatmaUi(
        number = current.number,
        start = current.start,
        days = days,
        readCount = current.pages.size,
        remaining = (KHATMA_PAGE_COUNT - current.pages.size).coerceAtLeast(0),
        percent = current.pages.size * 100 / KHATMA_PAGE_COUNT,
        lastPage = current.lastPage,
        juz = place?.juz,
        hizb = place?.hizb,
        surahName = place?.surahName,
        firstUnread = firstUnreadPage(current.pages),
        isComplete = current.isComplete,
        pages = current.pages,
        readToday = readToday(today),
        history = listOf(currentRow) + archivedRows,
        fastestDays = pace.fastestDays,
        averageDaysLabel = pace.averageDaysLabel,
        missedBehind = unreadBehindLast(current.pages, current.lastPage),
        todayNewForKhatma = todayNewCount(today),
    )
    val phase2 = phase2Ui(ui, today)
    val dailyPagesLog = buildKhatmaDailyPagesLog(
        dailyNewPages = dailyLog(current.number),
        today = today,
        khatmaStart = current.start,
        dailyGoal = phase2.dailyWirdTarget,
        dailyPageNumbers = dailyLogPages(current.number),
    )
    return ui.copy(phase2 = phase2, dailyPagesLog = dailyPagesLog)
}

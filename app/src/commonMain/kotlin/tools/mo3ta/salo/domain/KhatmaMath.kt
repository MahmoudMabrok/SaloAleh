package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.quran.MushafPageIndex
import tools.mo3ta.salo.data.quran.MushafSurah

const val KHATMA_PAGE_COUNT = MushafPageIndex.PAGE_COUNT

/** Inclusive day count. A khatma that starts and ends today lasts 1 day. */
fun khatmaDays(start: LocalDate, end: LocalDate): Int =
    (end.toEpochDays() - start.toEpochDays()).toInt().coerceAtLeast(0) + 1

/** One decimal, half-up, with a trailing `.0` dropped. `8/1` → `8`, `10/3` → `3.3`. */
fun ratioLabel(numerator: Int, denominator: Int): String {
    if (denominator <= 0 || numerator <= 0) return "0"
    val tenths = (numerator.toLong() * 10L + denominator / 2) / denominator
    val whole = tenths / 10
    val frac = (tenths % 10).toInt()
    return if (frac == 0) whole.toString() else "$whole.$frac"
}

fun firstUnreadPage(read: Set<Int>): Int? =
    (1..KHATMA_PAGE_COUNT).firstOrNull { it !in read }

/**
 * Inclusive range. Null when a bound is outside 1..604 or [from] is after [to].
 * Does not wrap.
 */
fun pagesForRange(from: Int, to: Int): List<Int>? {
    if (from !in 1..KHATMA_PAGE_COUNT || to !in 1..KHATMA_PAGE_COUNT || from > to) return null
    return (from..to).toList()
}

/**
 * The next [count] pages after [lastPage]. An empty khatma starts at page 1.
 * The run stops at 604; it does not wrap to page 1.
 */
fun pagesForCount(lastPage: Int?, count: Int): List<Int> {
    if (count <= 0) return emptyList()
    val start = (lastPage ?: 0) + 1
    if (start > KHATMA_PAGE_COUNT) return emptyList()
    val end = (start + count - 1).coerceAtMost(KHATMA_PAGE_COUNT)
    return (start..end).toList()
}

/**
 * What a log will do. Every accepted page counts for the daily challenge.
 * Only pages absent from [already] advance the khatma. [capRemaining] drops
 * the tail, the same clamp the manual ledger applies.
 */
fun planKhatmaLog(pages: List<Int>, already: Set<Int>, capRemaining: Int): KhatmaLogPlan {
    val valid = pages.filter { it in 1..KHATMA_PAGE_COUNT }
    val accepted = valid.take(capRemaining.coerceAtLeast(0))
    val fresh = accepted.count { it !in already }
    return KhatmaLogPlan(
        pages = accepted,
        challengeCount = accepted.size,
        newForKhatma = fresh,
        alreadyRead = accepted.size - fresh,
    )
}

fun applyUniquePages(current: Set<Int>, logged: List<Int>): Set<Int> =
    current + logged.filter { it in 1..KHATMA_PAGE_COUNT }

data class KhatmaLogPlan(
    val pages: List<Int>,
    val challengeCount: Int,
    val newForKhatma: Int,
    val alreadyRead: Int,
)

data class KhatmaGap(
    val surahName: String,
    val surahNumber: Int,
    val fromPage: Int,
    val toPage: Int,
)

/** Unread runs inside each surah, in mushaf order. A shared page is listed for every surah on it. */
fun unreadGaps(read: Set<Int>, surahs: List<MushafSurah> = MushafPageIndex.surahs): List<KhatmaGap> {
    val gaps = ArrayList<KhatmaGap>()
    for (surah in surahs) {
        var runStart = 0
        for (page in surah.startPage..surah.endPage) {
            val unread = page !in read
            if (unread && runStart == 0) runStart = page
            if (!unread && runStart != 0) {
                gaps += KhatmaGap(surah.nameArabic, surah.number, runStart, page - 1)
                runStart = 0
            }
        }
        if (runStart != 0) {
            gaps += KhatmaGap(surah.nameArabic, surah.number, runStart, surah.endPage)
        }
    }
    return gaps
}

data class KhatmaPace(
    val fastestDays: Int?,
    val averageDaysLabel: String?,
)

/** Fastest and average length, completed khatmas only. */
fun khatmaPace(completedDays: List<Int>): KhatmaPace {
    if (completedDays.isEmpty()) return KhatmaPace(null, null)
    return KhatmaPace(
        fastestDays = completedDays.min(),
        averageDaysLabel = ratioLabel(completedDays.sum(), completedDays.size),
    )
}

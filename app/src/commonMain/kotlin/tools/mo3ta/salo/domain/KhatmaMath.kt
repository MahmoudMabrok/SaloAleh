package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.quran.MushafPageIndex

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

/** Unread pages at or before [lastPage] (pages you skipped behind your furthest reach). */
fun unreadBehindLast(read: Set<Int>, lastPage: Int?): Int {
    val end = lastPage ?: return 0
    if (end <= 0) return 0
    return (1..end).count { it !in read }
}

/** Unread stretches strictly before the last page reached (for the map gaps list). */
fun unreadGapsBeforeLast(read: Set<Int>, lastPage: Int?): List<UnreadRange> {
    val last = lastPage ?: return emptyList()
    return unreadRanges(read).filter { it.toPage < last }
}

fun isValidMushafPage(page: Int): Boolean = page in 1..KHATMA_PAGE_COUNT

/** First mushaf page where [surahNumber] (1..114) begins; null when out of range. */
fun startPageForSurah(surahNumber: Int): Int? =
    MushafPageIndex.surahs.firstOrNull { it.number == surahNumber }?.startPage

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

data class UnreadRange(
    val fromPage: Int,
    val toPage: Int,
    val startSurah: String,
    val endSurah: String,
) {
    val pageCount: Int get() = toPage - fromPage + 1
}

/**
 * Contiguous unread stretches across the whole mushaf. Pages 1–49 and 300–340
 * read leaves two rows: 50–299 and 341–604, not one row per surah inside them.
 */
fun unreadRanges(read: Set<Int>): List<UnreadRange> {
    val ranges = ArrayList<UnreadRange>()
    var start = 0
    fun close(end: Int) {
        if (start == 0) return
        ranges += UnreadRange(
            fromPage = start,
            toPage = end,
            startSurah = MushafPageIndex.surahOf(start).nameArabic,
            endSurah = MushafPageIndex.surahs.last { end in it.startPage..it.endPage }.nameArabic,
        )
        start = 0
    }
    for (page in 1..KHATMA_PAGE_COUNT) {
        if (page !in read) {
            if (start == 0) start = page
        } else if (start != 0) {
            close(page - 1)
        }
    }
    if (start != 0) close(KHATMA_PAGE_COUNT)
    return ranges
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

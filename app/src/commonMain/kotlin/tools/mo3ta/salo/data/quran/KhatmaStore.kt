package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.Settings
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.domain.applyUniquePages
import tools.mo3ta.salo.domain.khatmaDays

/**
 * The Quran khatma lives only on this device. Nothing here is written to
 * Firebase. Keys:
 * - `khatma_number`, `khatma_start`, `khatma_end` — the open khatma
 * - `khatma_pages` — unique pages 1..604 already read in it (sorted csv)
 * - `khatma_last_page` — last page reached, including a repeat
 * - `khatma_today_date`, `khatma_today_pages` — pages marked today (map highlight)
 * - `khatma_history` — finished khatmas, `number|start|end` joined by `;`
 * - `khatma_seed_resolved` — device flag, kept across an account restore
 */
class KhatmaStore(private val settings: Settings) {

    fun hasCurrent(): Boolean = settings.getInt(KEY_NUMBER, 0) > 0

    fun seedResolved(): Boolean = settings.getBoolean(KEY_SEED, false)

    fun resolveSeed() {
        settings.putBoolean(KEY_SEED, true)
    }

    fun current(today: LocalDate): Khatma = ensureCurrent(today)

    fun readToday(today: LocalDate): Set<Int> {
        if (settings.getStringOrNull(KEY_TODAY) != today.toString()) return emptySet()
        return decodePages(settings.getStringOrNull(KEY_TODAY_PAGES))
    }

    fun todayNewCount(today: LocalDate): Int {
        if (settings.getStringOrNull(KEY_TODAY) != today.toString()) return 0
        return settings.getInt(KEY_TODAY_NEW, 0).coerceAtLeast(0)
    }

    fun archived(): List<ArchivedKhatma> = decodeHistory(settings.getStringOrNull(KEY_HISTORY))

    /**
     * Mark [pages] on the open khatma. Repeats stay in the set once.
     * [countAsToday] is false for the one-time seed, which is not "read today".
     */
    fun markPages(today: LocalDate, pages: List<Int>, countAsToday: Boolean = true): KhatmaMarkResult {
        val current = ensureCurrent(today)
        val valid = pages.filter { it in 1..KHATMA_PAGE_COUNT }
        if (valid.isEmpty()) return KhatmaMarkResult(current, newlyCompleted = false)
        val before = current.pages.size
        val merged = applyUniquePages(current.pages, valid)
        val completedNow = before < KHATMA_PAGE_COUNT && merged.size == KHATMA_PAGE_COUNT
        val updated = current.copy(
            pages = merged,
            lastPage = valid.last(),
            end = if (merged.size == KHATMA_PAGE_COUNT) current.end ?: today else current.end,
        )
        save(updated)
        val fresh = merged.size - before
        if (countAsToday) addReadToday(today, valid.toSet(), fresh)
        return KhatmaMarkResult(updated, newlyCompleted = completedNow)
    }

    /**
     * Treat pages 1..[throughPage] as already read. Does not touch the daily
     * challenge count, and does not paint them as read today.
     */
    fun seedThrough(today: LocalDate, throughPage: Int): KhatmaMarkResult {
        resolveSeed()
        val current = ensureCurrent(today)
        if (current.pages.isNotEmpty() || throughPage !in 1..KHATMA_PAGE_COUNT) {
            return KhatmaMarkResult(current, newlyCompleted = false)
        }
        return markPages(today, (1..throughPage).toList(), countAsToday = false)
    }

    /** Archive a finished khatma and open the next one, empty, starting [today]. */
    fun startNext(today: LocalDate): Khatma {
        val current = ensureCurrent(today)
        if (!current.isComplete) return current
        val end = current.end ?: today
        val archived = archived() + ArchivedKhatma(current.number, current.start, end)
        settings.putString(KEY_HISTORY, encodeHistory(archived))
        val next = Khatma(
            number = current.number + 1,
            start = today,
            end = null,
            pages = emptySet(),
            lastPage = null,
        )
        save(next)
        settings.remove(KEY_TODAY)
        settings.remove(KEY_TODAY_PAGES)
        settings.remove(KEY_TODAY_NEW)
        return next
    }

    private fun ensureCurrent(today: LocalDate): Khatma {
        val number = settings.getInt(KEY_NUMBER, 0)
        if (number <= 0) {
            val created = Khatma(number = 1, start = today, end = null, pages = emptySet(), lastPage = null)
            save(created)
            return created
        }
        val start = settings.getStringOrNull(KEY_START).toDate() ?: today
        val end = settings.getStringOrNull(KEY_END).toDate()
        val pages = decodePages(settings.getStringOrNull(KEY_PAGES))
        val last = settings.getInt(KEY_LAST, 0).takeIf { it in 1..KHATMA_PAGE_COUNT }
        return Khatma(number, start, end, pages, last)
    }

    private fun save(khatma: Khatma) {
        settings.putInt(KEY_NUMBER, khatma.number)
        settings.putString(KEY_START, khatma.start.toString())
        if (khatma.end == null) settings.remove(KEY_END) else settings.putString(KEY_END, khatma.end.toString())
        settings.putString(KEY_PAGES, encodePages(khatma.pages))
        if (khatma.lastPage == null) settings.remove(KEY_LAST) else settings.putInt(KEY_LAST, khatma.lastPage)
    }

    private fun addReadToday(today: LocalDate, pages: Set<Int>, freshForKhatma: Int) {
        if (settings.getStringOrNull(KEY_TODAY) != today.toString()) {
            settings.putString(KEY_TODAY, today.toString())
            settings.putString(KEY_TODAY_PAGES, "")
            settings.putInt(KEY_TODAY_NEW, 0)
        }
        val merged = readToday(today) + pages
        settings.putString(KEY_TODAY, today.toString())
        settings.putString(KEY_TODAY_PAGES, encodePages(merged))
        if (freshForKhatma > 0) {
            settings.putInt(KEY_TODAY_NEW, todayNewCount(today) + freshForKhatma)
        }
    }

    companion object {
        const val KEY_NUMBER = "khatma_number"
        const val KEY_START = "khatma_start"
        const val KEY_END = "khatma_end"
        const val KEY_PAGES = "khatma_pages"
        const val KEY_LAST = "khatma_last_page"
        const val KEY_TODAY = "khatma_today_date"
        const val KEY_TODAY_PAGES = "khatma_today_pages"
        const val KEY_TODAY_NEW = "khatma_today_new"
        const val KEY_HISTORY = "khatma_history"
        const val KEY_SEED = "khatma_seed_resolved"
    }
}

data class Khatma(
    val number: Int,
    val start: LocalDate,
    val end: LocalDate?,
    val pages: Set<Int>,
    val lastPage: Int?,
) {
    val isComplete: Boolean get() = pages.size >= KHATMA_PAGE_COUNT

    fun daysOn(today: LocalDate): Int = khatmaDays(start, end ?: today)
}

data class ArchivedKhatma(
    val number: Int,
    val start: LocalDate,
    val end: LocalDate,
)

data class KhatmaMarkResult(
    val khatma: Khatma,
    val newlyCompleted: Boolean,
)

private fun encodePages(pages: Set<Int>): String =
    pages.filter { it in 1..KHATMA_PAGE_COUNT }.sorted().joinToString(",")

private fun decodePages(raw: String?): Set<Int> =
    raw.orEmpty().split(',').mapNotNull { it.toIntOrNull() }.filter { it in 1..KHATMA_PAGE_COUNT }.toSet()

private fun encodeHistory(items: List<ArchivedKhatma>): String =
    items.joinToString(";") { "${it.number}|${it.start}|${it.end}" }

private fun decodeHistory(raw: String?): List<ArchivedKhatma> =
    raw.orEmpty().split(';').mapNotNull { row ->
        val parts = row.split('|')
        if (parts.size != 3) return@mapNotNull null
        val number = parts[0].toIntOrNull() ?: return@mapNotNull null
        val start = parts[1].toDate() ?: return@mapNotNull null
        val end = parts[2].toDate() ?: return@mapNotNull null
        ArchivedKhatma(number, start, end)
    }

private fun String?.toDate(): LocalDate? =
    this?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.domain.applyUniquePages
import tools.mo3ta.salo.domain.khatmaDays

/**
 * The Quran khatma lives only on this device. Nothing here is written to
 * Firebase. Keys:
 * - `khatma_number`, `khatma_start`, `khatma_end` — the open khatma
 * - `khatma_pages` — unique pages 1..604 already read in it (sorted csv)
 * - `khatma_last_page` — furthest new page reached in this khatma (re-reads do not move it)
 * - `khatma_today_date`, `khatma_today_pages` — pages marked today (map highlight)
 * - `khatma_history` — finished khatmas, `number|start|end` joined by `;`
 * - `khatma_seed_resolved` — device flag, kept across an account restore
 * - `khatma_log_{n}` — per-khatma daily log of NEW unique pages: `date:count,…`
 * - `khatma_log_pages_{n}` — same days, page numbers credited that day: `date:1,2,3,…` (90-day window)
 * - `khatma_goal_date`, `khatma_goal_number` — optional finish target for the open khatma
 * - `khatma_wird_reminder_*` — optional local daily reminder time + toggle
 */
class KhatmaStore(
    private val settings: Settings,
    private val hijriMonthDistinctPages: HijriMonthDistinctMushafPagesStore? = null,
) {

    private val _progressEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 8)
    /** Emits when today's khatma progress or goal changes (Mushaf / Quran challenge share this store). */
    val progressEvents: SharedFlow<Unit> = _progressEvents.asSharedFlow()

    private fun notifyProgressChanged() {
        _progressEvents.tryEmit(Unit)
    }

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
        val beforePages = current.pages
        val before = beforePages.size
        val merged = applyUniquePages(beforePages, valid)
        val newlyAdded = merged - beforePages
        val newUnique = newlyAdded.size
        val completedNow = before < KHATMA_PAGE_COUNT && merged.size == KHATMA_PAGE_COUNT
        val updatedLast = resolveLastPageAfterMark(current.lastPage, newlyAdded, valid)
        val updated = current.copy(
            pages = merged,
            lastPage = updatedLast,
            end = if (merged.size == KHATMA_PAGE_COUNT) current.end ?: today else current.end,
        )
        save(updated)
        val fresh = merged.size - before
        if (countAsToday) {
            addReadToday(today, valid.toSet(), fresh)
            if (newUnique > 0) {
                addDailyLog(current.number, today, newUnique)
                addDailyLogPages(current.number, today, newlyAdded)
            }
            hijriMonthDistinctPages?.recordNewPages(today, valid)
            notifyProgressChanged()
        }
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
        clearGoal()
        return next
    }

    fun dailyLog(khatmaNumber: Int): Map<LocalDate, Int> =
        decodeDailyLog(settings.getStringOrNull(logKey(khatmaNumber)))

    /** New unique mushaf pages credited to the khatma on each day (bounded history). */
    fun dailyLogPages(khatmaNumber: Int): Map<LocalDate, Set<Int>> =
        decodeDailyPageLog(settings.getStringOrNull(logPagesKey(khatmaNumber)))

    fun newUniquePagesOn(khatmaNumber: Int, day: LocalDate): Int =
        dailyLog(khatmaNumber)[day] ?: 0

    fun goalDate(khatmaNumber: Int): LocalDate? {
        val forNumber = settings.getInt(KEY_GOAL_NUMBER, 0)
        if (forNumber != khatmaNumber) return null
        return settings.getStringOrNull(KEY_GOAL_DATE).toDate()
    }

    fun setGoal(khatmaNumber: Int, date: LocalDate?) {
        if (date == null) {
            clearGoal()
            notifyProgressChanged()
            return
        }
        settings.putInt(KEY_GOAL_NUMBER, khatmaNumber)
        settings.putString(KEY_GOAL_DATE, date.toString())
        notifyProgressChanged()
    }

    fun clearGoal() {
        settings.remove(KEY_GOAL_DATE)
        settings.remove(KEY_GOAL_NUMBER)
    }

    fun wirdReminderEnabled(): Boolean = settings.getBoolean(KEY_WIRD_REMINDER, false)

    fun setWirdReminderEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_WIRD_REMINDER, enabled)
    }

    /** Hour and minute in Cairo-local wall time; default 20:00. */
    fun wirdReminderTime(): Pair<Int, Int> {
        val raw = settings.getStringOrNull(KEY_WIRD_REMINDER_TIME) ?: DEFAULT_WIRD_TIME
        val parts = raw.split(':')
        val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 20
        val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        return hour to minute
    }

    fun setWirdReminderTime(hour: Int, minute: Int) {
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        settings.putString(
            KEY_WIRD_REMINDER_TIME,
            "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}",
        )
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

    private fun addDailyLog(khatmaNumber: Int, day: LocalDate, delta: Int) {
        if (delta <= 0) return
        val key = logKey(khatmaNumber)
        val map = decodeDailyLog(settings.getStringOrNull(key)).toMutableMap()
        map[day] = (map[day] ?: 0) + delta
        settings.putString(key, encodeDailyLog(map))
    }

    private fun addDailyLogPages(khatmaNumber: Int, day: LocalDate, pages: Set<Int>) {
        if (pages.isEmpty()) return
        val key = logPagesKey(khatmaNumber)
        val map = decodeDailyPageLog(settings.getStringOrNull(key)).toMutableMap()
        map[day] = (map[day].orEmpty() + pages).filter { it in 1..KHATMA_PAGE_COUNT }.toSet()
        val cutoff = LocalDate.fromEpochDays(day.toEpochDays() - DAILY_LOG_PAGES_MAX_DAYS)
        val pruned = map.filterKeys { it >= cutoff }
        settings.putString(key, encodeDailyPageLog(pruned))
    }

    companion object {
        private const val DEFAULT_WIRD_TIME = "20:00"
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
        const val KEY_GOAL_DATE = "khatma_goal_date"
        const val KEY_GOAL_NUMBER = "khatma_goal_number"
        const val KEY_WIRD_REMINDER = "khatma_wird_reminder_enabled"
        const val KEY_WIRD_REMINDER_TIME = "khatma_wird_reminder_time"

        fun logKey(khatmaNumber: Int): String = "khatma_log_$khatmaNumber"
        fun logPagesKey(khatmaNumber: Int): String = "khatma_log_pages_$khatmaNumber"

        const val DAILY_LOG_PAGES_MAX_DAYS = 90
    }
}

/** Furthest forward reach only; filling gaps behind [previous] does not move the resume page. */
internal fun resolveLastPageAfterMark(
    previous: Int?,
    newlyAdded: Set<Int>,
    validOrder: List<Int>,
): Int? {
    if (newlyAdded.isEmpty()) return previous
    val newInBatch = validOrder.filter { it in newlyAdded }
    val furthestNew = newInBatch.maxOrNull() ?: return previous
    return when (previous) {
        null -> furthestNew
        else -> if (furthestNew > previous) furthestNew else previous
    }
}

internal fun encodeDailyPageLog(map: Map<LocalDate, Set<Int>>): String =
    map.entries
        .sortedBy { it.key }
        .joinToString(";") { "${it.key}:${encodePages(it.value)}" }

internal fun decodeDailyPageLog(raw: String?): Map<LocalDate, Set<Int>> =
    raw.orEmpty()
        .split(';')
        .mapNotNull { entry ->
            val colon = entry.indexOf(':')
            if (colon <= 0) return@mapNotNull null
            val date = entry.substring(0, colon).toDate() ?: return@mapNotNull null
            val pages = decodePages(entry.substring(colon + 1))
            if (pages.isEmpty()) return@mapNotNull null
            date to pages
        }
        .toMap()

internal fun encodeDailyLog(map: Map<LocalDate, Int>): String =
    map.entries
        .sortedBy { it.key }
        .joinToString(",") { "${it.key}:${it.value}" }

internal fun decodeDailyLog(raw: String?): Map<LocalDate, Int> =
    raw.orEmpty()
        .split(',')
        .mapNotNull { entry ->
            val parts = entry.split(':')
            if (parts.size != 2) return@mapNotNull null
            val date = parts[0].toDate() ?: return@mapNotNull null
            val count = parts[1].toIntOrNull() ?: return@mapNotNull null
            date to count
        }
        .toMap()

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

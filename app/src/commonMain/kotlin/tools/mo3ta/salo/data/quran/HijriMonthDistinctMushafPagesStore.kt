package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.Settings
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.domain.rajab.hijriMonthKey
import tools.mo3ta.salo.platform.HijriCalendarPlatform

/**
 * Per-Hijri-month set of distinct Mushaf pages (1..604) credited via [KhatmaStore.markPages]
 * with [countAsToday] = true. Re-reads in the same month do not increase the count.
 */
class HijriMonthDistinctMushafPagesStore(private val settings: Settings) {

    fun recordNewPages(cairoDate: LocalDate, pages: Collection<Int>): Boolean {
        val monthKey = hijriMonthKey(HijriCalendarPlatform.gregorianToHijri(cairoDate))
        val valid = pages.filter { it in 1..KHATMA_PAGE_COUNT }
        if (valid.isEmpty()) return false
        val set = loadPages(monthKey).toMutableSet()
        val before = set.size
        valid.forEach { set.add(it) }
        if (set.size == before) return false
        savePages(monthKey, set)
        return true
    }

    fun distinctCount(hijriMonthKey: String): Int = loadPages(hijriMonthKey).size

    private fun loadPages(monthKey: String): Set<Int> =
        decodePages(settings.getStringOrNull(pagesKey(monthKey)))

    private fun savePages(monthKey: String, pages: Set<Int>) {
        val encoded = pages.filter { it in 1..KHATMA_PAGE_COUNT }.sorted().joinToString(",")
        if (encoded.isEmpty()) settings.remove(pagesKey(monthKey))
        else settings.putString(pagesKey(monthKey), encoded)
    }

    private fun pagesKey(monthKey: String) = "hijri_month_mushaf_pages_$monthKey"

    private fun decodePages(raw: String?): Set<Int> =
        raw.orEmpty()
            .split(',')
            .mapNotNull { it.toIntOrNull() }
            .filter { it in 1..KHATMA_PAGE_COUNT }
            .toSet()
}
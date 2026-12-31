package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.Settings
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.QuranMushafPageMilestones

/**
 * Remembers which Mushaf page-count milestones (5/10/15/20) were already celebrated
 * today so reopening the reader does not repeat them.
 */
class QuranMushafMilestoneStore(private val settings: Settings) {

    /**
     * When [countedPagesToday] is an exact threshold and not yet shown today, marks it shown
     * and returns that threshold; otherwise null.
     */
    fun consumeThresholdIfDue(today: LocalDate, countedPagesToday: Int): Int? {
        if (!QuranMushafPageMilestones.isExactThreshold(countedPagesToday)) return null
        ensureToday(today)
        val shown = readShown().toMutableSet()
        if (!shown.add(countedPagesToday)) return null
        writeShown(shown)
        return countedPagesToday
    }

    fun milestonesShownToday(today: LocalDate): Set<Int> {
        ensureToday(today)
        return readShown()
    }

    private fun ensureToday(today: LocalDate) {
        val date = today.toString()
        if (settings.getStringOrNull(KEY_DATE) == date) return
        settings.putString(KEY_DATE, date)
        settings.remove(KEY_SHOWN)
    }

    private fun readShown(): Set<Int> =
        settings.getStringOrNull(KEY_SHOWN)
            .orEmpty()
            .split(',')
            .mapNotNull { it.toIntOrNull() }
            .filter { it in QuranMushafPageMilestones.THRESHOLDS }
            .toSet()

    private fun writeShown(shown: Set<Int>) {
        val encoded = shown.sorted().joinToString(",")
        if (encoded.isEmpty()) settings.remove(KEY_SHOWN) else settings.putString(KEY_SHOWN, encoded)
    }

    private companion object {
        const val KEY_DATE = "quran_mushaf_milestones_date"
        const val KEY_SHOWN = "quran_mushaf_milestones_shown"
    }
}
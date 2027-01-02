package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.Settings
import kotlinx.datetime.LocalDate

/** Running total of mushaf Arabic letters credited today (device-local). */
class MushafLettersTodayStore(private val settings: Settings) {

    fun lettersToday(today: LocalDate): Int {
        ensureToday(today)
        return settings.getInt(KEY_TOTAL, 0)
    }

    /** Adds [pageLetterCount] and returns the new today total. Call only when a page newly credits. */
    fun addLetters(today: LocalDate, pageLetterCount: Int): Int {
        if (pageLetterCount <= 0) return lettersToday(today)
        ensureToday(today)
        val next = settings.getInt(KEY_TOTAL, 0) + pageLetterCount
        settings.putInt(KEY_TOTAL, next)
        return next
    }

    private fun ensureToday(today: LocalDate) {
        val date = today.toString()
        if (settings.getStringOrNull(KEY_DATE) == date) return
        settings.putString(KEY_DATE, date)
        settings.putInt(KEY_TOTAL, 0)
    }

    private companion object {
        const val KEY_DATE = "mushaf_letters_today_date"
        const val KEY_TOTAL = "mushaf_letters_today_total"
    }
}
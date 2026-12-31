package tools.mo3ta.salo.data.rajab

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.rajab.RajabHijriMonth
import tools.mo3ta.salo.domain.rajab.rajabHijriMonthForCairoDate
import tools.mo3ta.salo.platform.HijriCalendarPlatform

/** Local sadaqa ledger; daily totals are mirrored to Firebase as absolute sums. */
class RajabSadaqaAmountStore(private val settings: Settings) {

    private val _progressEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 8)
    val progressEvents: SharedFlow<Unit> = _progressEvents.asSharedFlow()

    fun dailySadaqaTotal(date: LocalDate): Long = readEntries(date).sum()

    fun monthlySadaqaTotal(hijriMonth: RajabHijriMonth): Long {
        val days = HijriCalendarPlatform.daysInHijriMonth(hijriMonth.year, hijriMonth.month)
        var sum = 0L
        for (day in 1..days) {
            val greg = HijriCalendarPlatform.hijriToGregorian(
                tools.mo3ta.salo.domain.ramadan.HijriParts(hijriMonth.year, hijriMonth.month, day),
            )
            sum += dailySadaqaTotal(greg)
        }
        return sum
    }

    fun addAmount(date: LocalDate, amount: Long) {
        if (amount <= 0) return
        val entries = readEntries(date).toMutableList()
        entries.add(amount)
        writeEntries(date, entries)
        _progressEvents.tryEmit(Unit)
    }

    fun lastUploadedTotal(date: LocalDate): Long =
        settings.getLong(uploadedKey(date), 0L).coerceAtLeast(0)

    fun markUploaded(date: LocalDate, total: Long) {
        if (total <= 0) {
            settings.remove(uploadedKey(date))
        } else {
            settings.putLong(uploadedKey(date), total.coerceAtLeast(0))
        }
    }

    private fun readEntries(date: LocalDate): List<Long> {
        val raw = settings.getStringOrNull(entriesKey(date)) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split(',').mapNotNull { it.trim().toLongOrNull()?.takeIf { v -> v > 0 } }
    }

    private fun writeEntries(date: LocalDate, entries: List<Long>) {
        if (entries.isEmpty()) {
            settings.remove(entriesKey(date))
        } else {
            settings.putString(entriesKey(date), entries.joinToString(","))
        }
    }

    private fun entriesKey(date: LocalDate) = "rajab_sadaqa_entries_${date}"

    private fun uploadedKey(date: LocalDate) = "rajab_sadaqa_uploaded_${date}"

    fun currentHijriMonthFor(date: LocalDate): RajabHijriMonth = rajabHijriMonthForCairoDate(date)
}
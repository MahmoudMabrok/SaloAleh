package tools.mo3ta.salo.data.rajab

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.datetime.LocalDate

class RajabAdhkarStore(private val settings: Settings) {

    private val _progressEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 8)
    /** Emits when today's adhkār progress changes (Rajab morning/evening wird share this store). */
    val progressEvents: SharedFlow<Unit> = _progressEvents.asSharedFlow()

    private fun notifyProgressChanged() {
        _progressEvents.tryEmit(Unit)
    }

    fun count(today: LocalDate, itemId: String): Int {
        val dateKey = today.toString()
        val storedDate = settings.getStringOrNull(keyDate(itemId))
        if (storedDate != dateKey) return 0
        return settings.getInt(keyCount(itemId), 0)
    }

    fun increment(today: LocalDate, itemId: String): Int {
        val dateKey = today.toString()
        val storedDate = settings.getStringOrNull(keyDate(itemId))
        if (storedDate != dateKey) {
            settings.putString(keyDate(itemId), dateKey)
            settings.putInt(keyCount(itemId), 0)
        }
        val next = settings.getInt(keyCount(itemId), 0) + 1
        settings.putInt(keyCount(itemId), next)
        notifyProgressChanged()
        return next
    }

    fun isPeriodComplete(today: LocalDate, period: RajabAdhkarPeriod): Boolean {
        val catalog = RajabAdhkarCatalog.forPeriod(period)
        if (catalog.isEmpty()) return false
        return catalog.all { count(today, it.id) >= it.targetCount }
    }

    private fun keyDate(itemId: String) = "rajab_adhkar_date_$itemId"
    private fun keyCount(itemId: String) = "rajab_adhkar_count_$itemId"
}
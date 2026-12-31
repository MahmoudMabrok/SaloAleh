package tools.mo3ta.salo.data.rajab

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.rajab.RajabHijriMonth

/** Read-only facade for private sadaqa ledgers (monthly certificate will consume this). */
class RajabSadaqaRepository(private val store: RajabSadaqaAmountStore) {

    val progressEvents = store.progressEvents

    fun dailySadaqaTotal(date: LocalDate): Long = store.dailySadaqaTotal(date)

    fun monthlySadaqaTotal(hijriMonth: RajabHijriMonth): Long = store.monthlySadaqaTotal(hijriMonth)

    fun addAmount(date: LocalDate, amount: Long) = store.addAmount(date, amount)

    fun currentHijriMonthFor(date: LocalDate): RajabHijriMonth = store.currentHijriMonthFor(date)

    fun lastUploadedTotal(date: LocalDate): Long = store.lastUploadedTotal(date)

    fun markUploaded(date: LocalDate, total: Long) = store.markUploaded(date, total)
}
package tools.mo3ta.salo.data.rajab

import tools.mo3ta.salo.domain.rajab.RajabHijriMonth
import tools.mo3ta.salo.domain.rajab.RajabPrepPrivateMonthTotals
import tools.mo3ta.salo.domain.rajab.parseHijriMonthKey

/** Bridges the month-certificate store to the local sadaqa ledger from #379. */
class RajabSadaqaPrivateMonthTotals(
    private val sadaqaRepository: RajabSadaqaRepository,
) : RajabPrepPrivateMonthTotals {
    override fun monthlySadaqaTotal(hijriMonthKey: String): Long {
        val (year, month) = parseHijriMonthKey(hijriMonthKey) ?: return 0L
        return sadaqaRepository.monthlySadaqaTotal(RajabHijriMonth(year, month))
    }
}
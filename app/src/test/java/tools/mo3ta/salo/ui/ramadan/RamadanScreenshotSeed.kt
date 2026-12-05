package tools.mo3ta.salo.ui.ramadan

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.plus
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore
import tools.mo3ta.salo.domain.ramadan.RamadanCoreDeed
import tools.mo3ta.salo.domain.ramadan.RamadanDebugOverride
import tools.mo3ta.salo.domain.ramadan.RamadanExtraDeed
import tools.mo3ta.salo.presentation.ramadan.RamadanDiaryViewModel

internal object RamadanScreenshotSeed {

    fun applyRichDemo(store: RamadanDiaryStore, viewModel: RamadanDiaryViewModel) {
        store.setDebugOverride(RamadanDebugOverride.ForceRamadanDay12)
        store.seedPreviewStreak(current = 12, longest = 12)
        viewModel.refresh()
        val window = viewModel.today.value.window ?: return
        val fullMask = RamadanCoreDeed.entries.fold(0) { acc, deed -> acc or deed.bit }
        for (index in 1 until 12) {
            val date = window.adjustedStart.plus(DatePeriod(days = index - 1))
            store.seedPreviewDayMask(date.toString(), fullMask)
        }
        val day12 = window.adjustedStart.plus(DatePeriod(days = 11))
        val partial =
            RamadanCoreDeed.Fajr.bit or
                RamadanCoreDeed.Dhuhr.bit or
                RamadanCoreDeed.Asr.bit or
                RamadanCoreDeed.Maghrib.bit or
                RamadanCoreDeed.MorningAdhkar.bit or
                RamadanCoreDeed.AfterPrayerAdhkar.bit or
                RamadanCoreDeed.Charity.bit
        val extra = 1 shl RamadanExtraDeed.Suhoor.ordinal
        store.seedPreviewDayMask(day12.toString(), partial, extra)
        viewModel.refresh()
    }

    fun applyEmptyDay(store: RamadanDiaryStore, viewModel: RamadanDiaryViewModel) {
        store.setDebugOverride(RamadanDebugOverride.ForceRamadanDay12)
        store.seedPreviewStreak(current = 0, longest = 0)
        viewModel.refresh()
    }
}
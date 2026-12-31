package tools.mo3ta.salo.data.rajab

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.rajab.RajabHijriMonth

class RajabSadaqaAmountStoreTest {

    private val day = LocalDate(2026, 12, 13)

    @Test
    fun entries_sum_to_daily_and_monthly_totals() {
        val store = RajabSadaqaAmountStore(MapSettings())
        store.addAmount(day, 100)
        store.addAmount(day, 50)
        store.addAmount(LocalDate(2026, 12, 14), 200)
        assertEquals(150, store.dailySadaqaTotal(day))
        assertEquals(350, store.monthlySadaqaTotal(store.currentHijriMonthFor(day)))
    }

    @Test
    fun repository_exposes_monthly_and_daily() {
        val store = RajabSadaqaAmountStore(MapSettings())
        val repo = RajabSadaqaRepository(store)
        repo.addAmount(day, 75)
        assertEquals(75, repo.dailySadaqaTotal(day))
        val month = repo.currentHijriMonthFor(day)
        assertEquals(75, repo.monthlySadaqaTotal(RajabHijriMonth(month.year, month.month)))
    }

    @Test
    fun uploadedTotalTracksFirebaseMirror() {
        val store = RajabSadaqaAmountStore(MapSettings())
        val day = kotlinx.datetime.LocalDate(2026, 12, 13)
        assertEquals(0, store.lastUploadedTotal(day))
        store.markUploaded(day, 500)
        assertEquals(500, store.lastUploadedTotal(day))
        store.markUploaded(day, 0)
        assertEquals(0, store.lastUploadedTotal(day))
    }
}
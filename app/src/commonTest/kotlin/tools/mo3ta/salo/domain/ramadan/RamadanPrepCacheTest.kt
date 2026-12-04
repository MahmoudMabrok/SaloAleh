package tools.mo3ta.salo.domain.ramadan

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class RamadanPrepCacheTest {

    @Test
    fun refreshWhenNeverFetched() {
        assertTrue(shouldRefreshRamadanPrepCatalog(lastFetchedDate = null, today = LocalDate(2026, 3, 1)))
    }

    @Test
    fun refreshWhenLastFetchWasYesterday() {
        assertTrue(
            shouldRefreshRamadanPrepCatalog(
                lastFetchedDate = LocalDate(2026, 3, 1),
                today = LocalDate(2026, 3, 2),
            ),
        )
    }

    @Test
    fun noRefreshWhenAlreadyFetchedToday() {
        assertFalse(
            shouldRefreshRamadanPrepCatalog(
                lastFetchedDate = LocalDate(2026, 3, 2),
                today = LocalDate(2026, 3, 2),
            ),
        )
    }
}
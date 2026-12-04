package tools.mo3ta.salo.ramadanprep

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RamadanPrepCachePolicyTest {

    @Test
    fun refreshWhenNeverFetched() {
        assertTrue(shouldRefreshRamadanPrepRemote(null, "2026-12-04"))
    }

    @Test
    fun refreshWhenCairoDayChanged() {
        assertTrue(shouldRefreshRamadanPrepRemote("2026-12-03", "2026-12-04"))
    }

    @Test
    fun skipRefreshSameCairoDay() {
        assertFalse(shouldRefreshRamadanPrepRemote("2026-12-04", "2026-12-04"))
    }
}
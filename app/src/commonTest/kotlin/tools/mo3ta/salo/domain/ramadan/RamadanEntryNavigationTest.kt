package tools.mo3ta.salo.domain.ramadan

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RamadanEntryNavigationTest {

    @Test
    fun hiddenPhaseOpensPrep() {
        assertTrue(opensRamadanPrepOnEntryTap(RamadanSectionPhase.Hidden))
        assertFalse(opensRamadanDiaryOnEntryTap(RamadanSectionPhase.Hidden))
    }

    @Test
    fun ramadanAndEidOpenDiary() {
        val ramadan = RamadanSectionPhase.Ramadan(12, 30, 1448)
        val eid = RamadanSectionPhase.Eid(1, 1448)
        assertTrue(opensRamadanDiaryOnEntryTap(ramadan))
        assertTrue(opensRamadanDiaryOnEntryTap(eid))
        assertFalse(opensRamadanPrepOnEntryTap(ramadan))
        assertFalse(opensRamadanPrepOnEntryTap(eid))
    }
}
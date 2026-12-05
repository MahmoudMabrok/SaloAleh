package tools.mo3ta.salo.ramadanprep

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RamadanPrepVisibilityTest {

    @Test
    fun visibleInShaabanAndRamadan() {
        assertTrue(isRamadanPrepSeasonVisible(SHA_BAN_MONTH))
        assertTrue(isRamadanPrepSeasonVisible(RAMADAN_MONTH))
    }

    @Test
    fun hiddenOutsideSeason() {
        assertFalse(isRamadanPrepSeasonVisible(7))
        assertFalse(isRamadanPrepSeasonVisible(10))
    }

    @Test
    fun forceVisibleOverrides() {
        assertTrue(isRamadanPrepSeasonVisible(1, forceVisible = true))
    }
}
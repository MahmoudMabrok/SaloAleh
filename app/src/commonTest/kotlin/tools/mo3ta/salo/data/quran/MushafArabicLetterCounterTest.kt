package tools.mo3ta.salo.data.quran

import kotlin.test.Test
import kotlin.test.assertEquals

class MushafArabicLetterCounterTest {

    @Test
    fun fatihaAyahTwoSampleCount() {
        val ayah = "ٱلۡحَمۡدُ لِلَّهِ رَبِّ ٱلۡعَٰلَمِينَ"
        assertEquals(17, MushafArabicLetterCounter.countLetters(ayah))
    }

    @Test
    fun pageOnePrecomputedMatchesHandCheckedSample() {
        assertEquals(139, MushafPageLetterCounts.letterCount(1))
    }

    @Test
    fun pageTwoPrecomputed() {
        assertEquals(160, MushafPageLetterCounts.letterCount(2))
    }
}
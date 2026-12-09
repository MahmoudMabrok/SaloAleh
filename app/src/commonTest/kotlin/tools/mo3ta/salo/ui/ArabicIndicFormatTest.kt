package tools.mo3ta.salo.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class ArabicIndicFormatTest {

    @Test
    fun formatScoreArabicIndicGroupsEveryThousands() {
        assertEquals("٠", formatScoreArabicIndic(0))
        assertEquals("٩٩٩", formatScoreArabicIndic(999))
        assertEquals("١٬٠٠٠", formatScoreArabicIndic(1000))
        assertEquals("١٬٢٣٤٬٥٦٧", formatScoreArabicIndic(1_234_567))
        assertEquals("١٢٣٬٤٥٦٬٧٨٩", formatScoreArabicIndic(123_456_789))
        assertEquals("١٢٤٬٠٠٠٬٠٠٠", formatScoreArabicIndic(124_000_000))
        assertEquals("٤٥٬٠٠٠٬٠٠٠", formatScoreArabicIndic(45_000_000))
    }

    @Test
    fun formatLongArabicIndicGroupedHandlesBillions() {
        assertEquals("٩٬٨٧٦٬٥٤٣٬٢١٠", formatLongArabicIndicGrouped(9_876_543_210L))
    }
}
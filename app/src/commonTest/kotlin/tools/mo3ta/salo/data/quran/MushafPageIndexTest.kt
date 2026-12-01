package tools.mo3ta.salo.data.quran

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MushafPageIndexTest {

    @Test
    fun juzRowsCoverEveryPageOnce() {
        val covered = mutableListOf<Int>()
        for (juz in 1..MushafPageIndex.JUZ_COUNT) {
            val pages = MushafPageIndex.juzPages(juz)
            pages.forEach { page ->
                assertEquals(juz, MushafPageIndex.juzOf(page))
                assertTrue(MushafPageIndex.hizbOf(page) in 1..MushafPageIndex.HIZB_COUNT)
            }
            covered += pages
        }
        assertEquals((1..MushafPageIndex.PAGE_COUNT).toList(), covered)
    }

    @Test
    fun page201IsJuz11FollowingThePrintedDivision() {
        assertEquals(10, MushafPageIndex.juzOf(200))
        assertEquals(11, MushafPageIndex.juzOf(201))
        assertEquals(20, MushafPageIndex.hizbOf(200))
        assertEquals(21, MushafPageIndex.hizbOf(201))
    }

    @Test
    fun theSurahThatOpensAPageIsTheEarlierOneWhenTheyShareIt() {
        assertEquals("الفاتحة", MushafPageIndex.surahOf(1).nameArabic)
        assertEquals("البقرة", MushafPageIndex.surahOf(2).nameArabic)
        assertEquals("البقرة", MushafPageIndex.surahOf(49).nameArabic)
        assertEquals("النساء", MushafPageIndex.surahOf(106).nameArabic)
        assertEquals("الإخلاص", MushafPageIndex.surahOf(604).nameArabic)
    }
}

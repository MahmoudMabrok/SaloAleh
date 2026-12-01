package tools.mo3ta.salo.data.quran

import io.github.sherifshabans.mushaf.DivisionKind
import io.github.sherifshabans.mushaf.MushafDivisions
import io.github.sherifshabans.mushaf.Quran
import kotlin.test.Test
import kotlin.test.assertEquals

/** The static page table must stay a copy of mushaf-text-customizable, not a guess. */
class MushafPageIndexLibraryTest {

    @Test
    fun surahRangesMatchTheLibrary() {
        assertEquals(MushafPageIndex.surahs.size, Quran.surahs.size)
        Quran.surahs.forEachIndexed { index, surah ->
            val ours = MushafPageIndex.surahs[index]
            assertEquals(surah.number, ours.number)
            assertEquals(surah.nameArabic, ours.nameArabic)
            assertEquals(surah.startPage, ours.startPage)
            assertEquals(surah.endPage, ours.endPage)
        }
    }

    @Test
    fun hizbStartsMatchMushafDivisions() {
        val starts = MushafDivisions.quarters.filter {
            it.kind == DivisionKind.JUZ || it.kind == DivisionKind.HIZB
        }
        assertEquals(MushafPageIndex.HIZB_COUNT, starts.size)
        starts.forEach { mark ->
            assertEquals(mark.hizb, MushafPageIndex.hizbOf(mark.page))
            assertEquals(mark.juz, MushafPageIndex.juzOf(mark.page))
        }
    }
}

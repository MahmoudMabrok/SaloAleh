package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import tools.mo3ta.salo.data.quran.MushafPageIndex

class AlBaqaraMushafStartPageTest {

    @Test
    fun startPage_isFirstMadinahPageOfSurahAlBaqara() {
        val surah = MushafPageIndex.surahs.first { it.number == 2 }
        assertEquals(2, surah.startPage)
        assertEquals(surah.startPage, ALBAQARA_MUSHAF_START_PAGE)
    }
}
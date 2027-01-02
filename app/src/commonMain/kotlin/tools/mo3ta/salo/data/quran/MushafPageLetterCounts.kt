package tools.mo3ta.salo.data.quran

/** Letter totals per Madinah mushaf page (1..604). */
object MushafPageLetterCounts {
    fun letterCount(page: Int): Int = MushafPageLetterCountsData.letterCount(page)
}
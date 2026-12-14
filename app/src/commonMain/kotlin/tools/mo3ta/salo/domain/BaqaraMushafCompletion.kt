package tools.mo3ta.salo.domain

/**
 * Surah Al-Baqara ends on this Madinah mushaf page ([MushafPageIndex] surah 2 `endPage`).
 * Auto-completion uses the same 15s on-screen dwell as other mushaf page credits.
 */
const val ALBAQARA_MUSHAF_END_PAGE = 49

/** Resume in-challenge Baqara mushaf at last opened page when it lies in surah 2, else page 2. */
fun alBaqaraMushafResumePage(lastOpenedMushafPage: Int?): Int =
    lastOpenedMushafPage?.takeIf { it in ALBAQARA_MUSHAF_START_PAGE..ALBAQARA_MUSHAF_END_PAGE }
        ?: ALBAQARA_MUSHAF_START_PAGE

/**
 * Decides whether finishing the mushaf on the last Baqara page should record today's reading.
 * Only evaluated from the Baqara challenge's mushaf entry (not khatma / Quran challenge).
 */
object BaqaraMushafCompletion {

    fun isSurahEndPage(page: Int, endPage: Int = ALBAQARA_MUSHAF_END_PAGE): Boolean =
        page == endPage

    fun shouldAutoRecord(
        qualifiedPage: Int,
        endPage: Int = ALBAQARA_MUSHAF_END_PAGE,
        mushafSessionOpen: Boolean,
        suppressAutoBecauseCountedSinceLastMushafClose: Boolean,
        alreadyRecordedThisMushafSession: Boolean,
    ): Boolean =
        mushafSessionOpen &&
            !suppressAutoBecauseCountedSinceLastMushafClose &&
            !alreadyRecordedThisMushafSession &&
            isSurahEndPage(qualifiedPage, endPage)
}
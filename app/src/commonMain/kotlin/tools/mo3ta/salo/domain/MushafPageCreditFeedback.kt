package tools.mo3ta.salo.domain

import tools.mo3ta.salo.data.quran.MushafPageLetterCounts

/** Brief Mushaf reader feedback shown when a page is newly credited today. */
sealed class MushafPageCreditFeedback {
    /** Per-page letter count when the setting is on and the page is not a milestone. */
    data class PageLetters(val pageLetters: Int, val todayLetters: Int) : MushafPageCreditFeedback()

    data class DailyMilestone(val pagesCountedToday: Int) : MushafPageCreditFeedback()

    companion object {
        fun forCreditedPage(
            milestoneThreshold: Int?,
            page: Int,
            todayLetters: Int,
            showLetterChip: Boolean,
        ): MushafPageCreditFeedback? {
            if (milestoneThreshold != null) return DailyMilestone(milestoneThreshold)
            if (!showLetterChip) return null
            val pageLetters = MushafPageLetterCounts.letterCount(page)
            return PageLetters(pageLetters = pageLetters, todayLetters = todayLetters)
        }
    }
}
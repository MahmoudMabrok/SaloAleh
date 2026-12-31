package tools.mo3ta.salo.domain

/** Brief Mushaf reader feedback shown when a page is newly credited today. */
sealed class MushafPageCreditFeedback {
    data object WellDone : MushafPageCreditFeedback()
    data class DailyMilestone(val pagesCountedToday: Int) : MushafPageCreditFeedback()

    companion object {
        fun fromThreshold(threshold: Int?): MushafPageCreditFeedback =
            if (threshold != null) DailyMilestone(threshold) else WellDone
    }
}
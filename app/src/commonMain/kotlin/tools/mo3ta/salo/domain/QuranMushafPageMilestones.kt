package tools.mo3ta.salo.domain

/** Daily Mushaf read milestones shown once per Cairo day while the reader is open. */
object QuranMushafPageMilestones {
    val THRESHOLDS: List<Int> = listOf(5, 10, 15, 20)

    /** True when [countedPagesToday] is exactly one of [THRESHOLDS] (not merely ≥). */
    fun isExactThreshold(countedPagesToday: Int): Boolean =
        countedPagesToday in THRESHOLDS
}
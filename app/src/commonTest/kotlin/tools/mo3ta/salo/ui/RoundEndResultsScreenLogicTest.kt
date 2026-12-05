package tools.mo3ta.salo.ui

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import tools.mo3ta.salo.domain.Achievement

class RoundEndResultsScreenLogicTest {

    @Test
    fun top10_honor_only_for_ranks_one_through_ten() {
        assertTrue(
            showRoundEndTop10Honor(
                Achievement.RankAchievement("2026-11-06", 2, LocalDate(2026, 11, 6)),
            ),
        )
        assertFalse(
            showRoundEndTop10Honor(
                Achievement.RankAchievement("2026-11-06", 14, LocalDate(2026, 11, 6)),
            ),
        )
        assertFalse(showRoundEndTop10Honor(null))
    }
}
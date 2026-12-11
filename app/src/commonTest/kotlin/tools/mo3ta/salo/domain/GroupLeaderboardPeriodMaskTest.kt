package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GroupLeaderboardPeriodMaskTest {

    @Test
    fun roundScoreHide_coversTodayAndWeek_notAllTime() {
        assertTrue(GroupLeaderboardPeriod.TODAY.masksDuringRoundScoreHide())
        assertTrue(GroupLeaderboardPeriod.WEEK.masksDuringRoundScoreHide())
        assertFalse(GroupLeaderboardPeriod.ALL_TIME.masksDuringRoundScoreHide())
    }

    @Test
    fun maskRoundCompetitionAggregateTotal_masksRegardlessOfViewer() {
        assertTrue(maskRoundCompetitionAggregateTotal(true, GroupLeaderboardPeriod.WEEK))
        assertTrue(maskRoundCompetitionAggregateTotal(true, GroupLeaderboardPeriod.TODAY))
        assertFalse(maskRoundCompetitionAggregateTotal(true, GroupLeaderboardPeriod.ALL_TIME))
        assertFalse(maskRoundCompetitionAggregateTotal(false, GroupLeaderboardPeriod.WEEK))
    }

    @Test
    fun maskRoundCompetitionScore_respectsPeriod() {
        assertTrue(
            maskRoundCompetitionScore(
                maskActive = true,
                period = GroupLeaderboardPeriod.TODAY,
                revealScore = false,
            ),
        )
        assertFalse(
            maskRoundCompetitionScore(
                maskActive = true,
                period = GroupLeaderboardPeriod.ALL_TIME,
                revealScore = false,
            ),
        )
        assertFalse(
            maskRoundCompetitionScore(
                maskActive = true,
                period = GroupLeaderboardPeriod.TODAY,
                revealScore = true,
            ),
        )
    }
}
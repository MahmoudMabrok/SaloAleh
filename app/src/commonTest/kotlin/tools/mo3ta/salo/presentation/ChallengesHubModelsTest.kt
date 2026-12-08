package tools.mo3ta.salo.presentation

import kotlin.test.Test
import kotlin.test.assertEquals
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui
import tools.mo3ta.salo.presentation.KhatmaUi
import tools.mo3ta.salo.ui.challenges.quranSectionProgress

class ChallengesHubModelsTest {

    @Test
    fun daySummaryCountsCompletedGoalsAndLongestStreak() {
        val snapshots = mapOf(
            ChallengeType.GHARS to ChallengeDailySnapshot(todayCount = 100, dailyGoal = 100, streak = 3),
            ChallengeType.DHIKR to ChallengeDailySnapshot(todayCount = 50, dailyGoal = 100, streak = 9),
        )
        val summary = ChallengesViewModel.buildDaySummary(
            challengeSnapshots = snapshots,
            albaqara = ChallengeDailySnapshot(todayCount = 1, dailyGoal = 1),
            streaks = mapOf(ChallengeType.DHIKR to 9, ChallengeType.GHARS to 3),
        )
        assertEquals(2, summary.completed)
        assertEquals(1, summary.inProgress)
        assertEquals(0, summary.notStarted)
        assertEquals(3, summary.total)
        assertEquals(9, summary.longestStreak)
    }

    @Test
    fun quranSectionCountsWirdAndAlBaqara() {
        val hero = ChallengesQuranHeroState(
            khatma = KhatmaUi(),
            phase2 = KhatmaPhase2Ui(dailyWirdTarget = 10, wirdDone = true),
            hasFinishGoal = true,
        )
        val (done, total) = quranSectionProgress(
            hero,
            ChallengeDailySnapshot(todayCount = 0, dailyGoal = 1),
        )
        assertEquals(2, total)
        assertEquals(1, done)
    }
}
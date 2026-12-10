package tools.mo3ta.salo.presentation

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.dhikr.DhikrChallengeStore
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui
import tools.mo3ta.salo.presentation.KhatmaUi
import tools.mo3ta.salo.ui.challenges.quranSectionProgress

class ChallengesHubModelsTest {

    @Test
    fun saidToday_trueWhenAnyProgress_falseAtZero() {
        assertEquals(false, ChallengeDailySnapshot(todayCount = 0, dailyGoal = 100).saidToday)
        assertEquals(true, ChallengeDailySnapshot(todayCount = 1, dailyGoal = 100).saidToday)
        assertEquals(true, ChallengeDailySnapshot(todayCount = 100, dailyGoal = 100).saidToday)
    }

    @Test
    fun saidToday_independentOfDailyGoalCompletion() {
        val partial = ChallengeDailySnapshot(todayCount = 7, dailyGoal = 100)
        assertEquals(true, partial.saidToday)
        assertEquals(false, partial.isComplete)
    }

    /**
     * Hub passes an explicit Cairo [LocalDate] into stores; progress from yesterday must not count as said today
     * when the device calendar has rolled forward (stores key off the passed day, not device-local midnight).
     */
    @Test
    fun saidToday_resetsWhenHubDayAdvancesPastStoredProgress() {
        val store = DhikrChallengeStore(MapSettings())
        val yesterday = LocalDate(2026, 7, 10)
        val today = LocalDate(2026, 7, 11)
        store.incrementToday(yesterday)
        val yesterdaySnap = ChallengeDailySnapshot(todayCount = store.todayCount(yesterday), dailyGoal = 100)
        val todaySnap = ChallengeDailySnapshot(todayCount = store.todayCount(today), dailyGoal = 100)
        assertTrue(yesterdaySnap.saidToday)
        assertFalse(todaySnap.saidToday)
    }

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
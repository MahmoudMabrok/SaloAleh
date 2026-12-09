package tools.mo3ta.salo.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import tools.mo3ta.salo.data.engagement.ChallengeBadgeStore
import tools.mo3ta.salo.data.engagement.DailyGoalStore
import tools.mo3ta.salo.data.engagement.EngagementStore
import tools.mo3ta.salo.data.engagement.OsmaBadgeCoordinator
import tools.mo3ta.salo.data.engagement.RoundStreakStore
import tools.mo3ta.salo.domain.Achievement
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.OsmaBadgeState

class AchievementsViewModel(
    engagementStore: EngagementStore,
    roundStreakStore: RoundStreakStore,
    challengeBadgeStore: ChallengeBadgeStore,
    private val dailyGoalStore: DailyGoalStore,
    private val osmaBadgeCoordinator: OsmaBadgeCoordinator,
) : ViewModel() {

    private val cairoZone = TimeZone.of("Africa/Cairo")

    private val _achievements = MutableStateFlow<List<Achievement>>(
        engagementStore.getAllAchievements() + roundStreakStore.getEarnedBadges(),
    )
    val achievements: StateFlow<List<Achievement>> = _achievements.asStateFlow()

    private val _currentStreak = MutableStateFlow(engagementStore.getCurrentStreak())
    val currentStreak: StateFlow<Int> = _currentStreak.asStateFlow()

    private val _challengeBadgeCounts = MutableStateFlow(challengeBadgeStore.getWinCounts())
    val challengeBadgeCounts: StateFlow<Map<ChallengeType, Int>> = _challengeBadgeCounts.asStateFlow()

    private val _osmaBadges = MutableStateFlow(refreshOsma())
    val osmaBadges: StateFlow<List<OsmaBadgeState>> = _osmaBadges.asStateFlow()

    fun refreshOsmaBadges() {
        _osmaBadges.value = refreshOsma()
    }

    private fun refreshOsma(): List<OsmaBadgeState> {
        val today = Clock.System.todayIn(cairoZone)
        val progress = dailyGoalStore.todayProgress(today)
        osmaBadgeCoordinator.sync(today, progress, lifetimeSalawatHint = null)
        return osmaBadgeCoordinator.currentStates()
    }
}
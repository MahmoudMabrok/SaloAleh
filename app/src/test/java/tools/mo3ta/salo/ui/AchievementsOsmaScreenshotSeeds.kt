package tools.mo3ta.salo.ui

import com.russhwolf.settings.MapSettings
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore
import tools.mo3ta.salo.data.engagement.ChallengeBadgeStore
import tools.mo3ta.salo.data.engagement.DailyGoalStore
import tools.mo3ta.salo.data.engagement.EngagementStore
import tools.mo3ta.salo.data.engagement.OsmaBadgeCoordinator
import tools.mo3ta.salo.data.engagement.OsmaBadgeStore
import tools.mo3ta.salo.data.engagement.RoundStreakStore
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.OsmaBadgeId
import tools.mo3ta.salo.domain.OsmaBadgeUnlock
import tools.mo3ta.salo.presentation.AchievementsViewModel

internal object AchievementsOsmaScreenshotSeeds {

    val cairoToday: LocalDate = LocalDate(2026, 6, 12)

    fun viewModel(): AchievementsViewModel {
        val settings = MapSettings()
        val engagementStore = EngagementStore(settings)
        val roundStreakStore = RoundStreakStore(settings)
        val challengeBadgeStore = ChallengeBadgeStore(settings)
        val dailyGoalStore = DailyGoalStore(settings)
        val osmaBadgeStore = OsmaBadgeStore(settings)

        engagementStore.checkAndSaveRankAchievement(
            roundKey = "2026-05-16",
            rank = 2,
            today = cairoToday,
            score = 18_500,
        )
        settings.putInt("round_streak_count", 12)
        settings.putInt("round_streak_best", 12)
        settings.putString("round_streak_last_active", cairoToday.toString())

        dailyGoalStore.recordTap(cairoToday, 120)

        challengeBadgeStore.recordWin(ChallengeType.DHIKR, cairoToday.minusDays(8))
        challengeBadgeStore.recordWin(ChallengeType.BAQIYAT, cairoToday.minusDays(6))
        challengeBadgeStore.recordWin(ChallengeType.ISTIGHFAR, cairoToday.minusDays(4))

        osmaBadgeStore.noteLifetimeSalawat(5_500)
        osmaBadgeStore.noteDailySalawatProgress(cairoToday, 120)
        osmaBadgeStore.recordUnlocks(
            listOf(
                OsmaBadgeUnlock(OsmaBadgeId.STREAK_SALAWAT_7, LocalDate(2026, 1, 7)),
                OsmaBadgeUnlock(OsmaBadgeId.LIFETIME_SALAWAT_1K, LocalDate(2026, 2, 1)),
                OsmaBadgeUnlock(OsmaBadgeId.KHATMA_FIRST, LocalDate(2026, 3, 15)),
            ),
        )
        osmaBadgeStore.markBackfillDone()

        val coordinator = OsmaBadgeCoordinator(
            osmaBadgeStore = osmaBadgeStore,
            roundStreakStore = roundStreakStore,
            challengeBadgeStore = challengeBadgeStore,
            engagementStore = engagementStore,
            khatmaStore = KhatmaStore(settings),
            alBaqaraChallengeStore = AlBaqaraChallengeStore(settings),
        )
        coordinator.sync(cairoToday, dailyGoalStore.todayProgress(cairoToday), lifetimeSalawatHint = 5_500)

        return AchievementsViewModel(
            engagementStore = engagementStore,
            roundStreakStore = roundStreakStore,
            challengeBadgeStore = challengeBadgeStore,
            dailyGoalStore = dailyGoalStore,
            osmaBadgeCoordinator = coordinator,
        )
    }

    private fun LocalDate.minusDays(days: Int): LocalDate =
        LocalDate.fromEpochDays(toEpochDays() - days)
}
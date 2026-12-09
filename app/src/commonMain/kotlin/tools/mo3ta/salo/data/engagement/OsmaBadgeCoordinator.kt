package tools.mo3ta.salo.data.engagement

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.domain.Achievement
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.OsmaBadgeId
import tools.mo3ta.salo.domain.OsmaBadgeSignals
import tools.mo3ta.salo.domain.OsmaBadgeState
import tools.mo3ta.salo.domain.OsmaBadgeUnlock

/**
 * Reads existing stores, updates auxiliary ledgers, and evaluates أوسمة idempotently.
 */
class OsmaBadgeCoordinator(
    private val osmaBadgeStore: OsmaBadgeStore,
    private val roundStreakStore: RoundStreakStore,
    private val challengeBadgeStore: ChallengeBadgeStore,
    private val engagementStore: EngagementStore,
    private val khatmaStore: KhatmaStore,
    private val alBaqaraChallengeStore: AlBaqaraChallengeStore,
) {

    fun sync(
        today: LocalDate,
        cairoDailySalawat: Int,
        lifetimeSalawatHint: Long? = null,
        rankAchievements: List<Achievement.RankAchievement> = rankAchievementsFromEngagement(),
    ): List<OsmaBadgeUnlock> {
        lifetimeSalawatHint?.let { osmaBadgeStore.noteLifetimeSalawat(it) }
        osmaBadgeStore.noteDailySalawatProgress(today, cairoDailySalawat)

        if (!osmaBadgeStore.ensureBackfillRan()) {
            osmaBadgeStore.backfillFromLegacy(
                today = today,
                roundStreakBest = roundStreakStore.getBestStreak(),
                engagementStore = engagementStore,
                rankAchievements = rankAchievements,
                challengeWinCounts = challengeBadgeStore.getWinCounts(),
                completedKhatmas = khatmaStore.archived().size,
                albaqaraLifetime = alBaqaraChallengeStore.lifetimeCount(),
                lifetimeHint = lifetimeSalawatHint ?: osmaBadgeStore.lifetimeSalawat(),
            )
        }

        val signals = collectSignals(rankAchievements)
        val existing = osmaBadgeStore.unlockedDates().keys
        val fresh = tools.mo3ta.salo.domain.OsmaBadgeEvaluator.newlyUnlocked(signals, existing, today)
        osmaBadgeStore.recordUnlocks(fresh)
        return fresh
    }

    fun onSalawatCounted(today: LocalDate, delta: Int, cairoDailyProgress: Int, lifetimeHint: Long?) {
        osmaBadgeStore.addLocalSalawat(delta)
        lifetimeHint?.let { osmaBadgeStore.noteLifetimeSalawat(it) }
        osmaBadgeStore.noteDailySalawatProgress(today, cairoDailyProgress)
    }

    fun currentStates(rankAchievements: List<Achievement.RankAchievement> = rankAchievementsFromEngagement()): List<OsmaBadgeState> =
        osmaBadgeStore.buildStates(collectSignals(rankAchievements))

    fun peekCelebration(): OsmaBadgeId? = osmaBadgeStore.peekUnannouncedUnlock()

    fun dismissCelebration(id: OsmaBadgeId) {
        osmaBadgeStore.markAnnounced(id)
    }

    private fun collectSignals(rankAchievements: List<Achievement.RankAchievement>): OsmaBadgeSignals =
        OsmaBadgeSignals(
            bestSalawatStreak = roundStreakStore.getBestStreak(),
            lifetimeSalawat = osmaBadgeStore.lifetimeSalawat(),
            bestFridaySalawat = osmaBadgeStore.bestFridaySalawat(),
            completedKhatmas = khatmaStore.archived().size,
            albaqaraLifetimePages = alBaqaraChallengeStore.lifetimeCount(),
            podiumTop3Finishes = rankAchievements.count { it.rank in 1..3 },
            challengeWinDays = challengeBadgeStore.getWinCounts(),
        )

    private fun rankAchievementsFromEngagement(): List<Achievement.RankAchievement> =
        engagementStore.getAllAchievements().filterIsInstance<Achievement.RankAchievement>()
}
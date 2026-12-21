package tools.mo3ta.salo.presentation

import tools.mo3ta.salo.domain.ChallengeType

data class ChallengeDailySnapshot(
    val todayCount: Int = 0,
    val dailyGoal: Int = 1,
    /** Community sum for today (RTDB day node), when [communityTotalsKnown]. */
    val communityToday: Int = 0,
    /** Community all-time sum (RTDB challenge root), when [communityTotalsKnown]. */
    val lifetimeTotal: Int = 0,
    val streak: Int = 0,
    /** Remaining streak-freeze days in the current absence window ([ChallengeBadgeStore]). */
    val freezeRemaining: Int = 0,
    /** False until a successful RTDB read or a same-day cache hydrate (grid shows placeholder). */
    val communityTotalsKnown: Boolean = false,
) {
    /** User logged any progress for this challenge on the hub's Cairo calendar day. */
    val saidToday: Boolean get() = todayCount > 0
    val isComplete: Boolean get() = todayCount >= dailyGoal && dailyGoal > 0
    val remaining: Int get() = (dailyGoal - todayCount).coerceAtLeast(0)
    val progressFraction: Float
        get() = if (dailyGoal <= 0) 0f else (todayCount.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
}

data class ChallengesDaySummary(
    val completed: Int = 0,
    val inProgress: Int = 0,
    val notStarted: Int = 0,
    val total: Int = 0,
    val longestStreak: Int = 0,
)

data class ChallengesQuranHeroState(
    val khatma: KhatmaUi = KhatmaUi(),
    val phase2: KhatmaPhase2Ui = KhatmaPhase2Ui(),
    val challengeTodayCount: Int = 0,
    val hasFinishGoal: Boolean = false,
) {
    val continuePage: Int
        get() = khatma.lastPage ?: khatma.firstUnread ?: 1
}

val CHALLENGES_DAILY_SUMMARY_TYPES: List<ChallengeType> = listOf(
    ChallengeType.QURAN,
    ChallengeType.GHARS,
    ChallengeType.ZABAD,
    ChallengeType.ALF_HASANA,
    ChallengeType.KALIMAT,
    ChallengeType.BAQIYAT,
    ChallengeType.DHIKR,
    ChallengeType.HAWQALA,
    ChallengeType.ISTIGHFAR,
)
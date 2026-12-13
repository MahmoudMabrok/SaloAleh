package tools.mo3ta.salo.domain.rajab

import tools.mo3ta.salo.domain.ALBAQARA_CHALLENGE_DAILY_GOAL

data class RajabAlBaqaraDayProgress(
    val count: Int,
    val objectiveMet: Boolean,
)

/**
 * Rajab / Shaʿbān «البقرة كل يوم» from [tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore]
 * (same ledger as the Al-Baqarah challenge).
 */
fun rajabAlBaqaraDayProgress(todayCount: Int): RajabAlBaqaraDayProgress {
    val count = todayCount.coerceAtLeast(0)
    return RajabAlBaqaraDayProgress(
        count = count,
        objectiveMet = count >= ALBAQARA_CHALLENGE_DAILY_GOAL,
    )
}
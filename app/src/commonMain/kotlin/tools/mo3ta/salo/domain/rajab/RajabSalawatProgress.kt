package tools.mo3ta.salo.domain.rajab

data class RajabSalawatDayProgress(
    val count: Int,
    val objectiveMet: Boolean,
)

/**
 * Rajab / Shaʿbān «١٠٠٠ صلاة» progress from today's main salawat tap counter
 * ([tools.mo3ta.salo.data.engagement.DailyGoalStore.todayProgress]).
 */
fun rajabSalawatDayProgress(dailyGoalProgress: Int): RajabSalawatDayProgress {
    val count = dailyGoalProgress.coerceAtLeast(0)
    return RajabSalawatDayProgress(
        count = count,
        objectiveMet = count >= RAJAB_SALAWAT_DAILY_TARGET,
    )
}
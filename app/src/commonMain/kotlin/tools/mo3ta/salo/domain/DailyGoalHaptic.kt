package tools.mo3ta.salo.domain

/** On-time for each daily-goal completion pulse (milliseconds). */
const val DAILY_GOAL_HAPTIC_PULSE_MS = 120L

/** Maximum pulses in one haptic pattern when many daily goals are crossed at once. */
const val DAILY_GOAL_HAPTIC_MAX_PULSES = 5

/**
 * Returns how many short haptic pulses to play when [newCount] crosses one or more full multiples
 * of [dailyTarget] that [previousCount] had not reached yet. `null` when no crossing (including
 * decrements and no-ops). Pulse count equals completions reached (1× → 1, 2× → 2, …), capped.
 */
fun dailyGoalCompletionPulseCount(
    previousCount: Int,
    newCount: Int,
    dailyTarget: Int,
): Int? {
    if (dailyTarget <= 0) return null
    if (newCount <= previousCount) return null
    val prevCompletions = previousCount / dailyTarget
    val newCompletions = newCount / dailyTarget
    if (newCompletions <= prevCompletions) return null
    return minOf(newCompletions, DAILY_GOAL_HAPTIC_MAX_PULSES)
}

/** Merges several daily targets on the same counter (e.g. competition day goal + Rajab wird). */
fun dailyGoalCompletionPulseCountMerged(
    previousCount: Int,
    newCount: Int,
    dailyTargets: List<Int>,
): Int? = dailyTargets.mapNotNull { dailyGoalCompletionPulseCount(previousCount, newCount, it) }.maxOrNull()
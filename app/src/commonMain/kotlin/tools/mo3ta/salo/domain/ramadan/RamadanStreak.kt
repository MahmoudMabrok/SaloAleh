package tools.mo3ta.salo.domain.ramadan

/**
 * Updates a continuous streak when [todayQualifies] is true for Cairo [todayKey].
 * [lastActiveKey] is the previous active day key (`yyyy-MM-dd`); blank means none.
 */
data class RamadanStreakState(
    val current: Int,
    val longest: Int,
    val lastActiveKey: String?,
)

fun advanceRamadanStreak(
    state: RamadanStreakState,
    todayKey: String,
    yesterdayKey: String,
    todayQualifies: Boolean,
): RamadanStreakState {
    if (!todayQualifies) return state
    val extended = when (state.lastActiveKey) {
        todayKey -> state.current
        yesterdayKey -> state.current + 1
        null -> 1
        else -> 1
    }
  val longest = maxOf(state.longest, extended)
    return RamadanStreakState(
        current = extended,
        longest = longest,
        lastActiveKey = todayKey,
    )
}
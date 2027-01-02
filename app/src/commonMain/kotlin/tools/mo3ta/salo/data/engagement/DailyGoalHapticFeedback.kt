package tools.mo3ta.salo.data.engagement

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.notification.NotificationSettingsStore
import tools.mo3ta.salo.domain.dailyGoalCompletionPulseCount
import tools.mo3ta.salo.domain.dailyGoalCompletionPulseCountMerged
import tools.mo3ta.salo.domain.rajab.RAJAB_SALAWAT_DAILY_TARGET
import tools.mo3ta.salo.domain.rajab.isRajabPrepSeasonOn
import tools.mo3ta.salo.ui.performDailyGoalCompletionHaptic

/**
 * Fires the daily-goal completion vibration pattern when a counter crosses a full multiple of its
 * target. Respects the user setting; no-op when pulse count is unchanged or haptics are disabled.
 */
class DailyGoalHapticFeedback(
    private val settingsStore: NotificationSettingsStore,
    private val dailyGoalStore: DailyGoalStore,
) {

    fun onCountIncreased(previousCount: Int, newCount: Int, dailyTarget: Int) {
        val pulses = dailyGoalCompletionPulseCount(previousCount, newCount, dailyTarget) ?: return
        if (!settingsStore.dailyGoalCompletionHapticEnabled) return
        performDailyGoalCompletionHaptic(pulses)
    }

    /** Main salawat counter: competition daily target plus Rajab/Shaʿbān ١٠٠٠ صلاة during prep season. */
    fun onSalawatCountIncreased(previousCount: Int, newCount: Int, today: LocalDate) {
        val targets = buildList {
            add(dailyGoalStore.todayTarget(today))
            if (isRajabPrepSeasonOn(today)) add(RAJAB_SALAWAT_DAILY_TARGET)
        }
        val pulses = dailyGoalCompletionPulseCountMerged(previousCount, newCount, targets) ?: return
        if (!settingsStore.dailyGoalCompletionHapticEnabled) return
        performDailyGoalCompletionHaptic(pulses)
    }
}
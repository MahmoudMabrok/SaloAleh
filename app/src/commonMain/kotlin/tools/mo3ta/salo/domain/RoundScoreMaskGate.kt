package tools.mo3ta.salo.domain

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import tools.mo3ta.salo.data.time.NetworkTimeProvider
import tools.mo3ta.salo.data.time.isRoundScoreMaskActive

/**
 * Single source of truth for hiding **current Mohamed Lovers round** scores in the UI.
 *
 * Config: RTDB `mohamed_lovers/app_config/roundScoreMaskEnabled` (boolean, default true).
 * Window: last [tools.mo3ta.salo.data.time.ROUND_MASK_HOURS] before Friday 17:00 Cairo round close.
 */
class RoundScoreMaskGate(
    private val timeProvider: NetworkTimeProvider,
) {
    var configEnabled: Boolean = true
        private set

    fun setConfigEnabled(enabled: Boolean) {
        configEnabled = enabled
    }

    fun isActive(at: Instant? = null): Boolean {
        val window = timeProvider.getCompetitionWindow()
        val roundEnd = window.roundEnd ?: return false
        val now = at ?: window.networkNow ?: Clock.System.now()
        return isRoundScoreMaskActive(now, roundEnd, configEnabled)
    }
}

/** Whether another viewer's current-round score should be hidden (week total or within-round daily). */
fun maskCurrentRoundWeekScore(
    maskActive: Boolean,
    revealScore: Boolean,
): Boolean = maskActive && !revealScore

fun maskRoundCompetitionScore(
    maskActive: Boolean,
    period: GroupLeaderboardPeriod,
    revealScore: Boolean,
): Boolean = maskCurrentRoundWeekScore(
    maskActive && period.masksDuringRoundScoreHide(),
    revealScore,
)

/** Group aggregate total (هذا الأسبوع / اليوم) — hidden for every viewer when the gate is active. */
fun maskRoundCompetitionAggregateTotal(
    maskActive: Boolean,
    period: GroupLeaderboardPeriod,
): Boolean = maskActive && period.masksDuringRoundScoreHide()
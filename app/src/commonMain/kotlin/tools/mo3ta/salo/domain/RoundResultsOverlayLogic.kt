package tools.mo3ta.salo.domain

import kotlinx.datetime.Instant
import tools.mo3ta.salo.data.time.closedCompetitionRoundKey
import tools.mo3ta.salo.data.time.isWithinRoundResultsRecapWindow

/**
 * Decides when to show the round-results overlay from the Cairo clock and the published
 * round-results/latest.json round id. The active competition round is always clock-derived
 * elsewhere; this only gates the post-close recap.
 */
object RoundResultsOverlayLogic {

    fun closedRoundPendingDisplay(now: Instant, seenRound: String?): String? {
        val pending = closedCompetitionRoundKey(now) ?: return null
        if (!isWithinRoundResultsRecapWindow(now, pending)) return null
        val seen = seenRound?.takeIf { it.isNotBlank() }
        return pending.takeIf { seen == null || seen < pending }
    }

    fun shouldShowOverlay(now: Instant, seenRound: String?, latestRound: String?): Boolean {
        val pending = closedRoundPendingDisplay(now, seenRound) ?: return false
        return latestRound == pending
    }

    fun shouldPollForResults(now: Instant, seenRound: String?, latestRound: String?): Boolean {
        val pending = closedRoundPendingDisplay(now, seenRound) ?: return false
        if (latestRound == null) return true
        return latestRound < pending
    }
}
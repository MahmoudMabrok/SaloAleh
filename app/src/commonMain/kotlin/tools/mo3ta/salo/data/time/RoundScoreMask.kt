package tools.mo3ta.salo.data.time

import kotlinx.datetime.Instant
import kotlin.time.Duration.Companion.hours

/** Hours before {@link ROUND_BOUNDARY_HOUR} Friday Cairo close when other players' scores are hidden. */
const val ROUND_MASK_HOURS = 12

/**
 * True during the last [ROUND_MASK_HOURS] before [roundEnd] when [roundScoreMaskEnabled] is on.
 * Window is **[maskStart, roundEnd)** — exactly 05:00–16:59:59 Cairo on round-close Friday.
 */
fun isRoundScoreMaskActive(
    now: Instant,
    roundEnd: Instant,
    roundScoreMaskEnabled: Boolean = true,
): Boolean {
    if (!roundScoreMaskEnabled) return false
    val maskStart = roundEnd - ROUND_MASK_HOURS.hours
    return now >= maskStart && now < roundEnd
}
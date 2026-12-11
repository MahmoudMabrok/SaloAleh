package tools.mo3ta.salo.data.time

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import tools.mo3ta.salo.domain.MohamedLoversCompetitionWindow

// Friday round close, Africa/Cairo local time (DST handled by the zone).
// Keep in sync with ROUND_CLOSE_HOUR_CAIRO in deno-scheduler/main.ts and the scripts.
internal const val ROUND_BOUNDARY_HOUR = 17

/** How long after a round's Friday close the results recap overlay may appear. */
internal const val ROUND_RESULTS_RECAP_WINDOW_HOURS = 48

private val cairoZone = TimeZone.of("Africa/Cairo")

/** Cairo instant when the competition round identified by [roundKey] (its Friday date) closes. */
internal fun competitionRoundCloseInstant(roundKey: String): Instant {
    val date = LocalDate.parse(roundKey)
    return date.atTime(ROUND_BOUNDARY_HOUR, 0).toInstant(cairoZone)
}

internal fun isWithinRoundResultsRecapWindow(now: Instant, closedRoundKey: String): Boolean {
    val close = competitionRoundCloseInstant(closedRoundKey)
    val end = close.plus(ROUND_RESULTS_RECAP_WINDOW_HOURS, DateTimeUnit.HOUR, cairoZone)
    return now >= close && now < end
}

/** ISO date key (`YYYY-MM-DD`) of the Friday seven days before [roundKey]. */
internal fun priorCompetitionRoundKey(roundKey: String): String {
    val date = LocalDate.parse(roundKey)
    return date.plus(-7, DateTimeUnit.DAY).toString()
}

/** The most recently closed Mohamed Lovers round at [networkNow], derived only from the Cairo clock. */
internal fun closedCompetitionRoundKey(networkNow: Instant): String? {
    val roundKey = buildCompetitionWindow(networkNow).roundKey ?: return null
    return priorCompetitionRoundKey(roundKey)
}

internal fun buildCompetitionWindow(networkNow: Instant): MohamedLoversCompetitionWindow {
    val localNow = networkNow.toLocalDateTime(cairoZone)
    val roundEnd = nextRoundBoundary(localNow)
    return MohamedLoversCompetitionWindow(
        networkNow = networkNow,
        roundKey = roundEnd.toLocalDateTime(cairoZone).date.toString(),
        roundEnd = roundEnd,
        message = null,
    )
}

private fun nextRoundBoundary(now: LocalDateTime): Instant {
    // ordinal: MONDAY=0 … FRIDAY=4 … SUNDAY=6
    val daysUntilFriday = ((DayOfWeek.FRIDAY.ordinal - now.dayOfWeek.ordinal + 7) % 7).toLong()
    val candidate = now.date
        .plus(daysUntilFriday, DateTimeUnit.DAY)
        .atTime(ROUND_BOUNDARY_HOUR, 0)
        .toInstant(cairoZone)
    val nowInstant = now.toInstant(cairoZone)
    return if (nowInstant < candidate) candidate else candidate.plus(7, DateTimeUnit.DAY, cairoZone)
}

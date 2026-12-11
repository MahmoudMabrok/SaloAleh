package tools.mo3ta.salo.presentation

import kotlinx.datetime.Instant
import tools.mo3ta.salo.data.time.NetworkTimeProvider
import tools.mo3ta.salo.domain.MohamedLoversCompetitionWindow
import tools.mo3ta.salo.domain.RoundScoreMaskGate

/** Friday 2026-11-06 17:00 Cairo close = 15:00Z (winter). */
private val fixtureRoundEnd = Instant.parse("2026-11-06T15:00:00Z")

fun testRoundScoreMaskGate(maskWindowActive: Boolean): RoundScoreMaskGate {
    val now = if (maskWindowActive) {
        Instant.parse("2026-11-06T10:00:00Z")
    } else {
        Instant.parse("2026-11-05T20:00:00Z")
    }
    val time = object : NetworkTimeProvider {
        override fun prime() {}
        override fun getCompetitionWindow() = MohamedLoversCompetitionWindow(
            networkNow = now,
            roundEnd = fixtureRoundEnd,
            roundKey = "2026-11-06",
        )
    }
    return RoundScoreMaskGate(time)
}
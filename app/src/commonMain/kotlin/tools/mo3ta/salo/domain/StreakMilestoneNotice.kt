package tools.mo3ta.salo.domain

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * A broadcast that the Ahl Adhikr job sends when one or more streaks land on
 * exactly 7, 30, or 90 days. The names travel in the FCM data payload; tapping
 * the notification opens [tools.mo3ta.salo.ui.AhlAdhikrMilestoneDialog].
 */
data class StreakMilestoneNotice(
    val days: Int,
    val names: List<String>,
    val omitted: Int = 0,
)

private val milestoneJson = Json { ignoreUnknownKeys = true }

/**
 * Reads the FCM data fields. Returns null unless the type matches and the day
 * count is exactly 7, 30, or 90 with at least one name — anything else must
 * not open the milestone dialog (8, 60, a blank list, a different push).
 *
 * [namesJson] is a JSON array of strings, the same shape the script writes.
 */
fun parseStreakMilestoneNotice(
    type: String?,
    milestoneDays: String?,
    namesJson: String?,
    namesOmitted: String? = null,
): StreakMilestoneNotice? {
    if (type != STREAK_MILESTONE_NOTIFICATION_TYPE) return null
    val days = milestoneDays?.toIntOrNull() ?: return null
    if (days !in STREAK_MILESTONE_DAYS) return null
    if (namesJson.isNullOrBlank()) return null
    val names = try {
        milestoneJson.decodeFromString<List<String>>(namesJson)
    } catch (_: SerializationException) {
        return null
    } catch (_: IllegalArgumentException) {
        return null
    }.map { it.trim() }.filter { it.isNotEmpty() }
    if (names.isEmpty()) return null
    val omitted = namesOmitted?.toIntOrNull()?.coerceAtLeast(0) ?: 0
    return StreakMilestoneNotice(days, names, omitted)
}

const val STREAK_MILESTONE_NOTIFICATION_TYPE = "ahl_adhikr_streak_milestone"

val STREAK_MILESTONE_DAYS = setOf(7, 30, 90)

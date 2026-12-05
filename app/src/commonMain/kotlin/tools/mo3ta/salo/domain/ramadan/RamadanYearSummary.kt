package tools.mo3ta.salo.domain.ramadan

import kotlinx.serialization.Serializable

@Serializable
data class RamadanYearSummary(
    val hijriYear: Int,
    val completedProgramDays: Int,
    val khatmaDone: Boolean,
    val pagesRead: Int,
    val longestStreak: Int,
    val charityDays: Int,
    val salawatMonth: Long,
    val archivedAtEpochDay: Long,
    val ramadanLength: Int = 30,
    val averageDailyScore: Double? = null,
)
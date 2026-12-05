package tools.mo3ta.salo.presentation.ramadan

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.ramadan.RamadanCoreDeed
import tools.mo3ta.salo.domain.ramadan.RamadanSectionPhase
import tools.mo3ta.salo.domain.ramadan.RamadanWindow

data class RamadanDayScores(
    val dayIndex: Int,
    val score: Int?,
)

data class RamadanKhatmaSnapshot(
    val hasGoal: Boolean,
    val dailyTarget: Int,
    val todayProgress: Int,
    val wirdDone: Boolean,
    val percentOfRamadan: Int,
    val pagesReadTotal: Int,
    val ramadanPagesTarget: Int,
    val juzLabel: String,
    val surahLabel: String,
)

data class RamadanTodayUi(
    val sectionPhase: RamadanSectionPhase,
    val window: RamadanWindow?,
    val heroDateLine: String,
    val today: LocalDate,
    val dayKey: String,
    val coreMask: Int,
    val extraMask: Int,
    val score: Int,
    val streak: Int,
    val showStartDayPrompt: Boolean,
    val khatma: RamadanKhatmaSnapshot,
)

data class RamadanCalendarUi(
    val window: RamadanWindow,
    val hijriYear: Int,
    val completedDays: Int,
    val todayIndex: Int?,
    val scores: List<RamadanDayScores>,
    val streak: Int,
    val longestStreak: Int,
    val averageScore: Double,
    val khatmaPercent: Int,
    val khatmaPages: Int,
    val khatmaTargetPages: Int,
)

data class RamadanRemindersUi(
    val masterEnabled: Boolean,
    val items: List<RamadanReminderRowUi>,
)

data class RamadanReminderRowUi(
    val id: String,
    val titleKey: String,
    val subtitleKey: String,
    val enabled: Boolean,
    val hour: Int,
    val minute: Int,
)

data class RamadanEidUi(
    val hijriYear: Int,
    val completedDays: Int,
    val khatmaDone: Boolean,
    val pagesRead: Int,
    val longestStreak: Int,
    val charityDays: Int,
    val salawatMonth: Long,
)

data class RamadanSettingsUi(
    val offsetDays: Int,
    val explicitStart: LocalDate?,
    val officialStart: LocalDate?,
    val adjustedStart: LocalDate?,
    val debugOverrideOrdinal: Int,
)

fun Int.coreDeedDone(deed: RamadanCoreDeed): Boolean = this and deed.bit != 0
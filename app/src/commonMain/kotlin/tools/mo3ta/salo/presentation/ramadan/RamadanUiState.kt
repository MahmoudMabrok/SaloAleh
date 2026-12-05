package tools.mo3ta.salo.presentation.ramadan

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.ramadan.RamadanCoreDeed
import tools.mo3ta.salo.domain.ramadan.RamadanDailyPrayerTimes
import tools.mo3ta.salo.domain.ramadan.RamadanSectionPhase
import tools.mo3ta.salo.domain.ramadan.RamadanWindow
import tools.mo3ta.salo.domain.ramadan.RamadanYearSummary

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

data class RamadanAdhkarProgress(
    val dhikrToday: Int,
    val dhikrGoal: Int,
    val baqiyatCycles: Int,
    val baqiyatGoal: Int,
    val istighfarToday: Int,
    val istighfarGoal: Int,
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
    val lastTenActive: Boolean = false,
    val showZakatFitrDeed: Boolean = false,
    val prayerTimes: RamadanDailyPrayerTimes? = null,
    val prayerCityName: String = "",
    val communityEnabled: Boolean = false,
    val communityOptIn: Boolean = false,
    val communityCount: Int? = null,
    val adhkarProgress: RamadanAdhkarProgress? = null,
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
    val prayerCityId: String,
    val prayerCityName: String,
    val suhoorLeadMinutes: Int,
    val prayerTimes: RamadanDailyPrayerTimes?,
    val usesPrayerTimes: Boolean,
)

data class RamadanReminderRowUi(
    val id: String,
    val titleKey: String,
    val subtitleKey: String,
    val enabled: Boolean,
    val hour: Int,
    val minute: Int,
    val scheduledHour: Int?,
    val scheduledMinute: Int?,
    val prayerLinked: Boolean,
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
    val prayerCityId: String,
    val suhoorLeadMinutes: Int,
    val communityOptIn: Boolean,
    val communityCounterEnabled: Boolean,
    val remoteManualWindow: Boolean,
)

data class RamadanHistoryUi(
    val entries: List<RamadanYearSummary>,
)

data class RamadanTeaserUi(
    val daysUntil: Int,
)

fun Int.coreDeedDone(deed: RamadanCoreDeed): Boolean = this and deed.bit != 0
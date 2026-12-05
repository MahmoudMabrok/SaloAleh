package tools.mo3ta.salo.notification

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.ramadan.RamadanDiaryStore
import tools.mo3ta.salo.data.ramadan.RamadanReminderType
import tools.mo3ta.salo.domain.ramadan.RamadanDailyPrayerTimes
import tools.mo3ta.salo.domain.ramadan.RamadanSectionPhase
import tools.mo3ta.salo.domain.ramadan.computeRamadanPrayerTimes
import tools.mo3ta.salo.domain.ramadan.plannedRamadanReminderTime
import tools.mo3ta.salo.domain.ramadan.ramadanCityById

data class RamadanReminderFireTime(
    val hour: Int,
    val minute: Int,
)

fun resolveRamadanReminderSchedule(
    store: RamadanDiaryStore,
    phase: RamadanSectionPhase,
    diaryDate: LocalDate,
    monthLength: Int?,
): Map<RamadanReminderType, RamadanReminderFireTime?> {
    val city = ramadanCityById(store.prayerCityId())
    val prayerTimes = runCatching { computeRamadanPrayerTimes(city, diaryDate) }.getOrNull()
    val dayOfRamadan = when (phase) {
        is RamadanSectionPhase.Ramadan -> phase.dayOfMonth
        else -> null
    }
  return RamadanReminderType.entries.associateWith { type ->
        if (phase !is RamadanSectionPhase.Ramadan && type != RamadanReminderType.ZakatFitr) {
            return@associateWith null
        }
        val planned = plannedRamadanReminderTime(
            type = type,
            prayerTimes = prayerTimes,
            suhoorLeadMinutes = store.suhoorLeadMinutes(),
            manualHour = store.reminderHour(type),
            manualMinute = store.reminderMinute(type),
            dayOfRamadan = dayOfRamadan,
            monthLength = monthLength,
        )
        planned?.let { RamadanReminderFireTime(it.hour, it.minute) }
    }
}
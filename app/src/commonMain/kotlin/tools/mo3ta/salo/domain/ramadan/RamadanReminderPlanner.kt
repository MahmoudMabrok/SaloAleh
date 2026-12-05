package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalTime
import tools.mo3ta.salo.data.ramadan.RamadanReminderType
import tools.mo3ta.salo.domain.ramadan.RamadanSuhoorLeadMinutes.Companion.fromStored

/**
 * Resolves the Cairo-local clock time for a reminder.
 * When [prayerTimes] is present, prayer-linked types ignore manual hour/minute.
 */
fun plannedRamadanReminderTime(
    type: RamadanReminderType,
    prayerTimes: RamadanDailyPrayerTimes?,
    suhoorLeadMinutes: Int,
    manualHour: Int,
    manualMinute: Int,
    dayOfRamadan: Int?,
    monthLength: Int?,
): LocalTime? {
    if (type == RamadanReminderType.ZakatFitr) {
        val day = dayOfRamadan ?: return null
        val len = monthLength ?: return null
        if (!isRamadanZakatFitrWindow(day, len)) return null
        return LocalTime(manualHour.coerceIn(0, 23), manualMinute.coerceIn(0, 59))
    }
    val times = prayerTimes
    if (times != null) {
        return when (type) {
            RamadanReminderType.Suhoor ->
                times.suhoor(fromStored(suhoorLeadMinutes).minutes)
            RamadanReminderType.Iftar -> times.maghrib
            RamadanReminderType.MorningAdhkar -> times.morningAdhkar()
            RamadanReminderType.EveningAdhkar -> times.eveningAdhkar()
            RamadanReminderType.Taraweeh -> times.taraweeh()
            RamadanReminderType.LastTen -> {
                val day = dayOfRamadan
                val len = monthLength
                if (day == null || len == null || !isRamadanLastTenDay(day, len)) return null
                if (isRamadanOddLastTenNight(day, len)) {
                    LocalTime(21, 0)
                } else {
                    LocalTime(manualHour.coerceIn(0, 23), manualMinute.coerceIn(0, 59))
                }
            }
            RamadanReminderType.ZakatFitr -> error("handled above")
        }
    }
    if (type == RamadanReminderType.LastTen) {
        val day = dayOfRamadan ?: return null
        val len = monthLength ?: return null
        if (!isRamadanLastTenDay(day, len)) return null
    }
    return LocalTime(manualHour.coerceIn(0, 23), manualMinute.coerceIn(0, 59))
}

fun plannedRamadanReminderUsesPrayerTimes(type: RamadanReminderType, prayerTimes: RamadanDailyPrayerTimes?): Boolean =
    prayerTimes != null && type in setOf(
        RamadanReminderType.Suhoor,
        RamadanReminderType.Iftar,
        RamadanReminderType.MorningAdhkar,
        RamadanReminderType.EveningAdhkar,
        RamadanReminderType.Taraweeh,
    )
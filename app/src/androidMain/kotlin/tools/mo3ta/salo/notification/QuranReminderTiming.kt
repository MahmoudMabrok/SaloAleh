package tools.mo3ta.salo.notification

import tools.mo3ta.salo.domain.QURAN_ABANDONMENT_DEFAULT_HOUR
import tools.mo3ta.salo.domain.QURAN_ABANDONMENT_DEFAULT_MINUTE
import tools.mo3ta.salo.domain.QURAN_ABANDONMENT_QUIET_END_HOUR
import tools.mo3ta.salo.domain.QURAN_ABANDONMENT_QUIET_START_HOUR
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

private val cairo = ZoneId.of("Africa/Cairo")
private val defaultTime = LocalTime.of(QURAN_ABANDONMENT_DEFAULT_HOUR, QURAN_ABANDONMENT_DEFAULT_MINUTE)
private val quietEnd = LocalTime.of(QURAN_ABANDONMENT_QUIET_END_HOUR, 0)
private val quietStart = LocalTime.of(QURAN_ABANDONMENT_QUIET_START_HOUR, 0)

internal data class QuranReminderWindow(val start: ZonedDateTime, val end: ZonedDateTime) {
    operator fun contains(time: ZonedDateTime): Boolean =
        !time.isBefore(start) && time.isBefore(end)
}

internal fun quranReminderWindow(date: LocalDate, zone: ZoneId, wirdCairo: LocalTime?): QuranReminderWindow? {
    val preferred = if (wirdCairo == null) {
        defaultTime
    } else {
        // Find the Cairo occurrence that actually falls on this device-local date.
        val cairoDate = date.atTime(LocalTime.NOON).atZone(zone).withZoneSameInstant(cairo).toLocalDate()
        (-1L..1L).asSequence()
            .map { cairoDate.plusDays(it).atTime(wirdCairo).atZone(cairo).withZoneSameInstant(zone) }
            .firstOrNull { it.toLocalDate() == date }
            ?.toLocalTime() ?: return null
    }
    if (!preferred.isBefore(quietStart)) return null
    return QuranReminderWindow(date.atTime(maxOf(preferred, quietEnd)).atZone(zone), date.atTime(quietStart).atZone(zone))
}

internal fun nextQuranReminderCheck(
    now: ZonedDateTime,
    wirdCairo: LocalTime?,
    skipToday: Boolean = false,
    eligibleFrom: Instant = now.toInstant(),
): ZonedDateTime {
    val futureEligibility = eligibleFrom.isAfter(now.toInstant())
    val earliest = if (futureEligibility) eligibleFrom.atZone(now.zone) else now
    val firstDay = if (skipToday && !futureEligibility) earliest.toLocalDate().plusDays(1) else earliest.toLocalDate()
    for (offset in 0L..2L) {
        val window = quranReminderWindow(firstDay.plusDays(offset), now.zone, wirdCairo) ?: continue
        if (earliest.isBefore(window.start)) return window.start
        if (earliest in window) return earliest
    }
    // If the configured wird falls in evening quiet hours, recheck without posting early.
    return maxOf(firstDay, now.toLocalDate().plusDays(1)).atTime(defaultTime).atZone(now.zone)
}

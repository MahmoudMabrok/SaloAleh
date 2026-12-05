package tools.mo3ta.salo.domain.ramadan

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.data.DateComponents
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class RamadanDailyPrayerTimes(
    val date: LocalDate,
    val fajr: LocalTime,
    val sunrise: LocalTime,
    val dhuhr: LocalTime,
    val asr: LocalTime,
    val maghrib: LocalTime,
    val isha: LocalTime,
) {
    fun suhoor(leadMinutes: Int): LocalTime = fajr.minusMinutes(leadMinutes.coerceAtLeast(0))

    fun morningAdhkar(): LocalTime = sunrise.plusMinutes(60)

    fun eveningAdhkar(): LocalTime = maghrib.minusMinutes(60)

    fun taraweeh(offsetMinutes: Int = 20): LocalTime = isha.plusMinutes(offsetMinutes.coerceAtLeast(0))
}

private val cairoZone = TimeZone.of("Africa/Cairo")

private val egyptianParams = CalculationMethod.EGYPTIAN.parameters

fun computeRamadanPrayerTimes(city: RamadanPrayerCity, date: LocalDate): RamadanDailyPrayerTimes {
    val coords = Coordinates(city.latitude, city.longitude)
    val components = DateComponents(date.year, date.monthNumber, date.dayOfMonth)
    val times = PrayerTimes(coords, components, egyptianParams)
    return RamadanDailyPrayerTimes(
        date = date,
        fajr = instantToCairoLocalTime(times.fajr),
        sunrise = instantToCairoLocalTime(times.sunrise),
        dhuhr = instantToCairoLocalTime(times.dhuhr),
        asr = instantToCairoLocalTime(times.asr),
        maghrib = instantToCairoLocalTime(times.maghrib),
        isha = instantToCairoLocalTime(times.isha),
    )
}

private fun instantToCairoLocalTime(instant: Instant): LocalTime {
    val ldt = instant.toLocalDateTime(cairoZone)
    return LocalTime(ldt.hour, ldt.minute)
}

private fun LocalTime.minusMinutes(minutes: Int): LocalTime {
    var total = hour * 60 + minute - minutes
    total = ((total % (24 * 60)) + 24 * 60) % (24 * 60)
    return LocalTime(total / 60, total % 60)
}

private fun LocalTime.plusMinutes(minutes: Int): LocalTime {
    val total = (hour * 60 + minute + minutes) % (24 * 60)
    return LocalTime(total / 60, total % 60)
}

fun formatPrayerClock(time: LocalTime): String {
    val h = time.hour
    val m = time.minute
    return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
}
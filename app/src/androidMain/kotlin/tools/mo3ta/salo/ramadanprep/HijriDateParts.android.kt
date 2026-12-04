package tools.mo3ta.salo.ramadanprep

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

actual fun todayHijriDate(): HijriDateParts {
    val hijrah = HijrahDate.from(LocalDate.now())
    return HijriDateParts(
        month = hijrah.get(ChronoField.MONTH_OF_YEAR),
        day = hijrah.get(ChronoField.DAY_OF_MONTH),
    )
}
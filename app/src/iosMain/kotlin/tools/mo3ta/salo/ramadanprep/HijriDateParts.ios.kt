package tools.mo3ta.salo.ramadanprep

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierIslamicUmmAlQura
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSDate

@OptIn(ExperimentalForeignApi::class)
actual fun todayHijriDate(): HijriDateParts {
    val calendar = NSCalendar.calendarWithIdentifier(NSCalendarIdentifierIslamicUmmAlQura)
        ?: NSCalendar.currentCalendar
    val components = calendar.components(
        NSCalendarUnitMonth or NSCalendarUnitDay,
        fromDate = NSDate(),
    )
    return HijriDateParts(
        month = components.month.toInt(),
        day = components.day.toInt(),
    )
}
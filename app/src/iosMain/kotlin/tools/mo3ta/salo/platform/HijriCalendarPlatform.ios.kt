package tools.mo3ta.salo.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.datetime.LocalDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSCalendarIdentifierIslamicUmmAlQura
import platform.Foundation.NSDateComponents
import platform.Foundation.NSTimeZone
import platform.Foundation.dateFromComponents
import platform.Foundation.timeZoneWithName
import tools.mo3ta.salo.domain.ramadan.HijriParts

@OptIn(ExperimentalForeignApi::class)
actual object HijriCalendarPlatform {
    private val cairo get() = NSTimeZone.timeZoneWithName("Africa/Cairo")!!

    private fun islamicCalendar(): NSCalendar =
        NSCalendar.calendarWithIdentifier(NSCalendarIdentifierIslamicUmmAlQura)!!.apply {
            timeZone = cairo
        }

    private fun gregorianCalendar(): NSCalendar =
        NSCalendar.calendarWithIdentifier(NSCalendarIdentifierGregorian)!!.apply {
            timeZone = cairo
        }

    actual fun gregorianToHijri(date: LocalDate): HijriParts {
        val g = NSDateComponents().apply {
            calendar = gregorianCalendar()
            year = date.year.toLong()
            month = date.monthNumber.toLong()
            day = date.dayOfMonth.toLong()
        }
        val d = gregorianCalendar().dateFromComponents(g)!!
        val h = islamicCalendar().components(
            NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay,
            fromDate = d,
        )
        return HijriParts(h.year.toInt(), h.month.toInt(), h.day.toInt())
    }

    actual fun hijriToGregorian(parts: HijriParts): LocalDate {
        val h = NSDateComponents().apply {
            calendar = islamicCalendar()
            year = parts.year.toLong()
            month = parts.month.toLong()
            day = parts.day.toLong()
        }
        val d = islamicCalendar().dateFromComponents(h)!!
        val g = gregorianCalendar().components(
            NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay,
            fromDate = d,
        )
        return LocalDate(g.year.toInt(), g.month.toInt(), g.day.toInt())
    }

    actual fun daysInHijriMonth(year: Int, month: Int): Int {
        val h = NSDateComponents().apply {
            calendar = islamicCalendar()
            this.year = year.toLong()
            this.month = month.toLong()
            day = 1
        }
        val d = islamicCalendar().dateFromComponents(h)!!
        return islamicCalendar().rangeOfUnit(NSCalendarUnitDay, inUnit = NSCalendarUnitMonth, forDate = d)!!.length.toInt()
    }
}
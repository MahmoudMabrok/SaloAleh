package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.platform.HijriCalendarPlatform

private val HIJRI_MONTH_AR = mapOf(
    1 to "محرم",
    2 to "صفر",
    3 to "ربيع الأول",
    4 to "ربيع الآخر",
    5 to "جمادى الأولى",
    6 to "جمادى الآخرة",
    7 to "رجب",
    8 to "شعبان",
    9 to "رمضان",
    10 to "شوال",
    11 to "ذو القعدة",
    12 to "ذو الحجة",
)

private val GREG_MONTH_AR = mapOf(
    1 to "يناير",
    2 to "فبراير",
    3 to "مارس",
    4 to "أبريل",
    5 to "مايو",
    6 to "يونيو",
    7 to "يوليو",
    8 to "أغسطس",
    9 to "سبتمبر",
    10 to "أكتوبر",
    11 to "نوفمبر",
    12 to "ديسمبر",
)

private val WEEKDAY_AR = mapOf(
    DayOfWeek.SUNDAY to "الأحد",
    DayOfWeek.MONDAY to "الاثنين",
    DayOfWeek.TUESDAY to "الثلاثاء",
    DayOfWeek.WEDNESDAY to "الأربعاء",
    DayOfWeek.THURSDAY to "الخميس",
    DayOfWeek.FRIDAY to "الجمعة",
    DayOfWeek.SATURDAY to "السبت",
)

fun hijriWeekdayLabelArabic(today: LocalDate): String =
    WEEKDAY_AR[today.dayOfWeek].orEmpty()

fun hijriMonthNameArabic(month: Int): String = HIJRI_MONTH_AR[month].orEmpty()

/** e.g. «شهر رجب» for sadaqa month labels. */
fun formatHijriMonthLabelArabic(month: Int): String {
    val name = hijriMonthNameArabic(month)
    return if (name.isBlank()) "" else "شهر $name"
}

fun formatGregorianDateLine(date: LocalDate): String {
    val gregMonth = GREG_MONTH_AR[date.monthNumber].orEmpty()
    return buildString {
        append(date.dayOfMonth.toArabicDigits())
        append(' ')
        append(gregMonth)
        append(' ')
        append(date.year.toArabicDigits())
    }
}

/** e.g. «١ شعبان ١٤٤٨ هـ» for the locked Shaʿbān section. */
fun formatFirstShabanHijriLine(hijriYear: Int): String {
    val month = HIJRI_MONTH_AR[8].orEmpty()
    return buildString {
        append(1.toArabicDigits())
        append(' ')
        append(month)
        append(' ')
        append(hijriYear.toArabicDigits())
        append(" هـ")
    }
}

fun formatRajabWirdDateLine(today: LocalDate): String {
    val hijri = HijriCalendarPlatform.gregorianToHijri(today)
    val weekday = WEEKDAY_AR[today.dayOfWeek].orEmpty()
    val hijriMonth = HIJRI_MONTH_AR[hijri.month].orEmpty()
    val gregMonth = GREG_MONTH_AR[today.monthNumber].orEmpty()
    val hijriLine = buildString {
        append(weekday)
        append(' ')
        append(hijri.day.toArabicDigits())
        append(' ')
        append(hijriMonth)
        append(' ')
        append(hijri.year.toArabicDigits())
        append(" هـ")
    }
    val gregLine = buildString {
        append(today.dayOfMonth.toArabicDigits())
        append(' ')
        append(gregMonth)
        append(' ')
        append(today.year.toArabicDigits())
    }
    return "$hijriLine\n$gregLine"
}

fun Int.toArabicDigits(): String {
    val western = toString()
    return buildString(western.length) {
        for (ch in western) {
            append(
                when (ch) {
                    '0' -> '٠'
                    '1' -> '١'
                    '2' -> '٢'
                    '3' -> '٣'
                    '4' -> '٤'
                    '5' -> '٥'
                    '6' -> '٦'
                    '7' -> '٧'
                    '8' -> '٨'
                    '9' -> '٩'
                    else -> ch
                },
            )
        }
    }
}
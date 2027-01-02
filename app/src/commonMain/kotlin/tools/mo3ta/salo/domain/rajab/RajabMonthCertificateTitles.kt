package tools.mo3ta.salo.domain.rajab

import tools.mo3ta.salo.domain.ramadan.HijriParts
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

fun formatRajabMonthCertificateTitle(hijriYear: Int, hijriMonth: Int): String {
    val monthName = HIJRI_MONTH_AR[hijriMonth].orEmpty()
    return buildString {
        append("شهادة شهر ")
        append(monthName)
        append(' ')
        append(hijriYear.toArabicDigits())
        append(" هـ")
    }
}

fun formatRajabMonthCertificateMonthName(hijriYear: Int, hijriMonth: Int): String {
    val monthName = HIJRI_MONTH_AR[hijriMonth].orEmpty()
    return buildString {
        append(monthName)
        append(' ')
        append(hijriYear.toArabicDigits())
        append("هـ")
    }
}

/** Short Hijri month name for locked-certificate toast copy («تُفتح في آخر رجب»). */
fun rajabPrepMonthCertificateLockHintMonthName(prepMonth: RajabPrepMonth): String =
    when (prepMonth) {
        RajabPrepMonth.Rajab -> "رجب"
        RajabPrepMonth.Shaban -> "شعبان"
    }

fun formatRajabMonthGregorianRangeLine(hijriYear: Int, hijriMonth: Int): String {
    val first = HijriCalendarPlatform.hijriToGregorian(HijriParts(hijriYear, hijriMonth, 1))
    val days = HijriCalendarPlatform.daysInHijriMonth(hijriYear, hijriMonth)
    val last = HijriCalendarPlatform.hijriToGregorian(HijriParts(hijriYear, hijriMonth, days))
    return buildString {
        append("من ")
        append(formatGregorianDateLine(first))
        append(" إلى ")
        append(formatGregorianDateLine(last))
    }
}
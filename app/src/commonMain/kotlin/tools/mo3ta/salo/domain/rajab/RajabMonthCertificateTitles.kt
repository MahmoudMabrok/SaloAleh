package tools.mo3ta.salo.domain.rajab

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
        append("هـ")
    }
}

fun formatRajabMonthSadaqaTotalLine(amount: Long): String =
    "إجمالي الصدقة الشهري: ${amount.toString().toArabicDigits()}"
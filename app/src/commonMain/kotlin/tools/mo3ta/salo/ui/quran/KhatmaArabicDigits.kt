package tools.mo3ta.salo.ui.quran

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.ui.toArabicIndicDigits

/** Goal/finish date as dd/mm/yyyy with Arabic-Indic digits, LTR-isolated for RTL UI. */
internal fun LocalDate.toKhatmaGoalDateLabel(): String {
    val western = buildString {
        append(dayOfMonth.toString().padStart(2, '0'))
        append('/')
        append(monthNumber.toString().padStart(2, '0'))
        append('/')
        append(year.toString().padStart(4, '0'))
    }
    val indic = western.map { ch ->
        if (ch.isDigit()) westernDigitToArabicIndic(ch) else ch
    }.joinToString("")
    return "$LRI$indic$PDI"
}

private const val LRI = '\u2066'
private const val PDI = '\u2069'

/** Numeric fields: accept Western or Arabic-Indic, store Western digits. */
internal fun String.filterKhatmaNumericInput(maxLength: Int = 3): String =
    mapNotNull { ch ->
        when (ch) {
            in '0'..'9' -> ch
            in '٠'..'٩' -> ('0'.code + (ch.code - '٠'.code)).toChar()
            else -> null
        }
    }.joinToString("").take(maxLength)

internal fun String.toKhatmaNumericDisplay(): String =
    map { ch ->
        if (ch.isDigit()) westernDigitToArabicIndic(ch) else ch
    }.joinToString("")

internal fun formatKhatmaPagesSummary(pagesPerDay: Int, inclusiveDays: Int): Pair<String, String> =
    pagesPerDay.toArabicIndicDigits() to inclusiveDays.toArabicIndicDigits()

private fun westernDigitToArabicIndic(ch: Char): Char =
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
    }
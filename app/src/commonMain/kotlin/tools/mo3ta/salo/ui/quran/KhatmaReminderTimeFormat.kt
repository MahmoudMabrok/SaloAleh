package tools.mo3ta.salo.ui.quran

/** 12-hour Arabic label with Arabic-Indic digits, e.g. 20:00 → «٨:٠٠ م». */
internal fun formatKhatmaReminderTime(hour: Int, minute: Int): String {
    val h24 = hour.coerceIn(0, 23)
    val m = minute.coerceIn(0, 59)
    val isPm = h24 >= 12
    val h12 = when (val mod = h24 % 12) {
        0 -> 12
        else -> mod
    }
    val suffix = if (isPm) "م" else "ص"
    return "${h12.toArabicIndic()}${":".toArabicIndic()}${m.toArabicIndicPadded()} $suffix"
}

private fun Int.toArabicIndic(): String =
    toString().map { ch -> westernDigitToArabicIndic(ch) }.joinToString("")

private fun Int.toArabicIndicPadded(): String =
    toString().padStart(2, '0').map { ch -> westernDigitToArabicIndic(ch) }.joinToString("")

private fun String.toArabicIndic(): String =
    map { ch -> westernDigitToArabicIndic(ch) }.joinToString("")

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
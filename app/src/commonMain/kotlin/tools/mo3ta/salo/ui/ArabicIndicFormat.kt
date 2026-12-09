package tools.mo3ta.salo.ui

/** Western digits → Arabic-Indic (٠–٩), matching competition UI copy. */
internal fun Int.toArabicIndicDigits(): String =
    toString().map { westernDigitToArabicIndic(it) }.joinToString("")

internal fun String.toArabicIndicDigits(): String =
    map { ch -> if (ch in '0'..'9') westernDigitToArabicIndic(ch) else ch }.joinToString("")

internal fun formatLongArabicIndicGrouped(value: Long): String {
    if (value < 1000L) return value.toString().toArabicIndicDigits()
    val western = value.toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
    return western.map { ch ->
        when {
            ch == ',' -> '٬'
            ch.isDigit() -> westernDigitToArabicIndic(ch)
            else -> ch
        }
    }.joinToString("")
}

internal fun formatScoreArabicIndic(score: Int): String =
    formatLongArabicIndicGrouped(score.coerceAtLeast(0).toLong())

/** Western digits for display fonts (٠ is illegible at large sizes in the display face). */
internal fun formatDisplayScoreGrouped(value: Long): String {
    if (value < 1000L) return value.coerceAtLeast(0).toString()
    return value.toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
}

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
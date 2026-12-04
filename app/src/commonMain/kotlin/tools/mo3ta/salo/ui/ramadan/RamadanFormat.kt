package tools.mo3ta.salo.ui.ramadan

private val easternDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

fun formatRamadanNumber(value: Int): String = value.toString().map { ch ->
    if (ch in '0'..'9') easternDigits[ch - '0'] else ch
}.joinToString("")

fun formatRamadanDecimal(value: Double): String =
    formatRamadanNumber(value.toInt()) + "٫" +
        ((value - value.toInt()) * 10).toInt().let { formatRamadanNumber(it) }

/** Converts any ASCII digits in formatted resource strings to Eastern Arabic numerals. */
fun easternizeWesternDigitsIn(text: String): String = text.map { ch ->
    if (ch in '0'..'9') easternDigits[ch - '0'] else ch
}.joinToString("")

fun formatRamadanStatOrDash(value: Double, hasData: Boolean): String =
    if (!hasData) "—" else formatRamadanDecimal(value)

fun formatRamadanStatOrDashInt(value: Int, hasData: Boolean): String =
    if (!hasData) "—" else formatRamadanNumber(value)
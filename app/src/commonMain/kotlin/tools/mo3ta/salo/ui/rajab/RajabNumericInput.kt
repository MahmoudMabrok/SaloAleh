package tools.mo3ta.salo.ui.rajab

import tools.mo3ta.salo.ui.formatLongArabicIndicGrouped

/** Accept Western or Arabic-Indic digits; store Western digits only. */
fun filterRajabNumericInput(raw: String, maxLength: Int = 12): String =
    buildString {
        for (ch in raw) {
            when (ch) {
                in '0'..'9' -> append(ch)
                in '٠'..'٩' -> append(('0'.code + (ch.code - '٠'.code)).toChar())
            }
            if (length >= maxLength) break
        }
    }

fun formatRajabAmountLabel(amount: Long): String = formatLongArabicIndicGrouped(amount.coerceAtLeast(0))
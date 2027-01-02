package tools.mo3ta.salo.ui.quran

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.mushaf_page_credit_letters_with_today
import tools.mo3ta.salo.ui.formatLongArabicIndicGrouped
import tools.mo3ta.salo.ui.toArabicIndicDigits

internal fun mushafHarfCountPhrase(count: Int): String {
    val n = count.coerceAtLeast(0)
    val digits = if (n >= 1000) formatLongArabicIndicGrouped(n.toLong()) else n.toArabicIndicDigits()
    return when {
        n == 1 -> "$digits حرف واحد"
        n == 2 -> "$digits حرفان"
        n in 3..10 -> "$digits أحرف"
        else -> "$digits حرفًا"
    }
}

@Composable
internal fun mushafPageLettersChipText(pageLetters: Int, todayLetters: Int): String {
    val pagePhrase = mushafHarfCountPhrase(pageLetters)
    val todayDigits = formatLongArabicIndicGrouped(todayLetters.toLong())
    return stringResource(Res.string.mushaf_page_credit_letters_with_today, pagePhrase, todayDigits)
}
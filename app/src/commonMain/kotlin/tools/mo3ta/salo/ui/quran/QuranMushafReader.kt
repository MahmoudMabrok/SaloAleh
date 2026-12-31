package tools.mo3ta.salo.ui.quran

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tools.mo3ta.salo.domain.MushafPageCreditFeedback

/** True where [QuranMushafReader] can show the Mushaf Imad reader. Android only. */
expect val mushafReaderAvailable: Boolean

/**
 * Full-screen Mushaf opened from the Quran challenge.
 * [initialPage] is null to restore the library's last page.
 * [onPageQualified] fires for a page that stayed rendered longer than
 * [tools.mo3ta.salo.data.quran.PageDwellCounter.MIN_VISIBLE_MS] and has not already been counted.
 */
@Composable
expect fun QuranMushafReader(
    initialPage: Int?,
    alreadyCounted: Set<Int>,
    onPageQualified: (Int) -> MushafPageCreditFeedback?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    /** When false, the reader does not persist the last-opened page (khatma resume stays put). */
    persistLastPage: Boolean = true,
    /** When true, full-screen (not dialog) with status/navigation bar insets — Quran khatma flow. */
    fullScreen: Boolean = false,
)

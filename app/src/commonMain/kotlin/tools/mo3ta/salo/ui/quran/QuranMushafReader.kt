package tools.mo3ta.salo.ui.quran

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** True where [QuranMushafReader] can show the Mushaf Imad reader. Android only. */
expect val mushafReaderAvailable: Boolean

/** Bottom actions on the khatma mushaf reader (log pages, continue from last). */
data class MushafKhatmaBarActions(
    val lastPage: Int?,
    val onContinueLast: () -> Unit,
    val onLogPages: () -> Unit,
)

/**
 * Full-screen Mushaf opened from the Quran challenge.
 * [initialPage] is null to restore the library's last page.
 * [onPageQualified] fires for a page that stayed rendered for more than 15 seconds
 * and has not already been counted.
 */
@Composable
expect fun QuranMushafReader(
    initialPage: Int?,
    alreadyCounted: Set<Int>,
    onPageQualified: (Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    /** When false, the reader does not persist the last-opened page (khatma resume stays put). */
    persistLastPage: Boolean = true,
    /** When set, the reader is edge-to-edge with a bottom action bar (Quran khatma flow). */
    khatmaBar: MushafKhatmaBarActions? = null,
)

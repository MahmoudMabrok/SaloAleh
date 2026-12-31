package tools.mo3ta.salo.ui.quran

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import tools.mo3ta.salo.domain.MushafPageCreditFeedback

actual val mushafReaderAvailable: Boolean = false

@Composable
actual fun rememberMushafAccess(): MushafAccess = MushafAccess(
    status = MushafStatus.Unavailable,
    progress = null,
    startDownload = {},
)

@Composable
@Suppress("UNUSED_PARAMETER")
actual fun QuranMushafReader(
    initialPage: Int?,
    alreadyCounted: Set<Int>,
    onPageQualified: (Int) -> MushafPageCreditFeedback?,
    onClose: () -> Unit,
    modifier: Modifier,
    persistLastPage: Boolean,
    fullScreen: Boolean,
) {
    LaunchedEffect(Unit) { onClose() }
}

package tools.mo3ta.salo.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** Bumps when [isOpen] becomes true so manual-entry sheet fields reset each presentation. */
@Composable
internal fun rememberManualEntrySheetSession(isOpen: Boolean): Int {
    var session by remember { mutableIntStateOf(0) }
    LaunchedEffect(isOpen) {
        if (isOpen) session++
    }
    return session
}
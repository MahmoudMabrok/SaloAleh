package tools.mo3ta.salo.ramadanprep

import androidx.compose.runtime.Composable
import tools.mo3ta.salo.ui.ramadanprep.RamadanPrepScreen

/**
 * Full-screen «الاستعداد لرمضان» video list.
 *
 * Opened from the root [App] overlay when [RamadanPrepNavigator.openRamadanPrep] runs
 * (wired in `App.kt`). PR #282 «يوميات رمضان» should call that navigator from its hub.
 */
object RamadanPrepRoute {
    @Composable
    fun Content(onBack: () -> Unit) {
        RamadanPrepScreen(onBack = onBack)
    }
}

/**
 * Cross-feature hook: `App` assigns [openRamadanPrep]; the Ramadan diary hub (#282) invokes it.
 */
class RamadanPrepNavigator {
    var openRamadanPrep: () -> Unit = {}
}
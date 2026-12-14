package tools.mo3ta.salo.ui.rajab

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow

@Composable
fun rememberSpotlightRect(
    overlayRoot: LayoutCoordinates?,
    target: LayoutCoordinates?,
): Rect? = remember(overlayRoot, target) {
    val root = overlayRoot ?: return@remember null
    val tgt = target ?: return@remember null
    val targetInWindow = tgt.boundsInWindow()
    val rootInWindow = root.boundsInWindow()
    Rect(
        left = targetInWindow.left - rootInWindow.left,
        top = targetInWindow.top - rootInWindow.top,
        right = targetInWindow.right - rootInWindow.left,
        bottom = targetInWindow.bottom - rootInWindow.top,
    )
}
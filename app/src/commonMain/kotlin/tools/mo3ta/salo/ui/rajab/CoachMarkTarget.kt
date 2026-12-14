package tools.mo3ta.salo.ui.rajab

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned

class CoachMarkTargetHandle internal constructor() {
    internal var boundsInRoot by mutableStateOf<Rect?>(null)
}

@Composable
fun rememberCoachMarkTarget(active: Boolean): Pair<CoachMarkTargetHandle, Modifier> {
    val handle = remember { CoachMarkTargetHandle() }
    SideEffect {
        if (!active) {
            handle.boundsInRoot = null
        }
    }
    val modifier = Modifier.onGloballyPositioned { coordinates ->
        if (active) {
            handle.boundsInRoot = coordinates.boundsInRoot()
        }
    }
    return handle to modifier
}
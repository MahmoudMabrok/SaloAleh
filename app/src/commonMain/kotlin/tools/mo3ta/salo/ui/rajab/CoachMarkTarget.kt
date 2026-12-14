package tools.mo3ta.salo.ui.rajab

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned

class CoachMarkTargetHandle internal constructor(
    internal var coordinates: LayoutCoordinates? = null,
)

@Composable
fun rememberCoachMarkTarget(active: Boolean): Pair<CoachMarkTargetHandle, Modifier> {
    val handle = remember { CoachMarkTargetHandle() }
    val modifier = Modifier.onGloballyPositioned { coordinates ->
        if (active) {
            handle.coordinates = coordinates
        }
    }
    if (!active) {
        handle.coordinates = null
    }
    return handle to modifier
}
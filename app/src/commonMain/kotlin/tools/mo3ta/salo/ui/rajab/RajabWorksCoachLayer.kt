package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import tools.mo3ta.salo.rajab.RajabWorksCoachPhase

@Composable
fun RajabWorksCoachLayer(
    phase: RajabWorksCoachPhase,
    stepIndex: Int,
    targetCoordinates: LayoutCoordinates?,
    onNext: () -> Unit,
    onDone: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (phase == RajabWorksCoachPhase.Idle) return
    var overlayRoot by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val spotlight = rememberSpotlightRect(overlayRoot, targetCoordinates)
    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { overlayRoot = it },
    ) {
        RajabWorksCoachMarkOverlay(
            step = stepIndex,
            stepCount = RajabWorksCoachPhase.STEP_COUNT,
            targetBounds = spotlight,
            onNext = onNext,
            onDone = onDone,
            onSkip = onSkip,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import tools.mo3ta.salo.rajab.RajabWorksCoachPhase

@Composable
fun RajabWorksCoachLayer(
    phase: RajabWorksCoachPhase,
    stepIndex: Int,
    targetBounds: Rect?,
    onNext: () -> Unit,
    onDone: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (phase == RajabWorksCoachPhase.Idle) return
    Box(modifier = modifier.fillMaxSize()) {
        RajabWorksCoachMarkOverlay(
            step = stepIndex,
            stepCount = RajabWorksCoachPhase.STEP_COUNT,
            targetBounds = targetBounds,
            onNext = onNext,
            onDone = onDone,
            onSkip = onSkip,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
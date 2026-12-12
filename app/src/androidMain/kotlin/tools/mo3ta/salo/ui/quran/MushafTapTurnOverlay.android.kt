package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import kotlinx.coroutines.launch

internal const val MUSHAF_TAP_ZONE_NEXT_TAG = "mushaf_tap_zone_next"
internal const val MUSHAF_TAP_ZONE_PREVIOUS_TAG = "mushaf_tap_zone_previous"

@Composable
internal fun MushafTapTurnOverlay(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    edgeFraction: Float = MUSHAF_TAP_EDGE_FRACTION,
) {
    val scope = rememberCoroutineScope()
  fun turn(action: MushafTapTurnAction) {
        scope.launch {
            when (action) {
                MushafTapTurnAction.Next -> {
                    if (pagerState.currentPage < pagerState.pageCount - 1) {
                        pagerState.scrollToPage(pagerState.currentPage + 1)
                    }
                }
                MushafTapTurnAction.Previous -> {
                    if (pagerState.currentPage > 0) {
                        pagerState.scrollToPage(pagerState.currentPage - 1)
                    }
                }
                MushafTapTurnAction.Ignore -> {}
            }
        }
    }
    val centerWeight = (1f - 2f * edgeFraction).coerceAtLeast(0f)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .weight(edgeFraction)
                    .testTag(MUSHAF_TAP_ZONE_NEXT_TAG)
                    .pointerInput(pagerState) {
                        detectTapGestures { turn(MushafTapTurnAction.Next) }
                    },
            )
            if (centerWeight > 0f) {
                Spacer(Modifier.weight(centerWeight).fillMaxHeight())
            }
            Box(
                Modifier
                    .fillMaxHeight()
                    .weight(edgeFraction)
                    .testTag(MUSHAF_TAP_ZONE_PREVIOUS_TAG)
                    .pointerInput(pagerState) {
                        detectTapGestures { turn(MushafTapTurnAction.Previous) }
                    },
            )
        }
    }
}
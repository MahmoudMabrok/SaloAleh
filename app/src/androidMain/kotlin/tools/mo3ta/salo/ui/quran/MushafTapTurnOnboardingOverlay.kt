package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.mushaf_tap_turn_hint_next
import tools.mo3ta.salo.generated.resources.mushaf_tap_turn_hint_previous
import tools.mo3ta.salo.generated.resources.mushaf_tap_turn_onboarding_got_it
import tools.mo3ta.salo.generated.resources.mushaf_tap_turn_onboarding_title

internal const val MUSHAF_TAP_TURN_ONBOARDING_TAG = "mushaf_tap_turn_onboarding"

private val MushafForest = Color(0xFF1A3D2E)
private val MushafGold = Color(0xFFC9A227)
private val MushafGoldSoft = Color(0xFFE8D5A3)

@Composable
internal fun MushafTapTurnOnboardingOverlay(
    darkPaper: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    edgeFraction: Float = MUSHAF_TAP_EDGE_FRACTION,
) {
    val centerWeight = (1f - 2f * edgeFraction).coerceAtLeast(0f)
    val edgeWash = MushafForest.copy(alpha = if (darkPaper) 0.58f else 0.45f)
    val centerDim = Color.Black.copy(alpha = if (darkPaper) 0.22f else 0.12f)
    val chipBg = if (darkPaper) Color(0xFF24352C) else Color(0xFFFDF9F0)
    val chipText = if (darkPaper) Color(0xFFF8F0DC) else Color(0xFF153325)
    val chipBorder = if (darkPaper) MushafGold.copy(alpha = 0.45f) else MushafForest.copy(alpha = 0.28f)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier
                .fillMaxSize()
                .testTag(MUSHAF_TAP_TURN_ONBOARDING_TAG)
                .pointerInput(Unit) {
                    detectTapGestures { onDismiss() }
                },
        ) {
            Row(Modifier.fillMaxSize()) {
                TapTurnEdgeZone(
                    modifier = Modifier.weight(edgeFraction),
                    washColor = edgeWash,
                    chipBg = chipBg,
                    chipBorder = chipBorder,
                    chipText = chipText,
                    label = stringResource(Res.string.mushaf_tap_turn_hint_next),
                    arrowPointsLeft = true,
                )
                if (centerWeight > 0f) {
                    Spacer(
                        Modifier
                            .weight(centerWeight)
                            .fillMaxHeight()
                            .background(centerDim),
                    )
                }
                TapTurnEdgeZone(
                    modifier = Modifier.weight(edgeFraction),
                    washColor = edgeWash,
                    chipBg = chipBg,
                    chipBorder = chipBorder,
                    chipText = chipText,
                    label = stringResource(Res.string.mushaf_tap_turn_hint_previous),
                    arrowPointsLeft = false,
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 14.dp, start = 20.dp, end = 20.dp),
                shape = RoundedCornerShape(14.dp),
                color = chipBg,
                shadowElevation = 6.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, chipBorder),
            ) {
                Text(
                    text = stringResource(Res.string.mushaf_tap_turn_onboarding_title),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    color = chipText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }

            Surface(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 22.dp),
                shape = RoundedCornerShape(28.dp),
                color = MushafForest,
                shadowElevation = 4.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, MushafGold.copy(alpha = 0.55f)),
            ) {
                Text(
                    text = stringResource(Res.string.mushaf_tap_turn_onboarding_got_it),
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp),
                    color = MushafGoldSoft,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                )
            }
        }
    }
}

@Composable
private fun TapTurnEdgeZone(
    label: String,
    arrowPointsLeft: Boolean,
    washColor: Color,
    chipBg: Color,
    chipBorder: Color,
    chipText: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(0.dp))
            .background(washColor),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 48.dp),
            shape = RoundedCornerShape(16.dp),
            color = chipBg,
            shadowElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(1.5.dp, chipBorder),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TouchApp,
                        contentDescription = null,
                        tint = MushafGold,
                        modifier = Modifier.size(26.dp),
                    )
                    Icon(
                        imageVector = if (arrowPointsLeft) {
                            Icons.AutoMirrored.Filled.ArrowBack
                        } else {
                            Icons.AutoMirrored.Filled.ArrowForward
                        },
                        contentDescription = null,
                        tint = MushafGold,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Text(
                    text = label,
                    color = chipText,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
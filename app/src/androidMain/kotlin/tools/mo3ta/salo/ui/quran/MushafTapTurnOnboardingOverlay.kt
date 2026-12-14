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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.mushaf_tap_turn_hint_next
import tools.mo3ta.salo.generated.resources.mushaf_tap_turn_hint_previous
import tools.mo3ta.salo.generated.resources.mushaf_tap_turn_onboarding_got_it

internal const val MUSHAF_TAP_TURN_ONBOARDING_TAG = "mushaf_tap_turn_onboarding"

@Composable
internal fun MushafTapTurnOnboardingOverlay(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    edgeFraction: Float = MUSHAF_TAP_EDGE_FRACTION,
) {
    val centerWeight = (1f - 2f * edgeFraction).coerceAtLeast(0f)
    val zoneShape = RoundedCornerShape(12.dp)
    val zoneTint = Color.Black.copy(alpha = 0.38f)
    val hintColor = Color.White
    val accent = Color(0xFFD4AF37)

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
                Box(
                    Modifier
                        .weight(edgeFraction)
                        .fillMaxHeight()
                        .padding(8.dp)
                        .background(zoneTint, zoneShape),
                    contentAlignment = Alignment.Center,
                ) {
                    TapTurnZoneHint(
                        icon = {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = accent,
                            )
                        },
                        label = stringResource(Res.string.mushaf_tap_turn_hint_next),
                        textColor = hintColor,
                    )
                }
                if (centerWeight > 0f) {
                    Spacer(Modifier.weight(centerWeight).fillMaxHeight())
                }
                Box(
                    Modifier
                        .weight(edgeFraction)
                        .fillMaxHeight()
                        .padding(8.dp)
                        .background(zoneTint, zoneShape),
                    contentAlignment = Alignment.Center,
                ) {
                    TapTurnZoneHint(
                        icon = {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = accent,
                            )
                        },
                        label = stringResource(Res.string.mushaf_tap_turn_hint_previous),
                        textColor = hintColor,
                    )
                }
            }
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp),
            ) {
                Text(
                    text = stringResource(Res.string.mushaf_tap_turn_onboarding_got_it),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun TapTurnZoneHint(
    icon: @Composable () -> Unit,
    label: String,
    textColor: Color,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 16.dp),
    ) {
        icon()
        Text(
            text = label,
            color = textColor,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
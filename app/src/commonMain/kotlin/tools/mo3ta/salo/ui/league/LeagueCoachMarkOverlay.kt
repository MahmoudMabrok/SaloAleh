package tools.mo3ta.salo.ui.league

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.league_coach_done
import tools.mo3ta.salo.generated.resources.league_coach_next
import tools.mo3ta.salo.generated.resources.league_coach_skip
import tools.mo3ta.salo.generated.resources.league_coach_step_info
import tools.mo3ta.salo.generated.resources.league_coach_step_tier
import tools.mo3ta.salo.generated.resources.league_coach_step_you
import tools.mo3ta.salo.generated.resources.league_coach_step_zones
import tools.mo3ta.salo.ui.components.MohamedLoversFonts
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.toArabicIndicDigits
import kotlin.math.roundToInt

private const val COACH_STEPS = 4

@Composable
internal fun LeagueCoachMarkOverlay(
    step: Int,
    targetBounds: Rect?,
    onNext: () -> Unit,
    onDone: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val body = when (step) {
        0 -> stringResource(Res.string.league_coach_step_tier)
        1 -> stringResource(Res.string.league_coach_step_zones)
        2 -> stringResource(Res.string.league_coach_step_you)
        else -> stringResource(Res.string.league_coach_step_info)
    }
    val stepLabel = "${(step + 1).toArabicIndicDigits()} / ${COACH_STEPS.toArabicIndicDigits()}"
    val density = LocalDensity.current
    val padPx = with(density) { 8.dp.toPx() }
    val ringWidth = with(density) { 3.dp.toPx() }
    val corner = with(density) { 14.dp.toPx() }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }
        Canvas(Modifier.fillMaxSize()) {
            val hole = targetBounds?.let { rect ->
                RoundRect(
                    rect = Rect(
                        left = rect.left - padPx,
                        top = rect.top - padPx,
                        right = rect.right + padPx,
                        bottom = rect.bottom + padPx,
                    ),
                    cornerRadius = CornerRadius(corner, corner),
                )
            }
            if (hole != null) {
                val spotlight = Path().apply {
                    addRect(Rect(0f, 0f, size.width, size.height))
                    addRoundRect(hole)
                    fillType = PathFillType.EvenOdd
                }
                drawPath(spotlight, Color.Black.copy(alpha = 0.72f))
                drawRoundRect(
                    color = MohamedLoversPalette.GoldHighlight,
                    topLeft = Offset(hole.left, hole.top),
                    size = Size(hole.right - hole.left, hole.bottom - hole.top),
                    cornerRadius = hole.topLeftCornerRadius,
                    style = Stroke(width = ringWidth),
                )
            } else {
                drawRect(Color.Black.copy(alpha = 0.72f))
            }
        }

        val bubbleWidth = 280.dp
        val (bubbleX, bubbleY, arrowUp) = remember(step, targetBounds, screenWidthPx, screenHeightPx) {
            coachBubblePlacement(
                target = targetBounds,
                screenWidthPx = screenWidthPx,
                screenHeightPx = screenHeightPx,
                bubbleWidthPx = with(density) { bubbleWidth.toPx() },
                bubbleHeightPx = with(density) { 200.dp.toPx() },
            )
        }

        CoachBubble(
            stepLabel = stepLabel,
            body = body,
            step = step,
            arrowPointsUp = arrowUp,
            onNext = onNext,
            onDone = onDone,
            onSkip = onSkip,
            modifier = Modifier
                .offset { IntOffset(bubbleX.roundToInt(), bubbleY.roundToInt()) }
                .width(bubbleWidth)
                .padding(horizontal = 12.dp),
        )
    }
}

@Composable
private fun CoachBubble(
    stepLabel: String,
    body: String,
    step: Int,
    arrowPointsUp: Boolean,
    onNext: () -> Unit,
    onDone: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (!arrowPointsUp) {
            CoachArrow(pointingUp = false)
        }
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(MohamedLoversPalette.ForestCore.copy(alpha = 0.97f), RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stepLabel,
                style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 12.sp),
                color = MohamedLoversPalette.GoldBase.copy(alpha = 0.7f),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = TextStyle(
                    fontFamily = MohamedLoversFonts.arabic,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = MohamedLoversPalette.GoldGlow,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.widthIn(min = 240.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onSkip) {
                    Text(
                        text = stringResource(Res.string.league_coach_skip),
                        color = MohamedLoversPalette.GoldBase.copy(alpha = 0.85f),
                    )
                }
                TextButton(onClick = { if (step >= COACH_STEPS - 1) onDone() else onNext() }) {
                    Text(
                        text = if (step >= COACH_STEPS - 1) {
                            stringResource(Res.string.league_coach_done)
                        } else {
                            stringResource(Res.string.league_coach_next)
                        },
                        color = MohamedLoversPalette.GoldHighlight,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        if (arrowPointsUp) {
            CoachArrow(pointingUp = true)
        }
    }
}

@Composable
private fun CoachArrow(pointingUp: Boolean) {
    val color = MohamedLoversPalette.ForestCore.copy(alpha = 0.97f)
    Canvas(Modifier.width(24.dp).height(10.dp)) {
        val path = Path()
        if (pointingUp) {
            path.moveTo(size.width / 2f, 0f)
            path.lineTo(0f, size.height)
            path.lineTo(size.width, size.height)
        } else {
            path.moveTo(0f, 0f)
            path.lineTo(size.width, 0f)
            path.lineTo(size.width / 2f, size.height)
        }
        path.close()
        drawPath(path, color)
    }
}

private fun coachBubblePlacement(
    target: Rect?,
    screenWidthPx: Float,
    screenHeightPx: Float,
    bubbleWidthPx: Float,
    bubbleHeightPx: Float,
): Triple<Float, Float, Boolean> {
    if (target == null) {
        return Triple(
            (screenWidthPx - bubbleWidthPx) / 2f,
            screenHeightPx - bubbleHeightPx - 48f,
            false,
        )
    }
    val centerX = (target.left + target.right) / 2f
    val bubbleX = (centerX - bubbleWidthPx / 2f)
        .coerceIn(12f, screenWidthPx - bubbleWidthPx - 12f)
    val placeBelow = target.center.y < screenHeightPx * 0.45f
    return if (placeBelow) {
        val y = target.bottom + 20f
        Triple(bubbleX, y.coerceAtMost(screenHeightPx - bubbleHeightPx - 16f), true)
    } else {
        val y = target.top - bubbleHeightPx - 20f
        Triple(bubbleX, y.coerceAtLeast(16f), false)
    }
}
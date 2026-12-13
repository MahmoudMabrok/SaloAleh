package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min
import tools.mo3ta.salo.ui.rajab.RajabUiTheme

private val BadgeWidth = 148.dp
private val BadgeHeight = 148.dp
private val KhatamCanvasHeight = 118.dp
private val RibbonOverlap = 18.dp
private val InnerLabelBox = 94.dp
private const val InnerCircleCenterFraction = 0.44f

@Composable
internal fun WirdMedallionBadge(label: String, bandLabel: String) {
    val topColor = RajabUiTheme.hexTop()
    val bandColor = RajabUiTheme.hexBand()
    val labelColor = RajabUiTheme.hexLabel()
    val dark = isSystemInDarkTheme()
    val outlineColor = Color.White.copy(alpha = if (dark) 0.35f else 0.55f)
    val labelTop = KhatamCanvasHeight * InnerCircleCenterFraction - InnerLabelBox / 2
    Box(
        modifier = Modifier
            .width(BadgeWidth)
            .height(BadgeHeight),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .width(BadgeWidth)
                .height(KhatamCanvasHeight)
                .align(Alignment.TopCenter),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height * InnerCircleCenterFraction
                val arm = min(size.width, size.height) * 0.38f
                val corner = arm * 0.18f
                val half = arm
                val topLeft = Offset(cx - half, cy - half)
                val square = Size(half * 2f, half * 2f)
                val radius = CornerRadius(corner, corner)

                drawRoundRect(color = topColor, topLeft = topLeft, size = square, cornerRadius = radius)
                rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                    drawRoundRect(color = topColor, topLeft = topLeft, size = square, cornerRadius = radius)
                }

                val innerR = arm * 0.76f
                drawCircle(color = topColor.copy(alpha = 0.94f), radius = innerR, center = Offset(cx, cy))
                drawCircle(
                    color = outlineColor,
                    radius = innerR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.25f),
                )

                val stroke = Stroke(width = 1.35f)
                drawRoundRect(
                    color = outlineColor,
                    topLeft = topLeft,
                    size = square,
                    cornerRadius = radius,
                    style = stroke,
                )
                rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                    drawRoundRect(
                        color = outlineColor,
                        topLeft = topLeft,
                        size = square,
                        cornerRadius = radius,
                        style = stroke,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = labelTop.coerceAtLeast(0.dp))
                    .size(InnerLabelBox),
                contentAlignment = Alignment.Center,
            ) {
                MedallionLabelText(
                    text = label,
                    color = labelColor,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = KhatamCanvasHeight - RibbonOverlap),
            color = bandColor,
            shape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp, bottomStart = 10.dp, bottomEnd = 10.dp),
        ) {
            Text(
                text = bandLabel,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MedallionLabelText(text: String, color: Color, modifier: Modifier = Modifier) {
    var fontSize by remember(text) {
        mutableStateOf(
            when {
                text.length > 20 -> 11.sp
                text.length > 15 -> 12.sp
                else -> 14.sp
            },
        )
    }
    val minSize = 9.5.sp
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = color,
            textAlign = TextAlign.Center,
            style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
            lineHeight = (fontSize.value * 1.2f).sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { layout ->
                if (layout.hasVisualOverflow && fontSize > minSize) {
                    fontSize = (fontSize.value - 0.5f).coerceAtLeast(minSize.value).sp
                }
            },
        )
    }
}
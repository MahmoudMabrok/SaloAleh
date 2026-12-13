package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import tools.mo3ta.salo.ui.rajab.RajabUiTheme

@Composable
internal fun WirdMedallionBadge(label: String, bandLabel: String) {
    val topColor = RajabUiTheme.hexTop()
    val bandColor = RajabUiTheme.hexBand()
    val labelColor = RajabUiTheme.hexLabel()
    Column(
        modifier = Modifier.width(140.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(120.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outer = min(size.width, size.height) * 0.46f
                val inner = outer * 0.44f
                val star = eightPointStarPath(cx, cy, outer, inner)
                drawPath(star, topColor)
                drawCircle(
                    color = topColor.copy(alpha = 0.92f),
                    radius = inner * 0.82f,
                    center = Offset(cx, cy),
                )
                drawPath(
                    star,
                    Color(0xFF1F6B56).copy(alpha = 0.22f),
                    style = Stroke(width = 1.5f),
                )
                drawCircle(
                    color = Color(0xFF1F6B56).copy(alpha = 0.12f),
                    radius = inner * 0.82f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1f),
                )
            }
            Text(
                text = label,
                modifier = Modifier.padding(horizontal = 18.dp),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = labelColor,
                textAlign = TextAlign.Center,
                lineHeight = 17.sp,
            )
        }
        Surface(
            color = bandColor,
            shape = RoundedCornerShape(10.dp),
        ) {
            Text(
                text = bandLabel,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
        }
    }
}

internal fun eightPointStarPath(
    centerX: Float,
    centerY: Float,
    outerRadius: Float,
    innerRadius: Float,
): Path = Path().apply {
    val steps = 8
    repeat(steps * 2) { i ->
        val angle = PI / 2.0 - i * PI / steps
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val x = centerX + (radius * cos(angle)).toFloat()
        val y = centerY - (radius * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}
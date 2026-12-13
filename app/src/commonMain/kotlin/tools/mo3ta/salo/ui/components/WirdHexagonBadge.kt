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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tools.mo3ta.salo.ui.rajab.RajabUiTheme

@Composable
internal fun WirdHexagonBadge(label: String, bandLabel: String) {
    val topColor = RajabUiTheme.hexTop()
    val bandColor = RajabUiTheme.hexBand()
    val bandFraction = 0.24f
    Box(
        modifier = Modifier
            .width(132.dp)
            .height(124.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val path = hexagonPath(w, h)
            val bandTop = h * (1f - bandFraction)
            drawPath(path, topColor)
            clipPath(path) {
                drawRect(bandColor, topLeft = Offset(0f, bandTop), size = Size(w, h - bandTop))
            }
            drawPath(path, Color(0xFF1F6B56).copy(alpha = 0.15f), style = Stroke(width = 1.5f))
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RajabUiTheme.hexLabel(),
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                )
            }
            Text(
                text = bandLabel,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
        }
    }
}

internal fun hexagonPath(width: Float, height: Float): Path = Path().apply {
    val insetX = width * 0.08f
    val midY = height * 0.22f
    moveTo(width / 2f, 0f)
    lineTo(width - insetX, midY)
    lineTo(width - insetX, height - midY)
    lineTo(width / 2f, height)
    lineTo(insetX, height - midY)
    lineTo(insetX, midY)
    close()
}
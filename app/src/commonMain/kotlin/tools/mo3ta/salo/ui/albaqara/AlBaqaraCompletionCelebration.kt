package tools.mo3ta.salo.ui.albaqara

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.albaqara_complete_close
import tools.mo3ta.salo.generated.resources.albaqara_complete_lifetime
import tools.mo3ta.salo.generated.resources.albaqara_complete_today
import tools.mo3ta.salo.generated.resources.albaqara_complete_title
import tools.mo3ta.salo.ui.PlatformBackHandler

private val CelebrationGreen = Brush.verticalGradient(
    colors = listOf(Color(0xFF0F2E1F), Color(0xFF1A4D33), Color(0xFF0F2E1F)),
)
private val Gold = Color(0xFFD4A853)
private val Cream = Color(0xFFF5F0E6)

@Composable
internal fun AlBaqaraCompletionCelebration(
    todayCount: Int,
    lifetimeCount: Int,
    onClose: () -> Unit,
) {
    PlatformBackHandler(enabled = true, onBack = onClose)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CelebrationGreen)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(Res.string.albaqara_complete_title),
            color = Gold,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 38.sp,
        )
        Spacer(Modifier.height(28.dp))
        RowStats(
            todayLabel = stringResource(Res.string.albaqara_complete_today),
            todayValue = todayCount,
            lifetimeLabel = stringResource(Res.string.albaqara_complete_lifetime),
            lifetimeValue = lifetimeCount,
        )
        Spacer(Modifier.height(36.dp))
        Surface(
            onClick = onClose,
            shape = RoundedCornerShape(16.dp),
            color = Gold,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(Res.string.albaqara_complete_close),
                color = Color(0xFF1A3D2E),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

@Composable
private fun RowStats(
    todayLabel: String,
    todayValue: Int,
    lifetimeLabel: String,
    lifetimeValue: Int,
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatCard(label = todayLabel, value = todayValue, modifier = Modifier.weight(1f))
        StatCard(label = lifetimeLabel, value = lifetimeValue, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun StatCard(label: String, value: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value.toString(),
                color = Cream,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                color = Cream.copy(alpha = 0.75f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}
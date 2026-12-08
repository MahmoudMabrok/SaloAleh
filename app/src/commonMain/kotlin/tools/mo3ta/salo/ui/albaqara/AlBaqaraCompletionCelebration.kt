package tools.mo3ta.salo.ui.albaqara

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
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
import tools.mo3ta.salo.generated.resources.albaqara_complete_subtitle
import tools.mo3ta.salo.generated.resources.albaqara_complete_today
import tools.mo3ta.salo.generated.resources.albaqara_complete_title
import tools.mo3ta.salo.ui.PlatformBackHandler
import tools.mo3ta.salo.ui.toArabicIndicDigits

private val CelebrationGreen = Brush.verticalGradient(
    colors = listOf(Color(0xFF0F2E1F), Color(0xFF1A4D33), Color(0xFF0F2E1F)),
)
private val Gold = Color(0xFFD4A853)
private val GoldLight = Color(0xFFE8C878)
private val Cream = Color(0xFFF5F0E6)

@Composable
internal fun AlBaqaraCompletionCelebration(
    todayCount: Int,
    lifetimeCount: Int,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PlatformBackHandler(enabled = true, onBack = onClose)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CelebrationGreen)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CelebrationHero()
                Text(
                    text = stringResource(Res.string.albaqara_complete_title),
                    color = Gold,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 36.sp,
                )
                Text(
                    text = stringResource(Res.string.albaqara_complete_subtitle),
                    color = Cream.copy(alpha = 0.85f),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                RowStats(
                    todayLabel = stringResource(Res.string.albaqara_complete_today),
                    todayValue = todayCount,
                    lifetimeLabel = stringResource(Res.string.albaqara_complete_lifetime),
                    lifetimeValue = lifetimeCount,
                )
            }
        }
        Surface(
            onClick = onClose,
            shape = RoundedCornerShape(16.dp),
            color = Gold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 20.dp),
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
private fun CelebrationHero() {
    Box(contentAlignment = Alignment.Center) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = GoldLight.copy(alpha = 0.55f),
                modifier = Modifier.size(22.dp),
            )
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.1f),
                border = BorderStroke(1.5.dp, Gold.copy(alpha = 0.5f)),
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = Gold,
                    modifier = Modifier.padding(20.dp).size(52.dp),
                )
            }
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = GoldLight.copy(alpha = 0.55f),
                modifier = Modifier.size(22.dp),
            )
        }
    }
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun RowStats(
    todayLabel: String,
    todayValue: Int,
    lifetimeLabel: String,
    lifetimeValue: Int,
) {
    Row(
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
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value.toArabicIndicDigits(),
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
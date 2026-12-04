package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_celebration_badge
import tools.mo3ta.salo.generated.resources.khatma_congrats_subtitle
import tools.mo3ta.salo.generated.resources.khatma_congrats_title
import tools.mo3ta.salo.generated.resources.khatma_dua
import tools.mo3ta.salo.generated.resources.khatma_dua_meaning
import tools.mo3ta.salo.generated.resources.khatma_fastest_insight
import tools.mo3ta.salo.generated.resources.khatma_open_history
import tools.mo3ta.salo.generated.resources.khatma_share
import tools.mo3ta.salo.generated.resources.khatma_start_next_long
import tools.mo3ta.salo.generated.resources.khatma_stat_days
import tools.mo3ta.salo.generated.resources.khatma_daily_pages_unit
import tools.mo3ta.salo.generated.resources.khatma_stat_rate_label
import tools.mo3ta.salo.presentation.KhatmaUi
import tools.mo3ta.salo.ui.PlatformBackHandler

@Composable
internal fun KhatmaCelebration(
    khatma: KhatmaUi,
    onStartNext: () -> Unit,
    onOpenHistory: () -> Unit,
    onDismiss: () -> Unit,
) {
    PlatformBackHandler(enabled = true, onBack = onDismiss)
    val completed = khatma.history.firstOrNull { !it.inProgress }
    val days = completed?.days ?: khatma.days
    val rate = completed?.pagesPerDay ?: "0"
    val finishedNumber = completed?.number ?: khatma.number
    val prior = khatma.history.filter { !it.inProgress && it.number != finishedNumber }.minByOrNull { it.days }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(QuranBrushes.CelebrationBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(118.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(QuranColors.GoldLight, QuranColors.GoldMid, Color(0xFFB9852A)),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = finishedNumber.toString(),
                    color = QuranColors.GoldBrown,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 48.sp,
                )
                Text(
                    text = stringResource(Res.string.khatma_celebration_badge),
                    color = Color(0xFF5A420C),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        Text(
            text = stringResource(Res.string.khatma_congrats_title),
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = stringResource(Res.string.khatma_congrats_subtitle, days, finishedNumber),
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CelebrationStat(
                value = KHATMA_PAGE_COUNT.toString(),
                label = stringResource(Res.string.khatma_daily_pages_unit),
                modifier = Modifier.weight(1f),
            )
            CelebrationStat(
                value = stringResource(Res.string.khatma_stat_days, days),
                label = completed?.let { "${it.start} – ${it.end}" }.orEmpty(),
                modifier = Modifier.weight(1f),
                labelSize = 10.5.sp,
            )
            CelebrationStat(
                value = rate,
                label = stringResource(Res.string.khatma_stat_rate_label),
                modifier = Modifier.weight(1f),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(QuranColors.Card.copy(alpha = 0.96f))
                .border(2.dp, QuranColors.GoldMid, RoundedCornerShape(22.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(
                text = stringResource(Res.string.khatma_dua_meaning),
                color = Color(0xFF9A6F14),
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.khatma_dua),
                color = QuranColors.Ink,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 30.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        if (prior != null && days < prior.days) {
            Text(
                text = stringResource(Res.string.khatma_fastest_insight, prior.number, prior.days, days),
                color = QuranColors.GoldLight,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 14.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.18f))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        KhatmaPrimaryButton(
            label = stringResource(Res.string.khatma_start_next_long, khatma.number),
            onClick = onStartNext,
            gold = true,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            KhatmaCelebrationOutline(stringResource(Res.string.khatma_share), onDismiss, Modifier.weight(1f))
            KhatmaCelebrationOutline(stringResource(Res.string.khatma_open_history), onOpenHistory, Modifier.weight(1f))
        }
    }
}

@Composable
private fun CelebrationStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    labelSize: androidx.compose.ui.unit.TextUnit = 11.sp,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = value, color = QuranColors.GoldLight, fontSize = 20.sp, fontWeight = FontWeight.Black)
        if (label.isNotBlank()) {
            Text(text = label, color = Color.White.copy(alpha = 0.75f), fontSize = labelSize, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun KhatmaCelebrationOutline(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f)),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
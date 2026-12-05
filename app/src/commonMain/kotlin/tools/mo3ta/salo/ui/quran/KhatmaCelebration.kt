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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import tools.mo3ta.salo.generated.resources.khatma_back
import tools.mo3ta.salo.generated.resources.khatma_celebration_badge
import tools.mo3ta.salo.generated.resources.khatma_congrats_subtitle
import tools.mo3ta.salo.generated.resources.khatma_congrats_title
import tools.mo3ta.salo.generated.resources.khatma_dua
import tools.mo3ta.salo.generated.resources.khatma_dua_meaning
import tools.mo3ta.salo.generated.resources.khatma_fastest_insight
import tools.mo3ta.salo.generated.resources.khatma_history_duration_col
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
    Column(modifier = Modifier.fillMaxSize().background(QuranColors.Cream)) {
        KhatmaScreenHero(
            title = stringResource(Res.string.khatma_congrats_title),
            subtitle = stringResource(Res.string.khatma_congrats_subtitle, days, finishedNumber),
            onBack = onDismiss,
            backContentDescription = stringResource(Res.string.khatma_back),
            stats = {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KhatmaMapSummaryStat(
                        label = stringResource(Res.string.khatma_daily_pages_unit),
                        value = KHATMA_PAGE_COUNT.toString(),
                        valueColor = QuranColors.GoldLight,
                        modifier = Modifier.weight(1f),
                    )
                    KhatmaMapSummaryStat(
                        label = stringResource(Res.string.khatma_history_duration_col),
                        value = stringResource(Res.string.khatma_stat_days, days),
                        valueColor = QuranColors.GoldLight,
                        modifier = Modifier.weight(1f),
                    )
                    KhatmaMapSummaryStat(
                        label = stringResource(Res.string.khatma_stat_rate_label),
                        value = rate,
                        valueColor = QuranColors.GoldLight,
                        modifier = Modifier.weight(1f),
                    )
                }
            },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(top = 16.dp, bottom = 28.dp),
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
            completed?.let { row ->
                Text(
                    text = "${row.start} – ${row.end}",
                    color = QuranColors.Muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(QuranColors.Card)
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
                    color = QuranColors.GoldDeep,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(QuranColors.WarnBanner)
                        .border(1.dp, QuranColors.WarnBannerStroke, RoundedCornerShape(14.dp))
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
                KhatmaCelebrationOutline(
                    stringResource(Res.string.khatma_share),
                    onDismiss,
                    Modifier.weight(1f),
                )
                KhatmaCelebrationOutline(
                    stringResource(Res.string.khatma_open_history),
                    onOpenHistory,
                    Modifier.weight(1f),
                )
            }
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
        border = androidx.compose.foundation.BorderStroke(1.5.dp, QuranColors.Stroke),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = label, color = QuranColors.Teal, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
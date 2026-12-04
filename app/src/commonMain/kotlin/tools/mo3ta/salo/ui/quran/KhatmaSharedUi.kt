package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import tools.mo3ta.salo.data.quran.MushafPageIndex
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_daily_challenge_label
import tools.mo3ta.salo.generated.resources.khatma_daily_new_label
import tools.mo3ta.salo.generated.resources.khatma_daily_pages_unit
import tools.mo3ta.salo.generated.resources.khatma_juz_strip_center
import tools.mo3ta.salo.generated.resources.khatma_juz_strip_end
import tools.mo3ta.salo.generated.resources.khatma_juz_strip_start

@Composable
internal fun KhatmaGoldPill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(QuranBrushes.GoldButton)
            .padding(horizontal = 12.dp, vertical = 3.dp),
    ) {
        Text(text = text, color = QuranColors.GoldBrown, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
internal fun KhatmaPosTile(
    label: String,
    value: String,
    valueColor: Color = QuranColors.Ink,
    span: Int = 1,
    modifier: Modifier = Modifier,
) {
    val widthMod = if (span == 2) Modifier.fillMaxWidth() else modifier
    Column(
        modifier = widthMod
            .clip(RoundedCornerShape(12.dp))
            .background(QuranColors.PosTile)
            .padding(horizontal = 9.dp, vertical = 5.dp),
    ) {
        Text(text = label, color = QuranColors.Muted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, lineHeight = 16.sp)
        Text(text = value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
internal fun KhatmaJuzProgressStrip(readPages: Set<Int>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(10.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            for (juz in 1..MushafPageIndex.JUZ_COUNT) {
                val pages = MushafPageIndex.juzPages(juz)
                val fraction = pages.count { it in readPages }.toFloat() / pages.count().coerceAtLeast(1)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(QuranColors.Track),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .align(Alignment.CenterEnd)
                            .background(QuranColors.LightTeal),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 3.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(Res.string.khatma_juz_strip_start),
                color = QuranColors.Muted,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(Res.string.khatma_juz_strip_center),
                color = QuranColors.Muted,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(Res.string.khatma_juz_strip_end),
                color = QuranColors.Muted,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
internal fun KhatmaPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gold: Boolean = false,
    multiline: Boolean = false,
) {
    val minHeight = when {
        gold -> 50.dp
        multiline -> 54.dp
        else -> 46.dp
    }
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = minHeight),
        shape = RoundedCornerShape(16.dp),
        color = if (gold) Color.Transparent else QuranColors.Ink,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (gold) Modifier.background(QuranBrushes.GoldButton) else Modifier.background(QuranColors.Ink),
                )
                .padding(horizontal = 10.dp, vertical = if (multiline) 8.dp else 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                color = if (gold) QuranColors.GoldBrown else Color.White,
                fontSize = when {
                    gold -> 15.sp
                    multiline -> 12.5.sp
                    else -> 14.sp
                },
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = if (multiline) 17.sp else 18.sp,
                maxLines = if (multiline) 2 else 1,
            )
        }
    }
}

@Composable
internal fun KhatmaGhostButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, QuranColors.Stroke),
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(text = label, color = QuranColors.Teal, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
internal fun KhatmaHeroHeader(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    stats: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
            .background(QuranBrushes.Header)
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                textAlign = TextAlign.Center,
            )
        }
        stats?.invoke()
    }
}

@Composable
internal fun KhatmaCardDailyStatsRow(
    challengeTodayCount: Int,
    todayNewForKhatma: Int,
    modifier: Modifier = Modifier,
) {
    val pagesUnit = stringResource(Res.string.khatma_daily_pages_unit)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(QuranColors.Track.copy(alpha = 0.45f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = stringResource(Res.string.khatma_daily_challenge_label),
                color = QuranColors.Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "$challengeTodayCount $pagesUnit",
                color = QuranColors.Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(Res.string.khatma_daily_new_label),
                color = QuranColors.Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "$todayNewForKhatma $pagesUnit",
                color = QuranColors.GoldDeep,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
            )
        }
    }
}

@Composable
internal fun KhatmaHeroStatRow(
    leftLabel: String,
    leftValue: String,
    leftAccent: Color,
    rightLabel: String,
    rightValue: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Column {
            Text(text = rightLabel, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(text = rightValue, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black, lineHeight = 38.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(text = leftLabel, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(text = leftValue, color = leftAccent, fontSize = 34.sp, fontWeight = FontWeight.Black, lineHeight = 38.sp)
        }
    }
}

@Composable
internal fun KhatmaMapSummaryStat(label: String, value: String, valueColor: Color = Color.White) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(text = label, color = Color.White.copy(alpha = 0.72f), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
        Text(text = value, color = valueColor, fontSize = 17.sp, fontWeight = FontWeight.Black)
    }
}
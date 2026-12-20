package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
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

internal const val KhatmaLastPageTileTag = "khatma_tile_last_page"
internal const val KhatmaFirstUnreadTileTag = "khatma_tile_first_unread"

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
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
) {
    val widthMod = if (span == 2) Modifier.fillMaxWidth() else modifier
    val shape = RoundedCornerShape(12.dp)
    val interactive = onClick != null
    Row(
        modifier = widthMod
            .clip(shape)
            .then(
                if (interactive) {
                    Modifier.clickable(onClick = onClick!!)
                } else {
                    Modifier
                },
            )
            .background(QuranColors.PosTile)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, color = QuranColors.Muted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, lineHeight = 16.sp)
            Text(text = value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        if (interactive) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = QuranColors.Muted.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp),
            )
        }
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

internal object KhatmaHeroMetrics {
    val TitleSize = 18.sp
    val SubtitleSize = 12.sp
    val HorizontalPadding = 18.dp
    val BottomCorner = 30.dp
    val StatsBottomPadding = 10.dp
}

/** Green hero that draws behind the status bar; back affordance sits on the title row. */
@Composable
internal fun KhatmaScreenHero(
    title: String,
    subtitle: String?,
    onBack: (() -> Unit)?,
    backContentDescription: String?,
    modifier: Modifier = Modifier,
    stats: (@Composable () -> Unit)? = null,
) {
    KhatmaGreenStatusBar()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = KhatmaHeroMetrics.BottomCorner, bottomEnd = KhatmaHeroMetrics.BottomCorner))
            .background(QuranBrushes.Header),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 2.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null && backContentDescription != null) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = backContentDescription,
                        tint = Color.White,
                    )
                }
            } else {
                Spacer(Modifier.width(48.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = KhatmaHeroMetrics.TitleSize,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = KhatmaHeroMetrics.SubtitleSize,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            Spacer(Modifier.width(48.dp))
        }
        if (stats != null) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KhatmaHeroMetrics.HorizontalPadding)
                    .padding(bottom = KhatmaHeroMetrics.StatsBottomPadding, top = 2.dp),
            ) {
                stats()
            }
        }
    }
}

internal fun khatmaStatDisplay(value: String?): String = value?.takeIf { it.isNotBlank() } ?: "\u2014"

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
internal fun KhatmaMapSummaryStat(
    label: String,
    value: String,
    valueColor: Color = Color.White,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = Color.White.copy(alpha = 0.72f), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
        Text(
            text = value.ifBlank { "\u2014" },
            color = valueColor,
            fontSize = 17.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
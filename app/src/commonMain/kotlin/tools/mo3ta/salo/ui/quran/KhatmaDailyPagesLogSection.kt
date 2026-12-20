package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.KhatmaDailyPagesLogModel
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_daily_pages_log_empty
import tools.mo3ta.salo.generated.resources.khatma_daily_pages_log_subtitle
import tools.mo3ta.salo.generated.resources.khatma_daily_pages_log_title
import tools.mo3ta.salo.generated.resources.khatma_pulse_stat_active
import tools.mo3ta.salo.generated.resources.khatma_pulse_stat_average
import tools.mo3ta.salo.generated.resources.khatma_pulse_stat_best

internal const val KhatmaDailyPagesLogSectionTag = "khatma_daily_pages_log"
internal const val KhatmaDailyPagesPulseTag = "khatma_daily_pages_pulse"

@Composable
internal fun KhatmaDailyPagesLogSection(
    log: KhatmaDailyPagesLogModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag(KhatmaDailyPagesLogSectionTag)
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(QuranColors.PosTile)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(Res.string.khatma_daily_pages_log_title),
                color = QuranColors.Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
            )
            Text(
                text = stringResource(Res.string.khatma_daily_pages_log_subtitle),
                color = QuranColors.Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 16.sp,
            )
        }

        if (log.isEmpty) {
            Text(
                text = stringResource(Res.string.khatma_daily_pages_log_empty),
                color = QuranColors.Muted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 18.sp,
                modifier = Modifier.padding(vertical = 4.dp),
            )
            return@Column
        }

        KhatmaPagesPulseChart(
            log = log,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(KhatmaDailyPagesPulseTag),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_active),
                value = log.summary.activeDaysLabel,
                modifier = Modifier.weight(1f),
            )
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_average),
                value = log.summary.averagePagesLabel,
                modifier = Modifier.weight(1f),
            )
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_best),
                value = log.summary.bestDayLabel,
                modifier = Modifier.weight(1f),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            log.entries.forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = entry.dateLabel,
                        color = if (entry.isToday) QuranColors.Teal else QuranColors.Ink,
                        fontSize = 13.sp,
                        fontWeight = if (entry.isToday) FontWeight.Black else FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = entry.pagesLabel,
                        color = QuranColors.GoldDeep,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun PulseStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            color = QuranColors.Muted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            color = QuranColors.Ink,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun KhatmaPagesPulseChart(
    log: KhatmaDailyPagesLogModel,
    modifier: Modifier = Modifier,
) {
    val chartHeight = 72.dp
    val maxPages = log.pulseMaxPages.toFloat().coerceAtLeast(1f)
    val goal = log.dailyGoal

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier.height(chartHeight),
        ) {
            val barCount = log.pulseBars.size.coerceAtLeast(1)
            val gap = 2.dp
            val barWidth = (maxWidth - gap * (barCount - 1)) / barCount

            if (goal > 0) {
                Canvas(Modifier.matchParentSize()) {
                    val goalFraction = (goal / maxPages).coerceIn(0f, 1f)
                    val y = size.height * (1f - goalFraction)
                    drawLine(
                        color = QuranColors.GoldDeep.copy(alpha = 0.55f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                    )
                }
            }

            Row(
                modifier = Modifier.matchParentSize(),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.Bottom,
            ) {
                log.pulseBars.forEach { bar ->
                    val fraction = (bar.pages / maxPages).coerceIn(0f, 1f)
                    val barColor = when {
                        bar.isToday -> QuranColors.Teal
                        bar.pages > 0 -> QuranColors.LightTeal
                        else -> QuranColors.Track.copy(alpha = 0.55f)
                    }
                    Box(
                        modifier = Modifier
                            .width(barWidth)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        if (fraction > 0f) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(fraction.coerceAtLeast(0.08f))
                                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                    .background(barColor),
                            )
                        } else {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(barColor),
                            )
                        }
                    }
                }
            }
        }
    }
}
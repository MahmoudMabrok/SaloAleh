package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.KhatmaDailyLogEncouragement
import tools.mo3ta.salo.domain.KhatmaDailyPagesLogModel
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_daily_log_encourage_building
import tools.mo3ta.salo.generated.resources.khatma_daily_log_encourage_champion
import tools.mo3ta.salo.generated.resources.khatma_daily_log_encourage_fresh
import tools.mo3ta.salo.generated.resources.khatma_daily_log_encourage_roll
import tools.mo3ta.salo.generated.resources.khatma_daily_log_encourage_today
import tools.mo3ta.salo.generated.resources.khatma_daily_log_legend_missed
import tools.mo3ta.salo.generated.resources.khatma_daily_log_legend_read
import tools.mo3ta.salo.generated.resources.khatma_daily_pages_log_empty
import tools.mo3ta.salo.generated.resources.khatma_daily_pages_log_subtitle
import tools.mo3ta.salo.generated.resources.khatma_daily_pages_log_title
import tools.mo3ta.salo.generated.resources.khatma_pulse_stat_average
import tools.mo3ta.salo.generated.resources.khatma_pulse_stat_best
import tools.mo3ta.salo.generated.resources.khatma_pulse_stat_consistency
import tools.mo3ta.salo.generated.resources.khatma_pulse_stat_missed
import tools.mo3ta.salo.generated.resources.khatma_pulse_stat_streak_current
import tools.mo3ta.salo.generated.resources.khatma_pulse_stat_streak_longest

internal const val KhatmaDailyPagesLogSectionTag = "khatma_daily_pages_log"
internal const val KhatmaDailyPagesPulseTag = "khatma_daily_pages_pulse"
internal const val KhatmaDailyPagesEncourageTag = "khatma_daily_pages_encourage"

@Composable
internal fun KhatmaDailyPagesLogSection(
    log: KhatmaDailyPagesLogModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag(KhatmaDailyPagesLogSectionTag)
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

        KhatmaLogEncouragementBanner(
            encouragement = log.encouragement,
            streakAtRisk = log.consistency.streakAtRiskToday,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_streak_current),
                value = log.consistency.currentStreakLabel,
                valueColor = if (log.consistency.currentStreakDays > 0) {
                    QuranColors.Teal
                } else {
                    QuranColors.Ink
                },
                modifier = Modifier.weight(1f),
            )
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_streak_longest),
                value = log.consistency.longestStreakLabel,
                modifier = Modifier.weight(1f),
            )
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_consistency),
                value = log.consistency.consistencyLabel,
                modifier = Modifier.weight(1f),
            )
        }

        KhatmaPagesPulseChart(
            log = log,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(KhatmaDailyPagesPulseTag),
        )

        KhatmaPulseChartLegend()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_best),
                value = log.summary.bestDayLabel,
                modifier = Modifier.weight(1f),
            )
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_average),
                value = log.summary.averagePagesLabel,
                modifier = Modifier.weight(1f),
            )
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_missed),
                value = log.summary.missedDaysLabel,
                valueColor = if (log.summary.missedDaysInWindow > 0) {
                    QuranColors.Muted
                } else {
                    QuranColors.Ink
                },
                modifier = Modifier.weight(1f),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            log.entries.forEach { entry ->
                val rowBackground = when {
                    entry.isToday && entry.isMissed -> QuranColors.WarnBanner.copy(alpha = 0.55f)
                    entry.isMissed -> Color.Transparent
                    else -> Color.Transparent
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(rowBackground)
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = entry.dateLabel,
                        color = when {
                            entry.isToday && !entry.isMissed -> QuranColors.Teal
                            entry.isMissed -> QuranColors.Muted
                            else -> QuranColors.Ink
                        },
                        fontSize = 13.sp,
                        fontWeight = if (entry.isToday) FontWeight.Black else FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = entry.pagesLabel,
                        color = when {
                            entry.isMissed && entry.isToday -> QuranColors.WarnBannerInk
                            entry.isMissed -> QuranColors.Muted
                            else -> QuranColors.GoldDeep
                        },
                        fontSize = if (entry.isMissed && entry.isToday) 11.5.sp else 13.sp,
                        fontWeight = if (entry.isMissed) FontWeight.SemiBold else FontWeight.Black,
                        maxLines = 2,
                        textAlign = TextAlign.End,
                        lineHeight = if (entry.isMissed && entry.isToday) 16.sp else 18.sp,
                        modifier = Modifier.weight(1.1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun KhatmaLogEncouragementBanner(
    encouragement: KhatmaDailyLogEncouragement,
    streakAtRisk: Boolean,
) {
    val message = when (encouragement) {
        KhatmaDailyLogEncouragement.FreshStart ->
            stringResource(Res.string.khatma_daily_log_encourage_fresh)
        KhatmaDailyLogEncouragement.KeepTodayAlive ->
            stringResource(Res.string.khatma_daily_log_encourage_today)
        KhatmaDailyLogEncouragement.BuildingHabit ->
            stringResource(Res.string.khatma_daily_log_encourage_building)
        KhatmaDailyLogEncouragement.OnARoll ->
            stringResource(Res.string.khatma_daily_log_encourage_roll)
        KhatmaDailyLogEncouragement.Champion ->
            stringResource(Res.string.khatma_daily_log_encourage_champion)
    }
    val colors = if (streakAtRisk) {
        QuranColors.WarnBanner to QuranColors.WarnBannerStroke
    } else {
        QuranColors.PosTile to QuranColors.Stroke
    }
    Text(
        text = message,
        color = if (streakAtRisk) QuranColors.WarnBannerInk else QuranColors.Teal,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 17.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(KhatmaDailyPagesEncourageTag)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.first)
            .border(1.dp, colors.second, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    )
}

@Composable
private fun KhatmaPulseChartLegend() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LegendDot(color = QuranColors.LightTeal)
        Text(
            text = stringResource(Res.string.khatma_daily_log_legend_read),
            color = QuranColors.Muted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp, end = 12.dp),
        )
        LegendDot(color = QuranColors.Track.copy(alpha = 0.9f))
        Text(
            text = stringResource(Res.string.khatma_daily_log_legend_missed),
            color = QuranColors.Muted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@Composable
private fun LegendDot(color: Color) {
    Box(
        Modifier
            .size(width = 10.dp, height = 6.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(color),
    )
}

@Composable
private fun PulseStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = QuranColors.Ink,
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
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            lineHeight = 13.sp,
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
        )
    }
}

@Composable
private fun KhatmaPagesPulseChart(
    log: KhatmaDailyPagesLogModel,
    modifier: Modifier = Modifier,
) {
    val chartHeight = 76.dp
    val maxPages = log.pulseMaxPages.toFloat().coerceAtLeast(1f)
    val goal = log.dailyGoal
    val missedBar = Color(0xFFD8E4DE)
    val missedTodayBar = QuranColors.WarnBannerStroke.copy(alpha = 0.85f)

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
                        bar.pages > 0 && bar.isToday -> QuranColors.Teal
                        bar.pages > 0 -> QuranColors.LightTeal
                        bar.isToday -> missedTodayBar
                        else -> missedBar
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
                                    .height(4.dp)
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
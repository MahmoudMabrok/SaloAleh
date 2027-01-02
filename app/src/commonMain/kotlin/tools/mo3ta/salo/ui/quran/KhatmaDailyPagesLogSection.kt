package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.KhatmaDailyDayDetail
import tools.mo3ta.salo.domain.KhatmaDailyLogEncouragement
import tools.mo3ta.salo.domain.KhatmaDailyPagesLogModel
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_daily_log_encourage_building
import tools.mo3ta.salo.generated.resources.khatma_daily_log_encourage_champion
import tools.mo3ta.salo.generated.resources.khatma_daily_log_encourage_fresh
import tools.mo3ta.salo.generated.resources.khatma_daily_log_encourage_roll
import tools.mo3ta.salo.generated.resources.khatma_daily_log_encourage_today
import tools.mo3ta.salo.generated.resources.khatma_daily_log_legend_missed
import tools.mo3ta.salo.generated.resources.khatma_daily_log_legend_read
import tools.mo3ta.salo.generated.resources.khatma_daily_log_pages_legacy
import tools.mo3ta.salo.generated.resources.khatma_daily_log_panel_missed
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
internal const val KhatmaDailyPagesDetailTag = "khatma_daily_pages_detail"
internal const val KhatmaDailyPagesEncourageTag = "khatma_daily_pages_encourage"

/** Screenshot / preview only — production uses [KhatmaDailyLogAppearance.Light]. */
internal enum class KhatmaDailyLogAppearance {
    Light,
    Dark,
}

private const val PULSE_BAR_WIDTH_DP = 26
private const val PULSE_TODAY_BAR_WIDTH_DP = 36
private const val PULSE_VISIBLE_BARS = 14
private val PulseChartHorizontalPadding = 16.dp
private val MissedBarRed = Color(0xFFC62828)
private val MissedBarRedSoft = Color(0xFFEF9A9A)

private data class KhatmaDailyLogPalette(
    val posTile: Color,
    val ink: Color,
    val muted: Color,
    val teal: Color,
    val lightTeal: Color,
    val goldDeep: Color,
    val stroke: Color,
    val warnBanner: Color,
    val warnBannerStroke: Color,
    val warnBannerInk: Color,
    val detailFill: Color,
)

private fun KhatmaDailyLogAppearance.palette(): KhatmaDailyLogPalette = when (this) {
    KhatmaDailyLogAppearance.Light -> KhatmaDailyLogPalette(
        posTile = QuranColors.PosTile,
        ink = QuranColors.Ink,
        muted = QuranColors.Muted,
        teal = QuranColors.Teal,
        lightTeal = QuranColors.LightTeal,
        goldDeep = QuranColors.GoldDeep,
        stroke = QuranColors.Stroke,
        warnBanner = QuranColors.WarnBanner,
        warnBannerStroke = QuranColors.WarnBannerStroke,
        warnBannerInk = QuranColors.WarnBannerInk,
        detailFill = Color(0xFFF7FCF9),
    )
    KhatmaDailyLogAppearance.Dark -> KhatmaDailyLogPalette(
        posTile = Color(0xFF1A332B),
        ink = Color(0xFFE8F4EE),
        muted = Color(0xFF94B5A8),
        teal = Color(0xFF5FD4A8),
        lightTeal = Color(0xFF3EAA82),
        goldDeep = Color(0xFFE8C46A),
        stroke = Color(0xFF2D5A48),
        warnBanner = Color(0xFF3A3220),
        warnBannerStroke = Color(0xFF5A4A28),
        warnBannerInk = Color(0xFFF0DCA6),
        detailFill = Color(0xFF142820),
    )
}

@Composable
internal fun KhatmaDailyPagesLogSection(
    log: KhatmaDailyPagesLogModel,
    modifier: Modifier = Modifier,
    appearance: KhatmaDailyLogAppearance = KhatmaDailyLogAppearance.Light,
    /** Robolectric only — production always starts on today. */
    selectedDateForPreview: LocalDate? = null,
) {
    val palette = appearance.palette()
    val defaultDate = log.pulseBars.lastOrNull()?.date
    var selectedDate by remember(log, selectedDateForPreview) {
        mutableStateOf(selectedDateForPreview ?: defaultDate)
    }
    LaunchedEffect(log.pulseBars) {
        if (selectedDateForPreview == null) {
            selectedDate = log.pulseBars.lastOrNull()?.date
        }
    }
    val selectedDetail = selectedDate?.let { log.dayDetails[it] }
    val legacyPagesNote = stringResource(Res.string.khatma_daily_log_pages_legacy)
    val missedPanelNote = stringResource(Res.string.khatma_daily_log_panel_missed)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag(KhatmaDailyPagesLogSectionTag)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.posTile)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(Res.string.khatma_daily_pages_log_title),
                color = palette.ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
            )
            Text(
                text = stringResource(Res.string.khatma_daily_pages_log_subtitle),
                color = palette.muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 16.sp,
            )
        }

        if (log.isEmpty) {
            Text(
                text = stringResource(Res.string.khatma_daily_pages_log_empty),
                color = palette.muted,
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
            palette = palette,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_streak_current),
                value = log.consistency.currentStreakLabel,
                valueColor = if (log.consistency.currentStreakDays > 0) {
                    palette.teal
                } else {
                    palette.ink
                },
                palette = palette,
                modifier = Modifier.weight(1f),
            )
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_streak_longest),
                value = log.consistency.longestStreakLabel,
                palette = palette,
                modifier = Modifier.weight(1f),
            )
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_consistency),
                value = log.consistency.consistencyLabel,
                palette = palette,
                modifier = Modifier.weight(1f),
            )
        }

        KhatmaPagesPulseChart(
            log = log,
            palette = palette,
            selectedDate = selectedDate,
            onSelectDate = { if (selectedDateForPreview == null) selectedDate = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(KhatmaDailyPagesPulseTag),
        )

        if (selectedDetail != null) {
            KhatmaSelectedDayDetailPanel(
                detail = selectedDetail,
                palette = palette,
                legacyPagesNote = legacyPagesNote,
                missedPanelNote = missedPanelNote,
            )
        }

        KhatmaPulseChartLegend(palette = palette)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_best),
                value = log.summary.bestDayLabel,
                palette = palette,
                modifier = Modifier.weight(1f),
            )
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_average),
                value = log.summary.averagePagesLabel,
                palette = palette,
                modifier = Modifier.weight(1f),
            )
            PulseStatChip(
                label = stringResource(Res.string.khatma_pulse_stat_missed),
                value = log.summary.missedDaysLabel,
                valueColor = if (log.summary.missedDaysInWindow > 0) {
                    palette.muted
                } else {
                    palette.ink
                },
                palette = palette,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun KhatmaSelectedDayDetailPanel(
    detail: KhatmaDailyDayDetail,
    palette: KhatmaDailyLogPalette,
    legacyPagesNote: String,
    missedPanelNote: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(KhatmaDailyPagesDetailTag)
            .clip(RoundedCornerShape(10.dp))
            .background(palette.detailFill)
            .border(1.dp, palette.stroke, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = detail.dateLabel,
            color = when {
                detail.isMissed -> MissedBarRed
                detail.isToday -> palette.teal
                else -> palette.ink
            },
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth(),
        )
        if (detail.isMissed) {
            Text(
                text = "💔 $missedPanelNote",
                color = MissedBarRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 17.sp,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                text = detail.pagesCountLabel,
                color = palette.goldDeep,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
            )
            val pagesLine = when {
                detail.hasPageDetail -> detail.pageDetailFull
                detail.pageDetailLegacy -> legacyPagesNote
                else -> null
            }
            if (pagesLine != null) {
                Text(
                    text = pagesLine,
                    color = palette.muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun KhatmaLogEncouragementBanner(
    encouragement: KhatmaDailyLogEncouragement,
    streakAtRisk: Boolean,
    palette: KhatmaDailyLogPalette,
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
        palette.warnBanner to palette.warnBannerStroke
    } else {
        palette.posTile to palette.stroke
    }
    Text(
        text = message,
        color = if (streakAtRisk) palette.warnBannerInk else palette.teal,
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
private fun KhatmaPulseChartLegend(palette: KhatmaDailyLogPalette) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LegendDot(color = palette.lightTeal)
        Text(
            text = stringResource(Res.string.khatma_daily_log_legend_read),
            color = palette.muted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp, end = 12.dp),
        )
        LegendDot(color = MissedBarRed.copy(alpha = 0.75f))
        Text(
            text = stringResource(Res.string.khatma_daily_log_legend_missed),
            color = palette.muted,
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
    palette: KhatmaDailyLogPalette,
    modifier: Modifier = Modifier,
    valueColor: Color = palette.ink,
) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            color = palette.muted,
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

internal fun khatmaPulseBarTestTag(date: LocalDate): String = "khatma_pulse_bar_$date"

private fun pulseBarSlotWidth(isToday: Boolean) =
    if (isToday) PULSE_TODAY_BAR_WIDTH_DP.dp else PULSE_BAR_WIDTH_DP.dp

@Composable
private fun KhatmaPagesPulseChart(
    log: KhatmaDailyPagesLogModel,
    palette: KhatmaDailyLogPalette,
    selectedDate: LocalDate?,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val plotHeight = 52.dp
    val labelRowHeight = 28.dp
    val chartHeight = plotHeight + labelRowHeight + 14.dp
    val maxPages = log.pulseMaxPages.toFloat().coerceAtLeast(1f)
    val goal = log.dailyGoal
    val gap = 3.dp
    val scrollState = rememberScrollState()
    val bars = log.pulseBars

    LaunchedEffect(bars.size) {
        repeat(8) {
            if (scrollState.maxValue > 0) {
                scrollState.scrollTo(scrollState.maxValue)
                return@LaunchedEffect
            }
            delay(32)
        }
        scrollState.scrollTo(scrollState.maxValue)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier = modifier.height(chartHeight)) {
            val barCount = bars.size.coerceAtLeast(1)
            val slotsWidth = bars.fold(0.dp) { acc, bar ->
                acc + pulseBarSlotWidth(bar.isToday)
            } + gap * (barCount - 1).coerceAtLeast(0)
            val contentWidth = PulseChartHorizontalPadding * 2 + slotsWidth
            val needsScroll = barCount > PULSE_VISIBLE_BARS
            val scrollModifier = if (needsScroll) {
                Modifier.horizontalScroll(scrollState)
            } else {
                Modifier.widthIn(max = maxWidth)
            }

            Box(modifier = scrollModifier.fillMaxWidth()) {
                Column(Modifier.width(contentWidth)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(plotHeight + 14.dp),
                    ) {
                        if (goal > 0) {
                            Canvas(Modifier.matchParentSize()) {
                                val plotTop = 14.dp.toPx()
                                val plotBottom = size.height
                                val plotH = plotBottom - plotTop
                                val goalFraction = (goal / maxPages).coerceIn(0f, 1f)
                                val y = plotBottom - plotH * goalFraction
                                val padPx = PulseChartHorizontalPadding.toPx()
                                drawLine(
                                    color = palette.goldDeep.copy(alpha = 0.55f),
                                    start = Offset(padPx, y),
                                    end = Offset(size.width - padPx, y),
                                    strokeWidth = 2f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp)
                                .height(plotHeight),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Spacer(Modifier.width(PulseChartHorizontalPadding))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(gap),
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                bars.forEach { bar ->
                                    val selected = bar.date == selectedDate
                                    val fraction = (bar.pages / maxPages).coerceIn(0f, 1f)
                                    val barColor = when {
                                        bar.pages > 0 && bar.isToday -> palette.teal
                                        bar.pages > 0 -> palette.lightTeal
                                        bar.isToday -> MissedBarRedSoft
                                        else -> MissedBarRed.copy(alpha = 0.35f)
                                    }
                                    val slot = pulseBarSlotWidth(bar.isToday)
                                    Column(
                                        modifier = Modifier
                                            .width(slot)
                                            .clip(RoundedCornerShape(4.dp))
                                            .then(
                                                if (selected) {
                                                    Modifier
                                                        .border(
                                                            2.dp,
                                                            palette.teal,
                                                            RoundedCornerShape(4.dp),
                                                        )
                                                        .background(palette.teal.copy(alpha = 0.12f))
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .semantics { role = Role.Button }
                                            .clickable { onSelectDate(bar.date) }
                                            .testTag(khatmaPulseBarTestTag(bar.date))
                                            .padding(horizontal = 1.dp, vertical = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                    ) {
                                        if (bar.pages > 0) {
                                            Text(
                                                text = bar.pages.toArabicDigits(),
                                                color = palette.ink,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(bottom = 2.dp),
                                            )
                                        }
                                        if (bar.isMissed) {
                                            Text(
                                                text = "💔",
                                                fontSize = 8.sp,
                                                modifier = Modifier.padding(bottom = 1.dp),
                                            )
                                            Box(
                                                Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(barColor),
                                            )
                                        } else {
                                            Box(
                                                Modifier
                                                    .fillMaxWidth()
                                                    .height(
                                                        (plotHeight * fraction.coerceAtLeast(0.12f))
                                                            .coerceAtLeast(8.dp),
                                                    )
                                                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                                    .background(barColor),
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.width(PulseChartHorizontalPadding))
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(labelRowHeight),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Spacer(Modifier.width(PulseChartHorizontalPadding))
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                            bars.forEach { bar ->
                                val selected = bar.date == selectedDate
                                Text(
                                    text = bar.label,
                                    color = when {
                                        bar.isMissed -> MissedBarRed
                                        selected -> palette.teal
                                        else -> palette.muted
                                    },
                                    fontSize = 9.sp,
                                    fontWeight = if (bar.isToday || selected) FontWeight.Black else FontWeight.Bold,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(pulseBarSlotWidth(bar.isToday)),
                                )
                            }
                        }
                        Spacer(Modifier.width(PulseChartHorizontalPadding))
                    }
                }
            }
        }
    }
}
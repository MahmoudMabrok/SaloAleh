@file:OptIn(ExperimentalLayoutApi::class)

package tools.mo3ta.salo.ui.ramadan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.ramadan.ramadanHeatLevel
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.ramadan_calendar_avg_chip
import tools.mo3ta.salo.generated.resources.ramadan_calendar_completed_chip
import tools.mo3ta.salo.generated.resources.ramadan_calendar_heatmap_hint
import tools.mo3ta.salo.generated.resources.ramadan_calendar_khatma_card_sub
import tools.mo3ta.salo.generated.resources.ramadan_calendar_last_ten_body
import tools.mo3ta.salo.generated.resources.ramadan_calendar_last_ten_mark
import tools.mo3ta.salo.generated.resources.ramadan_calendar_last_ten_title
import tools.mo3ta.salo.generated.resources.ramadan_calendar_legend_light
import tools.mo3ta.salo.generated.resources.ramadan_calendar_legend_mid
import tools.mo3ta.salo.generated.resources.ramadan_calendar_legend_strong
import tools.mo3ta.salo.generated.resources.ramadan_calendar_legend_today
import tools.mo3ta.salo.generated.resources.ramadan_calendar_legend_upcoming
import tools.mo3ta.salo.generated.resources.ramadan_calendar_longest_chip
import tools.mo3ta.salo.generated.resources.ramadan_calendar_month_days
import tools.mo3ta.salo.generated.resources.ramadan_calendar_stats_khatma
import tools.mo3ta.salo.generated.resources.ramadan_calendar_streak_card_sub
import tools.mo3ta.salo.generated.resources.ramadan_calendar_streak_card_title
import tools.mo3ta.salo.generated.resources.ramadan_calendar_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_calendar_title
import tools.mo3ta.salo.generated.resources.ramadan_calendar_today_mark
import tools.mo3ta.salo.generated.resources.ramadan_disclaimer
import tools.mo3ta.salo.presentation.ramadan.RamadanCalendarUi

@Composable
internal fun RamadanCalendarBody(data: RamadanCalendarUi, modifier: Modifier = Modifier) {
    val hasScores = data.scores.any { it.score != null }
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = RamadanPalette.Card), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text(stringResource(Res.string.ramadan_calendar_month_days), fontWeight = FontWeight.Bold, color = RamadanPalette.Forest)
                    Text(stringResource(Res.string.ramadan_calendar_heatmap_hint), fontSize = 12.sp, color = RamadanPalette.Muted, modifier = Modifier.padding(top = 4.dp))
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        maxItemsInEachRow = 7,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        data.scores.forEach { day ->
                            HeatDayCell(day, data)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    HeatLegendRow()
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = RamadanPalette.Cream,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RamadanPalette.Gold.copy(alpha = 0.5f)),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                easternizeWesternDigitsIn(
                                    stringResource(Res.string.ramadan_calendar_last_ten_title, formatRamadanNumber(21)),
                                ),
                                fontWeight = FontWeight.Bold,
                                color = RamadanPalette.Forest,
                            )
                            Text(
                                stringResource(Res.string.ramadan_calendar_last_ten_body),
                                fontSize = 12.sp,
                                color = RamadanPalette.Muted,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
        }
        item {
            CalendarWideCard(
                title = stringResource(Res.string.ramadan_calendar_streak_card_title),
                subtitle = stringResource(Res.string.ramadan_calendar_streak_card_sub),
                value = formatRamadanStatOrDashInt(data.streak, hasScores),
            )
        }
        item {
            CalendarWideCard(
                title = stringResource(Res.string.ramadan_calendar_stats_khatma),
                subtitle = easternizeWesternDigitsIn(
                    stringResource(
                        Res.string.ramadan_calendar_khatma_card_sub,
                        data.khatmaPages,
                        data.khatmaTargetPages,
                    ),
                ),
                value = if (data.khatmaPages <= 0) "—" else "${formatRamadanNumber(data.khatmaPercent)}٪",
            )
        }
        item {
            Text(
                stringResource(Res.string.ramadan_disclaimer),
                fontSize = 11.sp,
                color = RamadanPalette.Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
internal fun RamadanCalendarScaffold(data: RamadanCalendarUi, onBack: () -> Unit) {
    val hasScores = data.scores.any { it.score != null }
    Scaffold(containerColor = RamadanPalette.Cream) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            RamadanTopBar(
                title = stringResource(Res.string.ramadan_calendar_title),
                subtitle = easternizeWesternDigitsIn(
                    stringResource(Res.string.ramadan_calendar_subtitle, formatRamadanNumber(data.hijriYear)),
                ),
                onBack = onBack,
                heroExtra = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        RamadanHeroStatChip(
                            stringResource(Res.string.ramadan_calendar_completed_chip),
                            formatRamadanStatOrDashInt(data.completedDays, hasScores),
                            modifier = Modifier.weight(1f),
                        )
                        RamadanHeroStatChip(
                            stringResource(Res.string.ramadan_calendar_longest_chip),
                            formatRamadanStatOrDashInt(data.longestStreak, hasScores),
                            highlightGold = true,
                            modifier = Modifier.weight(1f),
                        )
                        RamadanHeroStatChip(
                            stringResource(Res.string.ramadan_calendar_avg_chip),
                            formatRamadanStatOrDash(data.averageScore, hasScores),
                            modifier = Modifier.weight(1f),
                        )
                    }
                },
            )
            RamadanCalendarBody(data)
        }
    }
}

@Composable
private fun HeatDayCell(day: tools.mo3ta.salo.presentation.ramadan.RamadanDayScores, data: RamadanCalendarUi) {
    val level = ramadanHeatLevel(day.score ?: 0)
    val fill = when (level) {
        0 -> RamadanPalette.Cream
        1 -> RamadanPalette.HeatLow
        2 -> RamadanPalette.HeatMid
        else -> RamadanPalette.HeatHigh
    }
    val isToday = day.dayIndex == data.todayIndex
    val isLastTenStart = day.dayIndex == (data.window.length - 9).coerceAtLeast(1)
    val inLastTen = day.dayIndex >= data.window.length - 9
    val shape = RoundedCornerShape(10.dp)
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Box(
            Modifier
                .size(42.dp)
                .clip(shape)
                .background(fill)
                .border(
                    width = if (isToday) 2.5.dp else 1.dp,
                    color = when {
                        isToday -> RamadanPalette.Gold
                        inLastTen -> RamadanPalette.Gold.copy(alpha = 0.45f)
                        else -> RamadanPalette.Stroke
                    },
                    shape = shape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(formatRamadanNumber(day.dayIndex), fontSize = 13.sp, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal)
        }
        if (isToday) {
            Text(stringResource(Res.string.ramadan_calendar_today_mark), fontSize = 9.sp, color = RamadanPalette.GoldDark)
        } else if (isLastTenStart) {
            Text(stringResource(Res.string.ramadan_calendar_last_ten_mark), fontSize = 9.sp, color = RamadanPalette.GoldDark)
        }
    }
}

@Composable
private fun HeatLegendRow() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        LegendSwatch(RamadanPalette.HeatHigh, stringResource(Res.string.ramadan_calendar_legend_strong))
        LegendSwatch(RamadanPalette.HeatMid, stringResource(Res.string.ramadan_calendar_legend_mid))
        LegendSwatch(RamadanPalette.HeatLow, stringResource(Res.string.ramadan_calendar_legend_light))
        LegendSwatch(RamadanPalette.Gold, stringResource(Res.string.ramadan_calendar_legend_today))
        LegendSwatch(RamadanPalette.Cream, stringResource(Res.string.ramadan_calendar_legend_upcoming), border = RamadanPalette.Stroke)
    }
}

@Composable
private fun LegendSwatch(color: androidx.compose.ui.graphics.Color, label: String, border: androidx.compose.ui.graphics.Color? = null) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
                .then(if (border != null) Modifier.border(1.dp, border, RoundedCornerShape(4.dp)) else Modifier),
        )
        Text(label, fontSize = 8.sp, color = RamadanPalette.Muted, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CalendarWideCard(title: String, subtitle: String, value: String) {
    Card(colors = CardDefaults.cardColors(containerColor = RamadanPalette.Card), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = RamadanPalette.Forest)
                Text(subtitle, fontSize = 12.sp, color = RamadanPalette.Muted, modifier = Modifier.padding(top = 4.dp))
            }
            Text(value, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = RamadanPalette.Forest)
        }
    }
}
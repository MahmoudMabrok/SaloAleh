package tools.mo3ta.salo.ui.ramadan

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.data.ramadan.RamadanReminderType
import tools.mo3ta.salo.domain.ramadan.RamadanDebugOverride
import tools.mo3ta.salo.domain.ramadan.ramadanHeatLevel
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.ramadan_calendar_heatmap_hint
import tools.mo3ta.salo.generated.resources.ramadan_calendar_stats_avg
import tools.mo3ta.salo.generated.resources.ramadan_calendar_stats_khatma
import tools.mo3ta.salo.generated.resources.ramadan_calendar_stats_streak
import tools.mo3ta.salo.generated.resources.ramadan_calendar_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_calendar_title
import tools.mo3ta.salo.generated.resources.ramadan_disclaimer
import tools.mo3ta.salo.generated.resources.ramadan_eid_accept
import tools.mo3ta.salo.generated.resources.ramadan_eid_charity_days
import tools.mo3ta.salo.generated.resources.ramadan_eid_completed_days
import tools.mo3ta.salo.generated.resources.ramadan_eid_khatma_done
import tools.mo3ta.salo.generated.resources.ramadan_eid_longest_streak
import tools.mo3ta.salo.generated.resources.ramadan_eid_pages
import tools.mo3ta.salo.generated.resources.ramadan_eid_share
import tools.mo3ta.salo.generated.resources.ramadan_eid_salawat
import tools.mo3ta.salo.generated.resources.ramadan_eid_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_eid_title
import tools.mo3ta.salo.generated.resources.ramadan_footer_note
import tools.mo3ta.salo.generated.resources.ramadan_rem_last_ten_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_rem_last_ten_title
import tools.mo3ta.salo.generated.resources.ramadan_rem_morning_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_rem_morning_title
import tools.mo3ta.salo.generated.resources.ramadan_rem_suhoor_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_rem_suhoor_title
import tools.mo3ta.salo.generated.resources.ramadan_rem_taraweeh_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_rem_taraweeh_title
import tools.mo3ta.salo.generated.resources.ramadan_rem_zakat_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_rem_zakat_title
import tools.mo3ta.salo.generated.resources.ramadan_rem_evening_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_rem_evening_title
import tools.mo3ta.salo.generated.resources.ramadan_rem_iftar_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_rem_iftar_title
import tools.mo3ta.salo.generated.resources.ramadan_reminders_master
import tools.mo3ta.salo.generated.resources.ramadan_reminders_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_reminders_title
import tools.mo3ta.salo.generated.resources.ramadan_settings_debug
import tools.mo3ta.salo.generated.resources.ramadan_settings_offset
import tools.mo3ta.salo.generated.resources.ramadan_settings_title
import tools.mo3ta.salo.presentation.ramadan.RamadanDiaryViewModel
import tools.mo3ta.salo.ui.shareBitmap

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun RamadanCalendarScreen(viewModel: RamadanDiaryViewModel, onBack: () -> Unit) {
    val calendar by viewModel.calendar.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    val data = calendar ?: return
    Scaffold(
        topBar = {
            RamadanTopBar(
                title = stringResource(Res.string.ramadan_calendar_title),
                subtitle = stringResource(Res.string.ramadan_calendar_subtitle),
                onBack = onBack,
            )
        },
        containerColor = RamadanPalette.Cream,
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = RamadanPalette.Card)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(stringResource(Res.string.ramadan_calendar_heatmap_hint), fontSize = 12.sp, color = RamadanPalette.Muted)
                        Spacer(Modifier.height(12.dp))
                        FlowRow(maxItemsInEachRow = 7, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            data.scores.forEach { day ->
                                val level = ramadanHeatLevel(day.score ?: 0)
                                val color = when (level) {
                                    0 -> RamadanPalette.Cream
                                    1 -> RamadanPalette.HeatLow
                                    2 -> RamadanPalette.HeatMid
                                    else -> RamadanPalette.HeatHigh
                                }
                                val isToday = day.dayIndex == data.todayIndex
                                val isLastTen = day.dayIndex >= data.window.length - 9
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            width = if (isToday) 2.dp else 1.dp,
                                            color = when {
                                                isToday -> RamadanPalette.Gold
                                                isLastTen -> RamadanPalette.Gold.copy(alpha = 0.45f)
                                                else -> RamadanPalette.Stroke
                                            },
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(formatRamadanNumber(day.dayIndex), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard(
                        stringResource(Res.string.ramadan_calendar_stats_streak),
                        formatRamadanNumber(data.streak),
                        Modifier.weight(1f),
                    )
                    StatCard(
                        stringResource(Res.string.ramadan_calendar_stats_avg),
                        formatRamadanDecimal(data.averageScore),
                        Modifier.weight(1f),
                    )
                    StatCard(
                        stringResource(Res.string.ramadan_calendar_stats_khatma),
                        "${formatRamadanNumber(data.khatmaPercent)}٪",
                        Modifier.weight(1f),
                    )
                }
            }
            item {
                Text(stringResource(Res.string.ramadan_footer_note), fontSize = 11.sp, color = RamadanPalette.Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = RamadanPalette.Card)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 11.sp, color = RamadanPalette.Muted, textAlign = TextAlign.Center)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = RamadanPalette.Forest)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RamadanRemindersScreen(viewModel: RamadanDiaryViewModel, onBack: () -> Unit) {
    val ui by viewModel.reminders.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            RamadanTopBar(
                title = stringResource(Res.string.ramadan_reminders_title),
                subtitle = stringResource(Res.string.ramadan_reminders_subtitle),
                onBack = onBack,
            )
        },
        containerColor = RamadanPalette.Cream,
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = RamadanPalette.Card)) {
                    Row(Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(Res.string.ramadan_reminders_master))
                        Switch(checked = ui.masterEnabled, onCheckedChange = viewModel::setRemindersMaster, colors = SwitchDefaults.colors(checkedTrackColor = RamadanPalette.Teal))
                    }
                }
            }
            ui.items.forEachIndexed { index, row ->
                val type = RamadanReminderType.entries[index]
                item {
                    val (title, subtitle) = reminderCopy(type)
                    Card(colors = CardDefaults.cardColors(containerColor = RamadanPalette.Card)) {
                        Column(Modifier.padding(14.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(title, fontWeight = FontWeight.SemiBold)
                                    Text(subtitle, fontSize = 12.sp, color = RamadanPalette.Muted)
                                }
                                Switch(
                                    checked = row.enabled,
                                    onCheckedChange = { enabled ->
                                        viewModel.setReminder(type, enabled, row.hour, row.minute)
                                    },
                                    colors = SwitchDefaults.colors(checkedTrackColor = RamadanPalette.Teal),
                                )
                            }
                            TextButton(onClick = {
                                val nextHour = (row.hour + 1) % 24
                                viewModel.setReminder(type, row.enabled, nextHour, row.minute)
                            }) {
                                Text("${formatRamadanNumber(row.hour)}:${formatRamadanNumber(row.minute)}")
                            }
                        }
                    }
                }
            }
            item {
                Text(stringResource(Res.string.ramadan_disclaimer), fontSize = 11.sp, color = RamadanPalette.Muted)
            }
        }
    }
}

@Composable
private fun reminderCopy(type: RamadanReminderType): Pair<String, String> = when (type) {
    RamadanReminderType.Suhoor -> stringResource(Res.string.ramadan_rem_suhoor_title) to stringResource(Res.string.ramadan_rem_suhoor_subtitle)
    RamadanReminderType.Iftar -> stringResource(Res.string.ramadan_rem_iftar_title) to stringResource(Res.string.ramadan_rem_iftar_subtitle)
    RamadanReminderType.MorningAdhkar -> stringResource(Res.string.ramadan_rem_morning_title) to stringResource(Res.string.ramadan_rem_morning_subtitle)
    RamadanReminderType.EveningAdhkar -> stringResource(Res.string.ramadan_rem_evening_title) to stringResource(Res.string.ramadan_rem_evening_subtitle)
    RamadanReminderType.Taraweeh -> stringResource(Res.string.ramadan_rem_taraweeh_title) to stringResource(Res.string.ramadan_rem_taraweeh_subtitle)
    RamadanReminderType.LastTen -> stringResource(Res.string.ramadan_rem_last_ten_title) to stringResource(Res.string.ramadan_rem_last_ten_subtitle)
    RamadanReminderType.ZakatFitr -> stringResource(Res.string.ramadan_rem_zakat_title) to stringResource(Res.string.ramadan_rem_zakat_subtitle)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RamadanSettingsScreen(viewModel: RamadanDiaryViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            RamadanTopBar(
                title = stringResource(Res.string.ramadan_settings_title),
                subtitle = stringResource(Res.string.ramadan_settings_offset),
                onBack = onBack,
            )
        },
        containerColor = RamadanPalette.Cream,
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(Res.string.ramadan_settings_offset), fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(-1, 0, 1).forEach { offset ->
                    FilterChip(
                        selected = settings.offsetDays == offset && settings.explicitStart == null,
                        onClick = { viewModel.setStartOffset(offset) },
                        label = {
                            Text(
                                when (offset) {
                                    -1 -> "−١ يوم"
                                    1 -> "+١ يوم"
                                    else -> "٠ رسمي"
                                },
                            )
                        },
                    )
                }
            }
            Text(stringResource(Res.string.ramadan_settings_debug), fontWeight = FontWeight.Bold)
            RamadanDebugOverride.entries.forEach { entry ->
                FilterChip(
                    selected = settings.debugOverrideOrdinal == entry.ordinal,
                    onClick = { viewModel.setDebugOverride(entry.ordinal) },
                    label = { Text(entry.name) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RamadanEidScreen(viewModel: RamadanDiaryViewModel, onBack: () -> Unit) {
    val eid by viewModel.eid.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    val data = eid ?: return
    var capturing by remember { mutableStateOf(false) }
    val graphicsLayer = rememberGraphicsLayer()
    Scaffold(
        topBar = {
            RamadanTopBar(
                title = stringResource(Res.string.ramadan_eid_title),
                subtitle = stringResource(Res.string.ramadan_eid_subtitle),
                onBack = onBack,
            )
        },
        containerColor = RamadanPalette.ForestDeep,
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        graphicsLayer.record { this@drawWithContent.drawContent() }
                        drawContent()
                    },
            ) {
                RamadanEidShareCard(data)
            }
            LaunchedEffect(capturing) {
                if (!capturing) return@LaunchedEffect
                withFrameMillis { }
                shareBitmap(graphicsLayer.toImageBitmap())
                capturing = false
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { capturing = true },
                    colors = ButtonDefaults.buttonColors(containerColor = RamadanPalette.Gold, contentColor = RamadanPalette.ForestDeep),
                ) {
                    Text(stringResource(Res.string.ramadan_eid_share))
                }
            }
        }
    }
}

@Composable
private fun RamadanEidShareCard(data: tools.mo3ta.salo.presentation.ramadan.RamadanEidUi) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = RamadanPalette.Cream),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(Res.string.ramadan_eid_accept), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = RamadanPalette.Forest)
            Text(stringResource(Res.string.ramadan_eid_subtitle), textAlign = TextAlign.Center, color = RamadanPalette.Muted)
            Text(
                formatRamadanNumber(data.completedDays),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = RamadanPalette.Forest,
            )
            Text(stringResource(Res.string.ramadan_eid_completed_days))
            if (data.khatmaDone) {
                Text(stringResource(Res.string.ramadan_eid_khatma_done), color = RamadanPalette.Teal, fontWeight = FontWeight.SemiBold)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniStat(stringResource(Res.string.ramadan_eid_pages), formatRamadanNumber(data.pagesRead), Modifier.weight(1f))
                MiniStat(stringResource(Res.string.ramadan_eid_longest_streak), formatRamadanNumber(data.longestStreak), Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniStat(stringResource(Res.string.ramadan_eid_charity_days), formatRamadanNumber(data.charityDays), Modifier.weight(1f))
                MiniStat(stringResource(Res.string.ramadan_eid_salawat), formatRamadanNumber(data.salawatMonth.toInt()), Modifier.weight(1f))
            }
            Text(stringResource(Res.string.ramadan_disclaimer), fontSize = 10.sp, color = RamadanPalette.Muted)
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = RamadanPalette.Gold.copy(alpha = 0.15f)) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 11.sp, textAlign = TextAlign.Center)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import tools.mo3ta.salo.ui.isDebugBuild
import tools.mo3ta.salo.ui.shareBitmap
import tools.mo3ta.salo.generated.resources.ramadan_settings_offset_before
import tools.mo3ta.salo.generated.resources.ramadan_settings_offset_official
import tools.mo3ta.salo.generated.resources.ramadan_settings_offset_after
import tools.mo3ta.salo.generated.resources.ramadan_settings_first_start
import tools.mo3ta.salo.generated.resources.ramadan_settings_offset_help
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.ramadan.RamadanSuhoorLeadMinutes
import tools.mo3ta.salo.domain.ramadan.formatPrayerClock
import tools.mo3ta.salo.ui.ramadan.easternizeWesternDigitsIn
import tools.mo3ta.salo.generated.resources.ramadan_reminders_prayer_card
import tools.mo3ta.salo.generated.resources.ramadan_reminders_suhoor_at
import tools.mo3ta.salo.generated.resources.ramadan_reminders_fajr_at
import tools.mo3ta.salo.generated.resources.ramadan_reminders_iftar_at
import tools.mo3ta.salo.generated.resources.ramadan_reminders_scheduled
import tools.mo3ta.salo.generated.resources.ramadan_reminders_prayer_linked
import tools.mo3ta.salo.generated.resources.ramadan_settings_city
import tools.mo3ta.salo.generated.resources.ramadan_settings_suhoor_lead
import tools.mo3ta.salo.generated.resources.ramadan_settings_calculation
import tools.mo3ta.salo.generated.resources.ramadan_settings_community
import tools.mo3ta.salo.generated.resources.ramadan_settings_community_help
import tools.mo3ta.salo.generated.resources.ramadan_community_opt_in
import tools.mo3ta.salo.generated.resources.ramadan_suhoor_lead_minutes
import tools.mo3ta.salo.domain.ramadan.RamadanYearSummary
import tools.mo3ta.salo.generated.resources.ramadan_history_empty
import tools.mo3ta.salo.generated.resources.ramadan_history_empty_title
import tools.mo3ta.salo.generated.resources.ramadan_history_khatma_no
import tools.mo3ta.salo.generated.resources.ramadan_history_khatma_yes
import tools.mo3ta.salo.generated.resources.ramadan_history_stat_avg
import tools.mo3ta.salo.generated.resources.ramadan_history_stat_days
import tools.mo3ta.salo.generated.resources.ramadan_history_stat_days_value
import tools.mo3ta.salo.generated.resources.ramadan_history_stat_khatma
import tools.mo3ta.salo.generated.resources.ramadan_history_stat_missing
import tools.mo3ta.salo.generated.resources.ramadan_history_stat_streak
import tools.mo3ta.salo.generated.resources.ramadan_history_title
import tools.mo3ta.salo.generated.resources.ramadan_history_year_title
import kotlin.math.roundToInt
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun RamadanCalendarScreen(viewModel: RamadanDiaryViewModel, onBack: () -> Unit) {
    val calendar by viewModel.calendar.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    val data = calendar ?: return
    RamadanCalendarScaffold(data = data, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RamadanRemindersScreen(viewModel: RamadanDiaryViewModel, onBack: () -> Unit) {
    val ui by viewModel.reminders.collectAsStateWithLifecycle()
    Scaffold(containerColor = RamadanPalette.Cream) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            RamadanTopBar(
                title = stringResource(Res.string.ramadan_reminders_title),
                subtitle = stringResource(Res.string.ramadan_reminders_subtitle),
                onBack = onBack,
            )
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = RamadanPalette.Card)) {
                    Row(Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(Res.string.ramadan_reminders_master))
                        RamadanGreenSwitch(checked = ui.masterEnabled, onCheckedChange = viewModel::setRemindersMaster)
                    }
                }
            }
            ui.prayerTimes?.let { times ->
                item {
                    RamadanPrayerTimesTodayCard(
                        cityName = ui.prayerCityName,
                        times = times,
                        suhoorLeadMinutes = ui.suhoorLeadMinutes,
                    )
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
                                RamadanGreenSwitch(
                                    checked = row.enabled,
                                    onCheckedChange = { enabled ->
                                        viewModel.setReminder(type, enabled, row.hour, row.minute)
                                    },
                                )
                            }
                            val displayHour = row.scheduledHour ?: row.hour
                            val displayMinute = row.scheduledMinute ?: row.minute
                            TextButton(onClick = {
                                if (!row.prayerLinked) {
                                    val nextHour = (row.hour + 1) % 24
                                    viewModel.setReminder(type, row.enabled, nextHour, row.minute)
                                }
                            }) {
                                Text(
                                    easternizeWesternDigitsIn(
                                        stringResource(
                                            Res.string.ramadan_reminders_scheduled,
                                            "${formatRamadanNumber(displayHour)}:${formatRamadanNumber(displayMinute)}",
                                        ),
                                    ),
                                )
                            }
                            if (row.prayerLinked) {
                                Text(
                                    stringResource(Res.string.ramadan_reminders_prayer_linked),
                                    fontSize = 11.sp,
                                    color = RamadanPalette.Teal,
                                )
                            }
                        }
                    }
                }
            }
            item {
                Text(
                    stringResource(Res.string.ramadan_disclaimer),
                    Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp),
                    fontSize = 11.sp,
                    color = RamadanPalette.Muted,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp,
                )
            }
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun RamadanSettingsScreen(viewModel: RamadanDiaryViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    Scaffold(containerColor = RamadanPalette.Cream) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            RamadanTopBar(
                title = stringResource(Res.string.ramadan_settings_title),
                subtitle = stringResource(Res.string.ramadan_settings_offset),
                onBack = onBack,
            )
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(stringResource(Res.string.ramadan_settings_offset), fontWeight = FontWeight.Bold, color = RamadanPalette.Forest)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RamadanOffsetSegment(
                        label = stringResource(Res.string.ramadan_settings_offset_before),
                        selected = settings.offsetDays == -1 && settings.explicitStart == null,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setStartOffset(-1) },
                    )
                    RamadanOffsetSegment(
                        label = stringResource(Res.string.ramadan_settings_offset_official),
                        selected = settings.offsetDays == 0 && settings.explicitStart == null,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setStartOffset(0) },
                    )
                    RamadanOffsetSegment(
                        label = stringResource(Res.string.ramadan_settings_offset_after),
                        selected = settings.offsetDays == 1 && settings.explicitStart == null,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setStartOffset(1) },
                    )
                }
                Text(stringResource(Res.string.ramadan_settings_offset_help), fontSize = 13.sp, color = RamadanPalette.Muted, lineHeight = 18.sp)
                settings.adjustedStart?.let { start ->
                    Text(
                        easternizeWesternDigitsIn(stringResource(Res.string.ramadan_settings_first_start, formatSettingsDate(start))),
                        fontWeight = FontWeight.SemiBold,
                        color = RamadanPalette.Teal,
                    )
                }
                Text(stringResource(Res.string.ramadan_settings_city), fontWeight = FontWeight.Bold, color = RamadanPalette.Forest)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    viewModel.prayerCities().forEach { city ->
                        RamadanOffsetSegment(
                            label = city.nameAr,
                            selected = settings.prayerCityId == city.id,
                            onClick = { viewModel.setPrayerCity(city.id) },
                        )
                    }
                }
                Text(stringResource(Res.string.ramadan_settings_calculation), fontSize = 12.sp, color = RamadanPalette.Muted)
                Text(stringResource(Res.string.ramadan_settings_suhoor_lead), fontWeight = FontWeight.Bold, color = RamadanPalette.Forest)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RamadanSuhoorLeadMinutes.entries.forEach { lead ->
                        RamadanOffsetSegment(
                            label = stringResource(Res.string.ramadan_suhoor_lead_minutes, lead.minutes),
                            selected = settings.suhoorLeadMinutes == lead.minutes,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.setSuhoorLeadMinutes(lead.minutes) },
                        )
                    }
                }
                if (settings.communityCounterEnabled) {
                    Text(stringResource(Res.string.ramadan_settings_community), fontWeight = FontWeight.Bold, color = RamadanPalette.Forest)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(Res.string.ramadan_community_opt_in))
                            Text(stringResource(Res.string.ramadan_settings_community_help), fontSize = 12.sp, color = RamadanPalette.Muted)
                        }
                        RamadanGreenSwitch(
                            checked = settings.communityOptIn,
                            onCheckedChange = viewModel::setCommunityOptIn,
                        )
                    }
                }
                if (settings.remoteManualWindow) {
                    Text(stringResource(Res.string.ramadan_settings_calculation), fontSize = 12.sp, color = RamadanPalette.Teal)
                }
                if (isDebugBuild()) {
                    Text(stringResource(Res.string.ramadan_settings_debug), fontWeight = FontWeight.Bold, color = RamadanPalette.Forest)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RamadanDebugOverride.entries.forEach { entry ->
                            RamadanOffsetSegment(
                                label = ramadanDebugLabel(entry),
                                selected = settings.debugOverrideOrdinal == entry.ordinal,
                                onClick = { viewModel.setDebugOverride(entry.ordinal) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RamadanOffsetSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) RamadanPalette.TealMuted else RamadanPalette.Card,
        border = BorderStroke(1.dp, if (selected) RamadanPalette.Teal else RamadanPalette.Stroke),
    ) {
        Text(
            label,
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            textAlign = TextAlign.Center,
            color = if (selected) RamadanPalette.Teal else RamadanPalette.Forest,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp,
        )
    }
}

private fun formatSettingsDate(date: LocalDate): String =
    "${date.year}-${date.monthNumber.toString().padStart(2, '0')}-${date.dayOfMonth.toString().padStart(2, '0')}"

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RamadanHistoryScreen(viewModel: RamadanDiaryViewModel, onBack: () -> Unit) {
    val history by viewModel.history.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    Scaffold(containerColor = RamadanPalette.Cream) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            RamadanTopBar(
                title = stringResource(Res.string.ramadan_history_title),
                subtitle = stringResource(Res.string.ramadan_footer_note),
                onBack = onBack,
            )
            if (history.entries.isEmpty()) {
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = RamadanPalette.Gold.copy(alpha = 0.2f),
                        modifier = Modifier.size(72.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("📖", fontSize = 32.sp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        stringResource(Res.string.ramadan_history_empty_title),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = RamadanPalette.Forest,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(Res.string.ramadan_history_empty),
                        color = RamadanPalette.Muted,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(history.entries) { entry ->
                        RamadanYearHistoryCard(entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun RamadanYearHistoryCard(entry: RamadanYearSummary) {
    val khatmaValue = stringResource(
        if (entry.khatmaDone) Res.string.ramadan_history_khatma_yes else Res.string.ramadan_history_khatma_no,
    )
    val daysValue = easternizeWesternDigitsIn(
        stringResource(
            Res.string.ramadan_history_stat_days_value,
            formatRamadanNumber(entry.completedProgramDays),
            formatRamadanNumber(entry.ramadanLength),
        ),
    )
    val avgValue = formatHistoryAverage(entry.averageDailyScore)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = RamadanPalette.Card),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, RamadanPalette.Gold.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                easternizeWesternDigitsIn(stringResource(Res.string.ramadan_history_year_title, formatRamadanNumber(entry.hijriYear))),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = RamadanPalette.Forest,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniStat(stringResource(Res.string.ramadan_history_stat_days), daysValue, Modifier.weight(1f))
                MiniStat(
                    stringResource(Res.string.ramadan_history_stat_streak),
                    formatRamadanNumber(entry.longestStreak),
                    Modifier.weight(1f),
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniStat(stringResource(Res.string.ramadan_history_stat_khatma), khatmaValue, Modifier.weight(1f))
                MiniStat(stringResource(Res.string.ramadan_history_stat_avg), avgValue, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun formatHistoryAverage(score: Double?): String {
    if (score == null) {
        return stringResource(Res.string.ramadan_history_stat_missing)
    }
    val tenths = (score * 10).roundToInt()
    val whole = tenths / 10
    val frac = tenths % 10
    val western = if (frac == 0) "$whole" else "$whole.$frac"
    return easternizeWesternDigitsIn(western)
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
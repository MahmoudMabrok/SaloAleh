@file:OptIn(ExperimentalMaterial3Api::class)

package tools.mo3ta.salo.ui.ramadan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.data.ramadan.RamadanReminderType
import tools.mo3ta.salo.domain.ramadan.RamadanCoreDeed
import tools.mo3ta.salo.domain.ramadan.RamadanDebugOverride
import tools.mo3ta.salo.domain.ramadan.RamadanExtraDeed
import tools.mo3ta.salo.domain.ramadan.RamadanSectionPhase
import tools.mo3ta.salo.domain.ramadan.ramadanHeatLevel
import tools.mo3ta.salo.domain.ramadan.ramadanScorePercent
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.ramadan_adhkar_after
import tools.mo3ta.salo.generated.resources.ramadan_adhkar_evening
import tools.mo3ta.salo.generated.resources.ramadan_adhkar_morning
import tools.mo3ta.salo.generated.resources.ramadan_adhkar_section
import tools.mo3ta.salo.generated.resources.ramadan_calendar_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_calendar_title
import tools.mo3ta.salo.generated.resources.ramadan_charity_label
import tools.mo3ta.salo.generated.resources.ramadan_disclaimer
import tools.mo3ta.salo.generated.resources.ramadan_eid_share
import tools.mo3ta.salo.generated.resources.ramadan_entry_body
import tools.mo3ta.salo.generated.resources.ramadan_entry_title
import tools.mo3ta.salo.generated.resources.ramadan_footer_note
import tools.mo3ta.salo.generated.resources.ramadan_good_deeds_section
import tools.mo3ta.salo.generated.resources.ramadan_iftar_guest
import tools.mo3ta.salo.generated.resources.ramadan_khatma_chip
import tools.mo3ta.salo.generated.resources.ramadan_khatma_pages_left
import tools.mo3ta.salo.generated.resources.ramadan_khatma_preset
import tools.mo3ta.salo.generated.resources.ramadan_khatma_section
import tools.mo3ta.salo.generated.resources.ramadan_khatma_today_portion
import tools.mo3ta.salo.generated.resources.ramadan_kinship
import tools.mo3ta.salo.generated.resources.ramadan_nav_calendar
import tools.mo3ta.salo.generated.resources.ramadan_nav_reminders
import tools.mo3ta.salo.generated.resources.ramadan_prayer_asr
import tools.mo3ta.salo.generated.resources.ramadan_prayer_dhuhr
import tools.mo3ta.salo.generated.resources.ramadan_prayer_fajr
import tools.mo3ta.salo.generated.resources.ramadan_prayer_isha
import tools.mo3ta.salo.generated.resources.ramadan_prayer_maghrib
import tools.mo3ta.salo.generated.resources.ramadan_prayers_section
import tools.mo3ta.salo.generated.resources.ramadan_progress_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_progress_title
import tools.mo3ta.salo.generated.resources.ramadan_reminders_master
import tools.mo3ta.salo.generated.resources.ramadan_reminders_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_reminders_title
import tools.mo3ta.salo.generated.resources.ramadan_score_of
import tools.mo3ta.salo.generated.resources.ramadan_settings_debug
import tools.mo3ta.salo.generated.resources.ramadan_settings_offset
import tools.mo3ta.salo.generated.resources.ramadan_settings_title
import tools.mo3ta.salo.generated.resources.ramadan_start_prompt_body
import tools.mo3ta.salo.generated.resources.ramadan_start_prompt_title
import tools.mo3ta.salo.generated.resources.ramadan_start_prompt_dismiss
import tools.mo3ta.salo.generated.resources.ramadan_streak_chip
import tools.mo3ta.salo.generated.resources.ramadan_suhoor
import tools.mo3ta.salo.generated.resources.ramadan_taraweeh
import tools.mo3ta.salo.generated.resources.ramadan_taraweeh_hint
import tools.mo3ta.salo.generated.resources.ramadan_today_header
import tools.mo3ta.salo.generated.resources.ramadan_title
import org.jetbrains.compose.resources.StringResource
import tools.mo3ta.salo.presentation.ramadan.RamadanDiaryViewModel
import tools.mo3ta.salo.presentation.ramadan.coreDeedDone
import tools.mo3ta.salo.ui.PlatformBackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke

private enum class RamadanRoute { Today, Calendar, Reminders, Settings, Eid, Prep }

@Composable
fun RamadanDiaryHost(onBack: () -> Unit) {
    val viewModel: RamadanDiaryViewModel = koinViewModel()
    val today by viewModel.today.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    var route by remember {
        mutableStateOf(
            if (today.sectionPhase is RamadanSectionPhase.Eid) RamadanRoute.Eid else RamadanRoute.Today,
        )
    }
    PlatformBackHandler(enabled = true) {
        if (route == RamadanRoute.Today) onBack() else route = RamadanRoute.Today
    }
  when (route) {
        RamadanRoute.Today -> RamadanTodayScreen(
            viewModel = viewModel,
            onBack = onBack,
            onOpenCalendar = { route = RamadanRoute.Calendar },
            onOpenReminders = { route = RamadanRoute.Reminders },
            onOpenSettings = { route = RamadanRoute.Settings },
            onOpenEid = { route = RamadanRoute.Eid },
            onOpenPrep = { route = RamadanRoute.Prep },
        )
        RamadanRoute.Prep -> RamadanPrepHost(onBack = { route = RamadanRoute.Today })
        RamadanRoute.Calendar -> RamadanCalendarScreen(viewModel = viewModel, onBack = { route = RamadanRoute.Today })
        RamadanRoute.Reminders -> RamadanRemindersScreen(viewModel = viewModel, onBack = { route = RamadanRoute.Today })
        RamadanRoute.Settings -> RamadanSettingsScreen(viewModel = viewModel, onBack = { route = RamadanRoute.Today })
        RamadanRoute.Eid -> RamadanEidScreen(viewModel = viewModel, onBack = { route = RamadanRoute.Today })
    }
}

@Composable
fun RamadanChallengesEntryCard(onOpen: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        colors = CardDefaults.cardColors(containerColor = RamadanPalette.Forest),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("☪", fontSize = 28.sp, color = RamadanPalette.Gold)
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(Res.string.ramadan_entry_title),
                    color = RamadanPalette.Cream,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
                Text(
                    stringResource(Res.string.ramadan_entry_body),
                    color = RamadanPalette.Cream.copy(alpha = 0.75f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RamadanTodayScreen(
    viewModel: RamadanDiaryViewModel,
    onBack: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenEid: () -> Unit,
    onOpenPrep: () -> Unit,
) {
    val ui by viewModel.today.collectAsStateWithLifecycle()
    val phase = ui.sectionPhase
    if (phase is RamadanSectionPhase.Eid) {
        LaunchedEffect(Unit) { onOpenEid() }
    }
    if (ui.showStartDayPrompt) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissStartDayPrompt() },
            title = { Text(stringResource(Res.string.ramadan_start_prompt_title)) },
            text = { Text(stringResource(Res.string.ramadan_start_prompt_body)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.dismissStartDayPrompt()
                    onOpenSettings()
                }) { Text(stringResource(Res.string.ramadan_settings_title)) }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissStartDayPrompt() }) {
                    Text(stringResource(Res.string.ramadan_start_prompt_dismiss))
                }
            },
        )
    }
    val dayOfRamadan = (phase as? RamadanSectionPhase.Ramadan)?.dayOfMonth ?: 1
    val monthLen = (phase as? RamadanSectionPhase.Ramadan)?.length ?: 30
    Scaffold(
        topBar = {
            RamadanTopBar(
                title = stringResource(Res.string.ramadan_title),
                subtitle = stringResource(
                    Res.string.ramadan_today_header,
                    formatRamadanNumber(dayOfRamadan),
                    formatRamadanNumber(monthLen),
                ),
                onBack = onBack,
                onSettings = onOpenSettings,
            )
        },
        containerColor = RamadanPalette.Cream,
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                RamadanProgressCard(
                    score = ui.score,
                    streak = ui.streak,
                    onKhatmaChip = { viewModel.applyRamadanKhatmaPreset() },
                )
            }
            if (ui.showPrepLink) {
                item {
                    RamadanPrepLinkRow(onOpen = onOpenPrep)
                }
            }
            item {
                SectionCard(title = stringResource(Res.string.ramadan_prayers_section)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrayerChip(RamadanCoreDeed.Fajr, Res.string.ramadan_prayer_fajr, ui.coreMask, viewModel::toggleCore)
                        PrayerChip(RamadanCoreDeed.Dhuhr, Res.string.ramadan_prayer_dhuhr, ui.coreMask, viewModel::toggleCore)
                        PrayerChip(RamadanCoreDeed.Asr, Res.string.ramadan_prayer_asr, ui.coreMask, viewModel::toggleCore)
                        PrayerChip(RamadanCoreDeed.Maghrib, Res.string.ramadan_prayer_maghrib, ui.coreMask, viewModel::toggleCore)
                        PrayerChip(RamadanCoreDeed.Isha, Res.string.ramadan_prayer_isha, ui.coreMask, viewModel::toggleCore)
                    }
                    Spacer(Modifier.height(10.dp))
                    TaraweehRow(
                        checked = ui.extraMask and (1 shl RamadanExtraDeed.Taraweeh.ordinal) != 0,
                        onToggle = { viewModel.toggleExtra(RamadanExtraDeed.Taraweeh) },
                    )
                }
            }
            item {
                SectionCard(title = stringResource(Res.string.ramadan_adhkar_section)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdhkarTile(
                            stringResource(Res.string.ramadan_adhkar_morning),
                            ui.coreMask.coreDeedDone(RamadanCoreDeed.MorningAdhkar),
                            Modifier.weight(1f),
                        ) { viewModel.toggleCore(RamadanCoreDeed.MorningAdhkar) }
                        AdhkarTile(
                            stringResource(Res.string.ramadan_adhkar_evening),
                            ui.coreMask.coreDeedDone(RamadanCoreDeed.EveningAdhkar),
                            Modifier.weight(1f),
                        ) { viewModel.toggleCore(RamadanCoreDeed.EveningAdhkar) }
                        AdhkarTile(
                            stringResource(Res.string.ramadan_adhkar_after),
                            ui.coreMask.coreDeedDone(RamadanCoreDeed.AfterPrayerAdhkar),
                            Modifier.weight(1f),
                        ) { viewModel.toggleCore(RamadanCoreDeed.AfterPrayerAdhkar) }
                    }
                }
            }
            item {
                SectionCard(title = stringResource(Res.string.ramadan_khatma_section)) {
                    Text(
                        stringResource(
                            Res.string.ramadan_khatma_pages_left,
                            formatRamadanNumber(ui.khatma.todayProgress),
                            formatRamadanNumber(ui.khatma.dailyTarget),
                        ),
                        color = RamadanPalette.Muted,
                        fontSize = 13.sp,
                    )
                    LinearProgressIndicator(
                        progress = { (ui.khatma.todayProgress.toFloat() / ui.khatma.dailyTarget).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        color = RamadanPalette.Teal,
                        trackColor = RamadanPalette.TealMuted,
                    )
                    if (!ui.khatma.hasGoal) {
                        TextButton(onClick = { viewModel.applyRamadanKhatmaPreset() }) {
                            Text(stringResource(Res.string.ramadan_khatma_preset))
                        }
                    }
                    Text(
                        stringResource(
                            Res.string.ramadan_khatma_today_portion,
                            ui.khatma.surahLabel,
                            formatRamadanNumber(ui.khatma.juzLabel.toIntOrNull() ?: 1),
                        ),
                        fontSize = 14.sp,
                        color = RamadanPalette.Forest,
                    )
                }
            }
            item {
                SectionCard(title = stringResource(Res.string.ramadan_charity_label)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(Res.string.ramadan_charity_label), fontSize = 15.sp)
                        Switch(
                            checked = ui.coreMask.coreDeedDone(RamadanCoreDeed.Charity),
                            onCheckedChange = { viewModel.toggleCore(RamadanCoreDeed.Charity) },
                            colors = SwitchDefaults.colors(checkedTrackColor = RamadanPalette.Teal),
                        )
                    }
                }
            }
            item {
                SectionCard(title = stringResource(Res.string.ramadan_good_deeds_section)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DeedTile(stringResource(Res.string.ramadan_suhoor), ui.extraMask and (1 shl RamadanExtraDeed.Suhoor.ordinal) != 0, Modifier.weight(1f)) {
                            viewModel.toggleExtra(RamadanExtraDeed.Suhoor)
                        }
                        DeedTile(stringResource(Res.string.ramadan_kinship), ui.extraMask and (1 shl RamadanExtraDeed.Kinship.ordinal) != 0, Modifier.weight(1f)) {
                            viewModel.toggleExtra(RamadanExtraDeed.Kinship)
                        }
                        DeedTile(stringResource(Res.string.ramadan_iftar_guest), ui.extraMask and (1 shl RamadanExtraDeed.IftarGuest.ordinal) != 0, Modifier.weight(1f)) {
                            viewModel.toggleExtra(RamadanExtraDeed.IftarGuest)
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenReminders,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = RamadanPalette.Gold, contentColor = RamadanPalette.ForestDeep),
                    ) { Text(stringResource(Res.string.ramadan_nav_reminders)) }
                    OutlinedButton(onClick = onOpenCalendar, modifier = Modifier.weight(1f)) {
                        Text(stringResource(Res.string.ramadan_nav_calendar))
                    }
                }
                Text(
                    stringResource(Res.string.ramadan_footer_note),
                    Modifier.padding(top = 12.dp),
                    fontSize = 11.sp,
                    color = RamadanPalette.Muted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun RamadanProgressCard(score: Int, streak: Int, onKhatmaChip: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = RamadanPalette.Card), elevation = CardDefaults.cardElevation(4.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                val pct = ramadanScorePercent(score) / 100f
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 10.dp.toPx()
                    drawArc(
                        color = RamadanPalette.TealMuted,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(stroke, cap = StrokeCap.Round),
                        size = Size(size.width, size.height),
                        topLeft = Offset(stroke / 2, stroke / 2),
                    )
                    drawArc(
                        color = RamadanPalette.Teal,
                        startAngle = -90f,
                        sweepAngle = 360f * pct,
                        useCenter = false,
                        style = Stroke(stroke, cap = StrokeCap.Round),
                        size = Size(size.width - stroke, size.height - stroke),
                        topLeft = Offset(stroke / 2, stroke / 2),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(formatRamadanNumber(score), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = RamadanPalette.Forest)
                    Text(stringResource(Res.string.ramadan_score_of), fontSize = 11.sp, color = RamadanPalette.Muted)
                }
            }
            Column(Modifier.padding(start = 12.dp)) {
                Text(stringResource(Res.string.ramadan_progress_title), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(stringResource(Res.string.ramadan_progress_subtitle), fontSize = 13.sp, color = RamadanPalette.Muted)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = RamadanPalette.Gold.copy(alpha = 0.25f), shape = RoundedCornerShape(20.dp)) {
                        Text(
                            stringResource(Res.string.ramadan_streak_chip, formatRamadanNumber(streak)),
                            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            color = RamadanPalette.Forest,
                        )
                    }
                    Surface(
                        modifier = Modifier.clickable(onClick = onKhatmaChip),
                        color = RamadanPalette.TealMuted,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, RamadanPalette.Teal),
                    ) {
                        Text(
                            stringResource(Res.string.ramadan_khatma_chip),
                            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            color = RamadanPalette.Teal,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerChip(
    deed: RamadanCoreDeed,
    labelRes: StringResource,
    mask: Int,
    onToggle: (RamadanCoreDeed) -> Unit,
) {
    val done = mask.coreDeedDone(deed)
    Surface(
        onClick = { onToggle(deed) },
        shape = RoundedCornerShape(12.dp),
        color = if (done) RamadanPalette.TealMuted else RamadanPalette.Cream,
        border = BorderStroke(1.dp, if (done) RamadanPalette.Teal else RamadanPalette.Stroke),
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (done) Icon(Icons.Default.Check, null, tint = RamadanPalette.Teal, modifier = Modifier.size(16.dp))
            Text(stringResource(labelRes), fontSize = 13.sp, modifier = Modifier.padding(start = if (done) 4.dp else 0.dp))
        }
    }
}

@Composable
private fun TaraweehRow(checked: Boolean, onToggle: () -> Unit) {
    Surface(
        onClick = onToggle,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = RamadanPalette.Cream,
        border = BorderStroke(1.dp, RamadanPalette.Gold),
    ) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(Res.string.ramadan_taraweeh), fontWeight = FontWeight.SemiBold)
            Text(stringResource(Res.string.ramadan_taraweeh_hint), color = RamadanPalette.Muted, fontSize = 12.sp)
            if (checked) Icon(Icons.Default.Check, null, tint = RamadanPalette.Teal)
        }
    }
}

@Composable
private fun AdhkarTile(label: String, done: Boolean, modifier: Modifier, onClick: () -> Unit) {
    DeedTile(label, done, modifier, onClick)
}

@Composable
private fun DeedTile(label: String, done: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (done) RamadanPalette.TealMuted else RamadanPalette.Cream,
        border = BorderStroke(1.dp, RamadanPalette.Stroke),
    ) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 12.sp, textAlign = TextAlign.Center)
            Text(
                if (done) "تم" else "باقي",
                fontSize = 11.sp,
                color = if (done) RamadanPalette.Teal else RamadanPalette.Muted,
            )
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = RamadanPalette.Card)) {
        Column(Modifier.padding(14.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = RamadanPalette.Forest)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RamadanTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    onSettings: (() -> Unit)? = null,
) {
    TopAppBar(
        title = {
            Column {
                Text(title, color = RamadanPalette.Cream, fontWeight = FontWeight.Bold)
                Text(subtitle, color = RamadanPalette.Cream.copy(alpha = 0.75f), fontSize = 12.sp)
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = RamadanPalette.Cream)
            }
        },
        actions = {
            if (onSettings != null) {
                TextButton(onClick = onSettings) {
                    Text(stringResource(Res.string.ramadan_settings_title), color = RamadanPalette.Gold)
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = RamadanPalette.Forest),
    )
}
@file:OptIn(ExperimentalMaterial3Api::class)

package tools.mo3ta.salo.ui.ramadan

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.rajab.RajabWorksCoachTags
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
import tools.mo3ta.salo.generated.resources.ramadan_entry_prep_caption
import tools.mo3ta.salo.generated.resources.ramadan_entry_title
import tools.mo3ta.salo.generated.resources.ramadan_entry_title_ramadan
import tools.mo3ta.salo.domain.ramadan.opensRamadanPrepOnEntryTap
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
import tools.mo3ta.salo.generated.resources.ramadan_prayers_badge
import tools.mo3ta.salo.generated.resources.ramadan_adhkar_badge
import tools.mo3ta.salo.generated.resources.ramadan_good_deeds_badge
import tools.mo3ta.salo.generated.resources.ramadan_deed_done
import tools.mo3ta.salo.generated.resources.ramadan_deed_remaining
import tools.mo3ta.salo.ui.ramadan.easternizeWesternDigitsIn
import tools.mo3ta.salo.generated.resources.ramadan_suhoor
import tools.mo3ta.salo.generated.resources.ramadan_taraweeh
import tools.mo3ta.salo.generated.resources.ramadan_taraweeh_hint
import tools.mo3ta.salo.generated.resources.ramadan_today_header
import tools.mo3ta.salo.generated.resources.ramadan_title
import tools.mo3ta.salo.generated.resources.ramadan_last_ten_badge
import tools.mo3ta.salo.generated.resources.ramadan_last_ten_section
import tools.mo3ta.salo.generated.resources.ramadan_deed_qiyam
import tools.mo3ta.salo.generated.resources.ramadan_deed_itikaf
import tools.mo3ta.salo.generated.resources.ramadan_deed_laylat_dua
import tools.mo3ta.salo.generated.resources.ramadan_deed_zakat_fitr
import tools.mo3ta.salo.generated.resources.ramadan_adhkar_link_dhikr
import tools.mo3ta.salo.generated.resources.ramadan_adhkar_link_baqiyat
import tools.mo3ta.salo.generated.resources.ramadan_adhkar_link_istighfar
import tools.mo3ta.salo.generated.resources.ramadan_community_chip
import tools.mo3ta.salo.generated.resources.ramadan_nav_history
import tools.mo3ta.salo.generated.resources.ramadan_teaser_badge
import tools.mo3ta.salo.domain.ramadan.ramadanTeaserDaysLeftArabic
import tools.mo3ta.salo.generated.resources.ramadan_teaser_caption_many
import tools.mo3ta.salo.generated.resources.ramadan_teaser_caption_tomorrow
import tools.mo3ta.salo.generated.resources.ramadan_teaser_caption_two
import tools.mo3ta.salo.generated.resources.ramadan_teaser_caption_with_prepare
import tools.mo3ta.salo.generated.resources.ramadan_teaser_prep_chip
import org.jetbrains.compose.resources.StringResource
import tools.mo3ta.salo.presentation.ramadan.RamadanDiaryViewModel
import tools.mo3ta.salo.presentation.ramadan.coreDeedDone
import tools.mo3ta.salo.ui.PlatformBackHandler
import tools.mo3ta.salo.ui.areSystemAnimationsEnabled
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke

private enum class RamadanRoute { Today, Calendar, Reminders, Settings, History, Eid }

@Composable
fun RamadanDiaryHost(
    onBack: () -> Unit,
    onOpenDhikrChallenge: () -> Unit = {},
    onOpenBaqiyatChallenge: () -> Unit = {},
    onOpenIstighfarChallenge: () -> Unit = {},
) {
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
            onOpenHistory = { route = RamadanRoute.History },
            onOpenEid = { route = RamadanRoute.Eid },
            onOpenDhikrChallenge = onOpenDhikrChallenge,
            onOpenBaqiyatChallenge = onOpenBaqiyatChallenge,
            onOpenIstighfarChallenge = onOpenIstighfarChallenge,
        )
        RamadanRoute.Calendar -> RamadanCalendarScreen(viewModel = viewModel, onBack = { route = RamadanRoute.Today })
        RamadanRoute.Reminders -> RamadanRemindersScreen(viewModel = viewModel, onBack = { route = RamadanRoute.Today })
        RamadanRoute.Settings -> RamadanSettingsScreen(viewModel = viewModel, onBack = { route = RamadanRoute.Today })
        RamadanRoute.History -> RamadanHistoryScreen(viewModel = viewModel, onBack = { route = RamadanRoute.Today })
        RamadanRoute.Eid -> RamadanEidScreen(viewModel = viewModel, onBack = { route = RamadanRoute.Today })
    }
}

@Composable
fun RamadanChallengesEntryCard(
    sectionPhase: RamadanSectionPhase,
    onOpenDiary: () -> Unit,
    onOpenPrep: () -> Unit = {},
    teaserDaysUntil: Int? = null,
    modifier: Modifier = Modifier,
) {
    val muted = opensRamadanPrepOnEntryTap(sectionPhase)
    val teaser = muted && teaserDaysUntil != null
    val onOpen = if (muted) onOpenPrep else onOpenDiary
    val shape = RoundedCornerShape(16.dp)
    val shineMotion = ramadanEntryShineMotion(
        animationsEnabled = areSystemAnimationsEnabled(),
    )
    val borderAlpha = 0.55f + shineMotion.glowAlpha * 0.5f
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag(RajabWorksCoachTags.ENTRY_CARD)
            .clickable(onClick = onOpen)
            .clip(shape)
            .border(1.5.dp, RamadanPalette.Gold.copy(alpha = borderAlpha), shape),
    ) {
        // Emerald diagonal wash.
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            RamadanPalette.ForestLight,
                            RamadanPalette.Forest,
                            RamadanPalette.ForestDeep,
                        ),
                    ),
                ),
        )
        RamadanEntryShine(progress = shineMotion.shineProgress)
        // Inner cream frame — the royal double border.
        Box(
            Modifier
                .matchParentSize()
                .padding(5.dp)
                .border(
                    0.75.dp,
                    RamadanPalette.Cream.copy(alpha = 0.45f),
                    RoundedCornerShape(12.dp),
                ),
        )
        RamadanEntryContent(muted = muted, teaser = teaser, teaserDaysUntil = teaserDaysUntil)
    }
}

private data class RamadanEntryShineMotion(
    val glowAlpha: Float,
    val shineProgress: Float,
)

@Composable
private fun ramadanEntryShineMotion(animationsEnabled: Boolean): RamadanEntryShineMotion {
    // Always read both animates so the transition state is unconditionally remembered.
    val infiniteTransition = rememberInfiniteTransition(label = "ramadan_entry_shine")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.38f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )
    val shineProgress by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
    )
    if (!animationsEnabled) {
        // Static resting look (e.g. screenshots, reduce-motion).
        return RamadanEntryShineMotion(
            glowAlpha = 0.59f,
            shineProgress = 0.5f,
        )
    }
    return RamadanEntryShineMotion(glowAlpha = glowAlpha, shineProgress = shineProgress)
}

@Composable
private fun RamadanEntryContent(
    muted: Boolean,
    teaser: Boolean,
    teaserDaysUntil: Int?,
) {
    Row(
        Modifier.padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Ringed crescent medallion.
        Box(
            Modifier
                .size(58.dp)
                .border(
                    1.5.dp,
                    RamadanPalette.Gold,
                    CircleShape,
                )
                .padding(3.dp)
                .border(
                    0.75.dp,
                    RamadanPalette.Cream.copy(alpha = 0.5f),
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "☪",
                fontSize = 28.sp,
                color = RamadanPalette.Gold,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(
                    if (muted) Res.string.ramadan_entry_title else Res.string.ramadan_entry_title_ramadan,
                ),
                color = RamadanPalette.Cream,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
            )
            Text(
                if (teaser) {
                    ramadanTeaserCountdownLine(teaserDaysUntil!!)
                } else {
                    stringResource(
                        if (muted) Res.string.ramadan_entry_prep_caption else Res.string.ramadan_entry_body,
                    )
                },
                color = RamadanPalette.Cream.copy(alpha = 0.75f),
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
            if (teaser) {
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(color = RamadanPalette.Gold, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            stringResource(Res.string.ramadan_teaser_badge),
                            Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RamadanPalette.ForestDeep,
                        )
                    }
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, RamadanPalette.Cream.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            stringResource(Res.string.ramadan_teaser_prep_chip),
                            Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = RamadanPalette.Cream.copy(alpha = 0.92f),
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = RamadanPalette.Cream.copy(alpha = 0.92f),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

/**
 * Diagonal light sweep that runs across the card surface, making it feel shiny.
 * `progress` runs from -0.35 to 1.35 so the band starts and ends fully off-card.
 */
@Composable
private fun RamadanEntryShine(progress: Float) {
    Box(
        Modifier
            .fillMaxSize()
            .drawBehind {
                val bandWidth = size.width * 0.35f
                val bandLeft = progress * size.width - bandWidth
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            RamadanPalette.Cream.copy(alpha = 0.05f),
                            RamadanPalette.Cream.copy(alpha = 0.16f),
                            RamadanPalette.Gold.copy(alpha = 0.12f),
                            Color.Transparent,
                        ),
                        start = Offset(bandLeft, -size.height * 0.35f),
                        end = Offset(bandLeft + bandWidth, size.height * 1.35f),
                    ),
                )
            },
    )
}

@Composable
private fun ramadanTeaserCountdownLine(daysUntil: Int): String =
    when (daysUntil) {
        1 -> stringResource(Res.string.ramadan_teaser_caption_tomorrow)
        2 -> stringResource(Res.string.ramadan_teaser_caption_two)
        else -> stringResource(
            Res.string.ramadan_teaser_caption_with_prepare,
            ramadanTeaserDaysLeftArabic(daysUntil),
        )
    }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RamadanTodayScreen(
    viewModel: RamadanDiaryViewModel,
    onBack: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenEid: () -> Unit,
    onOpenDhikrChallenge: () -> Unit,
    onOpenBaqiyatChallenge: () -> Unit,
    onOpenIstighfarChallenge: () -> Unit,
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
    val dayPill = easternizeWesternDigitsIn(
        stringResource(
            Res.string.ramadan_today_header,
            dayOfRamadan,
            monthLen,
        ),
    )
    val prayerDone = countPrayers(ui.coreMask)
    val adhkarDone = countAdhkar(ui.coreMask)
    val extraDone = countGoodDeeds(ui.extraMask)
    Scaffold(containerColor = RamadanPalette.Cream) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            RamadanHeroHeader(
                title = stringResource(Res.string.ramadan_title),
                subtitle = ui.heroDateLine,
                onBack = onBack,
                trailingPill = dayPill,
                onSettings = onOpenSettings,
            )
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (ui.lastTenActive) {
                        RamadanLastTenHeroBadge()
                    }
                    RamadanProgressCard(
                        score = ui.score,
                        streak = ui.streak,
                        onKhatmaChip = { viewModel.applyRamadanKhatmaPreset() },
                    )
                }
                ui.communityCount?.let { count ->
                    if (ui.communityEnabled && count > 0) {
                        Text(
                            easternizeWesternDigitsIn(stringResource(Res.string.ramadan_community_chip, formatRamadanNumber(count))),
                            Modifier.padding(top = 6.dp),
                            fontSize = 13.sp,
                            color = RamadanPalette.Teal,
                        )
                    }
                }
            }
            item {
                RamadanSectionCard(
                    title = stringResource(Res.string.ramadan_prayers_section),
                    badge = easternizeWesternDigitsIn(
                        stringResource(Res.string.ramadan_prayers_badge, prayerDone, 5),
                    ),
                ) {
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RamadanPrayerTile(stringResource(Res.string.ramadan_prayer_fajr), ui.coreMask.coreDeedDone(RamadanCoreDeed.Fajr)) {
                            viewModel.toggleCore(RamadanCoreDeed.Fajr)
                        }
                        RamadanPrayerTile(stringResource(Res.string.ramadan_prayer_dhuhr), ui.coreMask.coreDeedDone(RamadanCoreDeed.Dhuhr)) {
                            viewModel.toggleCore(RamadanCoreDeed.Dhuhr)
                        }
                        RamadanPrayerTile(stringResource(Res.string.ramadan_prayer_asr), ui.coreMask.coreDeedDone(RamadanCoreDeed.Asr)) {
                            viewModel.toggleCore(RamadanCoreDeed.Asr)
                        }
                        RamadanPrayerTile(stringResource(Res.string.ramadan_prayer_maghrib), ui.coreMask.coreDeedDone(RamadanCoreDeed.Maghrib)) {
                            viewModel.toggleCore(RamadanCoreDeed.Maghrib)
                        }
                        RamadanPrayerTile(stringResource(Res.string.ramadan_prayer_isha), ui.coreMask.coreDeedDone(RamadanCoreDeed.Isha)) {
                            viewModel.toggleCore(RamadanCoreDeed.Isha)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    TaraweehRow(
                        checked = ui.extraMask and (1 shl RamadanExtraDeed.Taraweeh.ordinal) != 0,
                        onToggle = { viewModel.toggleExtra(RamadanExtraDeed.Taraweeh) },
                    )
                }
            }
            item {
                RamadanSectionCard(
                    title = stringResource(Res.string.ramadan_adhkar_section),
                    badge = easternizeWesternDigitsIn(stringResource(Res.string.ramadan_adhkar_badge, adhkarDone, 3)),
                ) {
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
                    ui.adhkarProgress?.let { p ->
                        Spacer(Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            RamadanAdhkarChallengeChip(
                                stringResource(
                                    Res.string.ramadan_adhkar_link_dhikr,
                                    formatRamadanNumber(p.dhikrToday),
                                    formatRamadanNumber(p.dhikrGoal),
                                ),
                                onClick = onOpenDhikrChallenge,
                            )
                            RamadanAdhkarChallengeChip(
                                stringResource(
                                    Res.string.ramadan_adhkar_link_baqiyat,
                                    formatRamadanNumber(p.baqiyatCycles),
                                    formatRamadanNumber(p.baqiyatGoal),
                                ),
                                onClick = onOpenBaqiyatChallenge,
                            )
                            RamadanAdhkarChallengeChip(
                                stringResource(
                                    Res.string.ramadan_adhkar_link_istighfar,
                                    formatRamadanNumber(p.istighfarToday),
                                    formatRamadanNumber(p.istighfarGoal),
                                ),
                                onClick = onOpenIstighfarChallenge,
                            )
                        }
                    }
                }
            }
            if (ui.lastTenActive) {
                item {
                    RamadanSectionCard(title = stringResource(Res.string.ramadan_last_ten_section)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DeedTile(
                                stringResource(Res.string.ramadan_deed_qiyam),
                                ui.extraMask and (1 shl RamadanExtraDeed.Qiyam.ordinal) != 0,
                                Modifier.weight(1f),
                            ) { viewModel.toggleExtra(RamadanExtraDeed.Qiyam) }
                            DeedTile(
                                stringResource(Res.string.ramadan_deed_itikaf),
                                ui.extraMask and (1 shl RamadanExtraDeed.Itikaf.ordinal) != 0,
                                Modifier.weight(1f),
                            ) { viewModel.toggleExtra(RamadanExtraDeed.Itikaf) }
                        }
                        Spacer(Modifier.height(8.dp))
                        DeedTile(
                            stringResource(Res.string.ramadan_deed_laylat_dua),
                            ui.extraMask and (1 shl RamadanExtraDeed.LaylatAlQadrDua.ordinal) != 0,
                            Modifier.fillMaxWidth(),
                        ) { viewModel.toggleExtra(RamadanExtraDeed.LaylatAlQadrDua) }
                    }
                }
            }
            if (ui.showZakatFitrDeed) {
                item {
                    RamadanSectionCard(title = stringResource(Res.string.ramadan_deed_zakat_fitr)) {
                        DeedTile(
                            stringResource(Res.string.ramadan_deed_zakat_fitr),
                            ui.extraMask and (1 shl RamadanExtraDeed.ZakatFitr.ordinal) != 0,
                            Modifier.fillMaxWidth(),
                        ) { viewModel.toggleExtra(RamadanExtraDeed.ZakatFitr) }
                    }
                }
            }
            item {
                RamadanSectionCard(title = stringResource(Res.string.ramadan_khatma_section)) {
                    Text(
                        stringResource(
                            Res.string.ramadan_khatma_pages_left,
                            formatRamadanNumber(ui.khatma.todayProgress),
                            formatRamadanNumber(ui.khatma.dailyTarget),
                        ),
                        color = RamadanPalette.Muted,
                        fontSize = 13.sp,
                    )
                    RamadanRtlProgressBar(
                        progress = ui.khatma.todayProgress.toFloat() / ui.khatma.dailyTarget.coerceAtLeast(1),
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                    if (!ui.khatma.hasGoal) {
                        TextButton(
                            onClick = { viewModel.applyRamadanKhatmaPreset() },
                            colors = ButtonDefaults.textButtonColors(contentColor = RamadanPalette.Teal),
                        ) {
                            Text(stringResource(Res.string.ramadan_khatma_preset), fontWeight = FontWeight.SemiBold)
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
                RamadanSectionCard(title = stringResource(Res.string.ramadan_charity_label)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(Res.string.ramadan_charity_label), fontSize = 15.sp)
                        RamadanGreenSwitch(
                            checked = ui.coreMask.coreDeedDone(RamadanCoreDeed.Charity),
                            onCheckedChange = { viewModel.toggleCore(RamadanCoreDeed.Charity) },
                        )
                    }
                }
            }
            item {
                RamadanSectionCard(
                    title = stringResource(Res.string.ramadan_good_deeds_section),
                    badge = easternizeWesternDigitsIn(stringResource(Res.string.ramadan_good_deeds_badge, extraDone, 3)),
                ) {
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
                    OutlinedButton(
                        onClick = onOpenCalendar,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, RamadanPalette.Teal),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RamadanPalette.Forest),
                    ) { Text(stringResource(Res.string.ramadan_nav_calendar)) }
                    Button(
                        onClick = onOpenReminders,
                        modifier = Modifier
                            .weight(1f)
                            .background(Brush.horizontalGradient(listOf(RamadanPalette.Gold, RamadanPalette.GoldDark)), RoundedCornerShape(12.dp)),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = RamadanPalette.ForestDeep),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(stringResource(Res.string.ramadan_nav_reminders), fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = onOpenHistory,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, RamadanPalette.Stroke),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RamadanPalette.Muted),
                ) { Text(stringResource(Res.string.ramadan_nav_history)) }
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
}

private fun countPrayers(mask: Int): Int = listOf(
    RamadanCoreDeed.Fajr,
    RamadanCoreDeed.Dhuhr,
    RamadanCoreDeed.Asr,
    RamadanCoreDeed.Maghrib,
    RamadanCoreDeed.Isha,
).count { mask.coreDeedDone(it) }

private fun countAdhkar(mask: Int): Int = listOf(
    RamadanCoreDeed.MorningAdhkar,
    RamadanCoreDeed.EveningAdhkar,
    RamadanCoreDeed.AfterPrayerAdhkar,
).count { mask.coreDeedDone(it) }

private fun countGoodDeeds(extraMask: Int): Int = RamadanExtraDeed.entries.count { extra ->
    extraMask and (1 shl extra.ordinal) != 0
}

@Composable
private fun RamadanProgressCard(score: Int, streak: Int, onKhatmaChip: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RamadanPalette.Card),
        elevation = CardDefaults.cardElevation(6.dp),
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(118.dp), contentAlignment = Alignment.Center) {
                val pct = ramadanScorePercent(score) / 100f
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 12.dp.toPx()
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
                    Text(formatRamadanNumber(score), fontSize = 34.sp, fontWeight = FontWeight.Bold, color = RamadanPalette.Forest)
                    Text(stringResource(Res.string.ramadan_score_of), fontSize = 11.sp, color = RamadanPalette.Muted)
                    Text(formatRamadanPercentInRing(score), fontSize = 13.sp, color = RamadanPalette.Teal, fontWeight = FontWeight.SemiBold)
                }
            }
            Column(Modifier.padding(start = 12.dp)) {
                Text(stringResource(Res.string.ramadan_progress_title), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(stringResource(Res.string.ramadan_progress_subtitle), fontSize = 13.sp, color = RamadanPalette.Muted)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = RamadanPalette.Gold, shape = RoundedCornerShape(20.dp)) {
                        Text(
                            easternizeWesternDigitsIn(stringResource(Res.string.ramadan_streak_chip, streak)),
                            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            fontSize = 12.sp,
                            color = RamadanPalette.ForestDeep,
                            fontWeight = FontWeight.Bold,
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
                stringResource(if (done) Res.string.ramadan_deed_done else Res.string.ramadan_deed_remaining),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (done) RamadanPalette.Teal else RamadanPalette.GoldDark,
            )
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
    trailingPill: String? = null,
    heroExtra: (@Composable () -> Unit)? = null,
) {
    RamadanHeroHeader(
        title = title,
        subtitle = subtitle,
        onBack = onBack,
        onSettings = onSettings,
        trailingPill = trailingPill,
        heroExtra = heroExtra,
    )
}
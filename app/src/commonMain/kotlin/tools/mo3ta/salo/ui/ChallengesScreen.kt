package tools.mo3ta.salo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.rajab.RajabWorksCoachController
import tools.mo3ta.salo.rajab.RajabWorksCoachPhase
import tools.mo3ta.salo.ui.rajab.RajabWorksCoachLayer
import tools.mo3ta.salo.ui.rajab.rememberCoachMarkTarget
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tools.mo3ta.salo.analytics.AnalyticsManager
import tools.mo3ta.salo.analytics.AppAnalytics
import tools.mo3ta.salo.data.engagement.WEEKLY_GOAL_UNSET
import tools.mo3ta.salo.data.engagement.WeeklyGoalStore
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.RoundScoreMaskGate
import tools.mo3ta.salo.domain.ramadan.RamadanSectionPhase
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.challenges_cairo_time_note
import tools.mo3ta.salo.generated.resources.challenges_day_countdown_label
import tools.mo3ta.salo.generated.resources.challenges_header_joiner
import tools.mo3ta.salo.generated.resources.challenges_title
import tools.mo3ta.salo.generated.resources.groups_chip_label
import tools.mo3ta.salo.generated.resources.heroes_chip_label
import tools.mo3ta.salo.generated.resources.ahl_adhikr_title
import tools.mo3ta.salo.generated.resources.ahl_alfadl_title
import tools.mo3ta.salo.presentation.ChallengesViewModel
import tools.mo3ta.salo.ui.areNotificationsEnabled
import tools.mo3ta.salo.ui.openNotificationSettings
import tools.mo3ta.salo.ui.quran.KhatmaGoalSheet
import tools.mo3ta.salo.ui.quran.KhatmaWirdEditSheet
import tools.mo3ta.salo.ui.challenges.ChallengeHubCallbacks
import tools.mo3ta.salo.ui.challenges.ChallengesHubContent
import tools.mo3ta.salo.ui.challenges.ChallengesHubHeaderRow
import tools.mo3ta.salo.ui.challenges.ChallengesReorderScreen
import tools.mo3ta.salo.ui.challenges.rememberChallengeHubCards
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.components.RoundStreakInfoDialog
import tools.mo3ta.salo.ui.components.SetWeeklyGoalSheet
import tools.mo3ta.salo.ui.components.HeroesSheet
import tools.mo3ta.salo.ui.ramadan.RamadanChallengesEntryCard
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChallengesScreen(
    onOpenDhikrChallenge: () -> Unit,
    onOpenRamadanDiary: () -> Unit = {},
    onOpenRamadanPrep: () -> Unit = {},
    ramadanSectionPhase: RamadanSectionPhase = RamadanSectionPhase.Hidden,
    ramadanTeaserDaysUntil: Int? = null,
    onOpenTenDays: () -> Unit,
    onOpenTakbeerSession: () -> Unit,
    onOpenBaqiyatChallenge: () -> Unit,
    onOpenIstighfarChallenge: () -> Unit,
    onOpenZabadChallenge: () -> Unit,
    onOpenGharsChallenge: () -> Unit,
    onOpenQuranChallenge: () -> Unit,
    onOpenQuranMushafAtPage: (Int) -> Unit = {},
    onOpenAlBaqaraChallenge: () -> Unit,
    onOpenAlBaqaraMushaf: () -> Unit = {},
    onOpenAlfHasanaChallenge: () -> Unit,
    onOpenKalimatChallenge: () -> Unit,
    onOpenHawqalaChallenge: () -> Unit,
    onOpenAhlAdhikr: () -> Unit,
    onOpenAhlAlfadl: () -> Unit,
    onOpenMyGroups: () -> Unit = {},
) {
    val analyticsManager: AnalyticsManager = koinInject()
    val viewModel: ChallengesViewModel = koinViewModel()
    val heroesBoard by viewModel.heroesBoard.collectAsState()
    val heroesLoading by viewModel.heroesLoading.collectAsState()
    val roundScoreMaskGate: RoundScoreMaskGate = koinInject()
    val roundScoreMaskActive = remember(roundScoreMaskGate) { roundScoreMaskGate.isActive() }
    val showHeroesSheet by viewModel.showHeroesSheet.collectAsState()
    val weekly by viewModel.weekly.collectAsState()
    val layoutMode by viewModel.layoutMode.collectAsState()
    val showLayoutHint by viewModel.showLayoutHint.collectAsState()
    val hubOrder by viewModel.hubOrder.collectAsState()
    var showReorder by remember { mutableStateOf(false) }
    val daySummary by viewModel.daySummary.collectAsState()
    val quranHero by viewModel.quranHero.collectAsState()
    val snapshots by viewModel.challengeSnapshots.collectAsState()
    var showKhatmaGoalSheet by remember { mutableStateOf(false) }
    var showKhatmaWirdEdit by remember { mutableStateOf(false) }
    val quranSnap = snapshots[ChallengeType.QURAN]
    val quranStreak = quranSnap?.streak ?: 0
    val quranFreezeRemaining = quranSnap?.freezeRemaining ?: 0
    val albaqaraSnapshot by viewModel.albaqaraSnapshot.collectAsState()
    val weeklyGoalStore: WeeklyGoalStore = koinInject()
    var goalChallenge by remember { mutableStateOf<ChallengeType?>(null) }
    var freezeChallenge by remember { mutableStateOf<ChallengeType?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        analyticsManager.logView("ChallengesScreen")
        viewModel.onScreenEntered()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.reloadLayoutPreference()
                viewModel.refreshHubLocalProgress()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val hubCallbacks = remember(analyticsManager) {
        ChallengeHubCallbacks(
            onOpenGhars = {
                analyticsManager.logAction(AppAnalytics.OPEN_GHARS_CHALLENGE, mapOf(AppAnalytics.PARAM_SOURCE to "challenges"))
                onOpenGharsChallenge()
            },
            onOpenZabad = {
                analyticsManager.logAction(AppAnalytics.OPEN_ZABAD_CHALLENGE, mapOf(AppAnalytics.PARAM_SOURCE to "challenges"))
                onOpenZabadChallenge()
            },
            onOpenAlfHasana = {
                analyticsManager.logAction(AppAnalytics.OPEN_ALF_HASANA_CHALLENGE, mapOf(AppAnalytics.PARAM_SOURCE to "challenges"))
                onOpenAlfHasanaChallenge()
            },
            onOpenKalimat = {
                analyticsManager.logAction(AppAnalytics.OPEN_KALIMAT_CHALLENGE, mapOf(AppAnalytics.PARAM_SOURCE to "challenges"))
                onOpenKalimatChallenge()
            },
            onOpenBaqiyat = {
                analyticsManager.logAction(AppAnalytics.OPEN_BAQIYAT_CHALLENGE, mapOf(AppAnalytics.PARAM_SOURCE to "challenges"))
                onOpenBaqiyatChallenge()
            },
            onOpenDhikr = {
                analyticsManager.logAction(AppAnalytics.OPEN_DHIKR_REWARDS, mapOf(AppAnalytics.PARAM_SOURCE to "challenges"))
                onOpenDhikrChallenge()
            },
            onOpenHawqala = {
                analyticsManager.logAction(AppAnalytics.OPEN_HAWQALA_CHALLENGE, mapOf(AppAnalytics.PARAM_SOURCE to "challenges"))
                onOpenHawqalaChallenge()
            },
            onOpenIstighfar = {
                analyticsManager.logAction(AppAnalytics.OPEN_ISTIGHFAR_CHALLENGE, mapOf(AppAnalytics.PARAM_SOURCE to "challenges"))
                onOpenIstighfarChallenge()
            },
            onOpenAlBaqara = {
                analyticsManager.logAction(AppAnalytics.OPEN_ALBAQARA_CHALLENGE, mapOf(AppAnalytics.PARAM_SOURCE to "challenges"))
                onOpenAlBaqaraChallenge()
            },
            onOpenAlBaqaraMushaf = {
                analyticsManager.logAction(
                    AppAnalytics.ALBAQARA_OPEN_MUSHAF,
                    mapOf(AppAnalytics.PARAM_SOURCE to "challenges_card"),
                )
                analyticsManager.logAction(
                    AppAnalytics.OPEN_MUSHAF,
                    mapOf(AppAnalytics.PARAM_SOURCE to "challenges_albaqara_card"),
                )
                onOpenAlBaqaraMushaf()
            },
            onStreakClick = { freezeChallenge = it },
        )
    }
    val cardLists = rememberChallengeHubCards(snapshots, albaqaraSnapshot, hubCallbacks, hubOrder)

    val rajabCoachController: RajabWorksCoachController = koinInject()
    val coachPhase by rajabCoachController.phase.collectAsStateWithLifecycle()
    val highlightPrepEntry = coachPhase == RajabWorksCoachPhase.HighlightPrepEntry
    val (prepEntryTarget, prepEntryModifier) = rememberCoachMarkTarget(highlightPrepEntry)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        ChallengesHubContent(
            modifier = Modifier.fillMaxSize(),
        layoutMode = layoutMode,
        showLayoutHint = showLayoutHint,
        daySummary = daySummary,
        quranHero = quranHero,
        albaqara = albaqaraSnapshot,
        snapshots = snapshots,
        onLayoutModeChange = viewModel::setLayoutMode,
        onDismissLayoutHint = viewModel::dismissLayoutHint,
        hubOrder = hubOrder,
        // No OPEN_MUSHAF log here: QuranChallengeScreen logs it when the reader
        // actually opens (after its readiness guard).
        onQuranPrimaryAction = { page -> onOpenQuranMushafAtPage(page) },
        onQuranStreakClick = { freezeChallenge = ChallengeType.QURAN },
        onQuranCardClick = {
            analyticsManager.logAction(
                AppAnalytics.OPEN_QURAN_CHALLENGE,
                mapOf(AppAnalytics.PARAM_SOURCE to "challenges_card"),
            )
            onOpenQuranChallenge()
        },
        onQuranEditAction = {
            if (quranHero.hasFinishGoal) {
                showKhatmaWirdEdit = true
            } else {
                showKhatmaGoalSheet = true
            }
        },
        quranStreak = quranStreak,
        quranFreezeRemaining = quranFreezeRemaining,
        header = {
            ChallengesHubHeaderRow(
                title = stringResource(Res.string.challenges_title),
                layoutMode = layoutMode,
                onLayoutModeChange = viewModel::setLayoutMode,
                onOpenReorder = { showReorder = true },
                countdownPill = { ChallengesCountdownPill() },
            )
        },
        shortcuts = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ChallengesHubShortcutChips(
                    showHeroesChip = heroesBoard != null,
                    onHeroesClick = { viewModel.openHeroesSheet() },
                    onMyGroups = onOpenMyGroups,
                    onAhlAdhikr = onOpenAhlAdhikr,
                    onAhlAlfadl = onOpenAhlAlfadl,
                )
            }
        },
        ramadanCard = {
            RamadanChallengesEntryCard(
                sectionPhase = ramadanSectionPhase,
                onOpenDiary = onOpenRamadanDiary,
                onOpenPrep = onOpenRamadanPrep,
                teaserDaysUntil = ramadanTeaserDaysUntil,
                modifier = prepEntryModifier,
            )
        },
        albaqaraCard = cardLists.albaqara,
        tasbihCards = cardLists.tasbih,
        tahleelCards = cardLists.tahleel,
        gridTiles = cardLists.gridTiles,
        )

        if (highlightPrepEntry) {
            RajabWorksCoachLayer(
                phase = coachPhase,
                stepIndex = RajabWorksCoachPhase.stepIndex(coachPhase),
                targetBounds = prepEntryTarget.boundsInRoot,
                onNext = { rajabCoachController.advanceFromPrepEntry(onOpenRamadanPrep) },
                onDone = rajabCoachController::finishCoach,
                onSkip = rajabCoachController::finishCoach,
            )
        }
    }

    val cairoToday = remember { Clock.System.todayIn(TimeZone.of("Africa/Cairo")) }
    KhatmaGoalSheet(
        visible = showKhatmaGoalSheet,
        phase2 = quranHero.phase2,
        readCount = quranHero.khatma.readCount,
        newUniquePagesToday = quranHero.khatma.todayNewForKhatma,
        today = cairoToday,
        onDismiss = { showKhatmaGoalSheet = false },
        onSave = { goalDate, reminderEnabled, hour, minute, abandonmentReminderEnabled ->
            if ((reminderEnabled || abandonmentReminderEnabled) && !areNotificationsEnabled()) {
                openNotificationSettings()
            }
            viewModel.saveKhatmaGoalSettings(goalDate, reminderEnabled, hour, minute, abandonmentReminderEnabled)
            showKhatmaGoalSheet = false
        },
    )
    KhatmaWirdEditSheet(
        visible = showKhatmaWirdEdit,
        phase2 = quranHero.phase2,
        readCount = quranHero.khatma.readCount,
        newUniquePagesToday = quranHero.khatma.todayNewForKhatma,
        today = cairoToday,
        onDismiss = { showKhatmaWirdEdit = false },
        onSave = { goalDate, reminderEnabled, hour, minute, abandonmentReminderEnabled ->
            if ((reminderEnabled || abandonmentReminderEnabled) && !areNotificationsEnabled()) {
                openNotificationSettings()
            }
            viewModel.saveKhatmaWirdEdit(goalDate, reminderEnabled, hour, minute, abandonmentReminderEnabled)
            showKhatmaWirdEdit = false
        },
    )

    if (showReorder) {
        ChallengesReorderScreen(
            initialOrder = hubOrder,
            onDismiss = { showReorder = false },
            onSave = { order ->
                viewModel.saveHubOrder(order)
                showReorder = false
            },
            onResetDefault = { viewModel.resetHubOrderToDefault() },
        )
    }

    if (showHeroesSheet) {
        HeroesSheet(
            board = heroesBoard,
            isLoading = heroesLoading,
            roundScoreMaskActive = roundScoreMaskActive,
            onDismiss = { viewModel.dismissHeroesSheet() },
        )
    }

    val editing = goalChallenge
    if (editing != null) {
        val accent = when (editing) {
            ChallengeType.GHARS -> Color(0xFF4FB583)
            ChallengeType.DHIKR -> Color(0xFF7DD3A8)
            ChallengeType.ZABAD -> Color(0xFF2ED3C4)
            else -> MohamedLoversPalette.GoldHighlight
        }
        SetWeeklyGoalSheet(
            isOpen = true,
            currentGoal = weekly[editing]?.goal ?: 0,
            accent = accent,
            onDismiss = { goalChallenge = null },
            onSave = { goal ->
                weeklyGoalStore.setGoal(editing, goal)
                analyticsManager.logAction(
                    AppAnalytics.SET_WEEKLY_GOAL,
                    mapOf(
                        AppAnalytics.PARAM_CHALLENGE to editing.id,
                        AppAnalytics.PARAM_GOAL to goal.toString(),
                        AppAnalytics.PARAM_SOURCE to "hub",
                    ),
                )
                viewModel.refreshWeeklyGoals()
                goalChallenge = null
            },
            onClear = {
                weeklyGoalStore.setGoal(editing, WEEKLY_GOAL_UNSET)
                viewModel.refreshWeeklyGoals()
                goalChallenge = null
            },
        )
    }

    val freezing = freezeChallenge
    if (freezing != null) {
        val snap = viewModel.streakSnapshot(freezing)
        RoundStreakInfoDialog(
            streak = snap.currentStreak,
            onDismiss = { freezeChallenge = null },
            isSelf = true,
            freezeRemaining = snap.freezeRemaining,
            missedDays = snap.missedDays,
            freezeUntil = snap.freezeUntil?.toString(),
            onFreeze = { days ->
                viewModel.freezeChallengeStreak(freezing, days)
                freezeChallenge = null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ChallengesHubShortcutChips(
    showHeroesChip: Boolean,
    onHeroesClick: () -> Unit,
    onMyGroups: () -> Unit,
    onAhlAdhikr: () -> Unit,
    onAhlAlfadl: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (showHeroesChip) {
            HeroOfYesterdayChip(onClick = onHeroesClick)
        }
        MyGroupsChip(onClick = onMyGroups)
        AhlAdhikrChip(onClick = onAhlAdhikr)
        AhlAlfadlChip(onClick = onAhlAlfadl)
    }
}

@Composable
fun ChallengesCountdownPill(fixedRemainingSeconds: Long? = null) {
    val cairoZone = remember { TimeZone.of("Africa/Cairo") }
    var remainingSeconds by remember(cairoZone, fixedRemainingSeconds) {
        mutableStateOf(fixedRemainingSeconds ?: secondsUntilCairoMidnight(cairoZone))
    }
    LaunchedEffect(cairoZone, fixedRemainingSeconds) {
        if (fixedRemainingSeconds != null) return@LaunchedEffect
        while (true) {
            remainingSeconds = secondsUntilCairoMidnight(cairoZone)
            delay(1_000)
        }
    }
    val timeText = formatDayCountdown(remainingSeconds).toArabicIndicDigits()
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.07f),
        border = BorderStroke(1.dp, Color(0xFFFFF6D2).copy(alpha = 0.16f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.challenges_day_countdown_label),
                color = Color(0xFFFFF6D2).copy(alpha = 0.75f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
            TabularCountdown(timeText = timeText, color = Color(0xFFF5D97A))
        }
    }
}

@Composable
internal fun ChallengesCountdownLine(fixedRemainingSeconds: Long? = null) {
    val cairoZone = remember { TimeZone.of("Africa/Cairo") }
    var remainingSeconds by remember(cairoZone, fixedRemainingSeconds) {
        mutableStateOf(fixedRemainingSeconds ?: secondsUntilCairoMidnight(cairoZone))
    }
    LaunchedEffect(cairoZone, fixedRemainingSeconds) {
        if (fixedRemainingSeconds != null) return@LaunchedEffect
        while (true) {
            remainingSeconds = secondsUntilCairoMidnight(cairoZone)
            delay(1_000)
        }
    }
    val color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.45f)
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(Res.string.challenges_cairo_time_note) +
                stringResource(Res.string.challenges_header_joiner) +
                stringResource(Res.string.challenges_day_countdown_label),
            color = color,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            modifier = Modifier.weight(1f, fill = false),
        )
        TabularCountdown(
            timeText = formatDayCountdown(remainingSeconds).toArabicIndicDigits(),
            color = color,
        )
    }
}

@Composable
private fun MyGroupsChip(onClick: () -> Unit) {
    val accent = Color(0xFF6EE7B7)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
        tonalElevation = 0.dp,
        modifier = Modifier.testTag("groups_hub_chip"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(Icons.Default.Groups, null, tint = accent, modifier = Modifier.size(14.dp))
            Text(
                stringResource(Res.string.groups_chip_label),
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun HeroOfYesterdayChip(onClick: () -> Unit) {
    val accent = MohamedLoversPalette.GoldHighlight
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(Icons.Default.EmojiEvents, null, tint = accent, modifier = Modifier.size(14.dp))
            Text(stringResource(Res.string.heroes_chip_label), color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AhlAdhikrChip(onClick: () -> Unit) {
    val accent = Color(0xFF7DD3FC)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(Icons.Default.Groups, null, tint = accent, modifier = Modifier.size(14.dp))
            Text(stringResource(Res.string.ahl_adhikr_title), color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AhlAlfadlChip(onClick: () -> Unit) {
    val accent = Color(0xFFFBBF24)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(Icons.Default.PersonAdd, null, tint = accent, modifier = Modifier.size(14.dp))
            Text(stringResource(Res.string.ahl_alfadl_title), color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TabularCountdown(timeText: String, color: Color) {
    val style = TextStyle(color = color, fontSize = 11.sp, lineHeight = 16.sp, fontFeatureSettings = "tnum")
    val measurer = rememberTextMeasurer()
    val slotPx = remember(style) {
        maxOf(
            measurer.measure(text = "٠", style = style).size.width,
            measurer.measure(text = "٨", style = style).size.width,
        )
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = Modifier.clearAndSetSemantics { contentDescription = timeText },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            timeText.forEach { ch ->
                if (ch.isDigit()) {
                    Text(
                        text = ch.toString(),
                        style = style,
                        modifier = Modifier.layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints)
                            val width = maxOf(slotPx, placeable.width)
                            layout(width, placeable.height) {
                                placeable.placeRelative((width - placeable.width) / 2, 0)
                            }
                        },
                    )
                } else {
                    Text(text = ch.toString(), style = style)
                }
            }
        }
    }
}

internal fun secondsUntilCairoMidnight(zone: TimeZone, now: Instant = Clock.System.now()): Long {
    val today = now.toLocalDateTime(zone).date
    val endOfDay = today.plus(1, DateTimeUnit.DAY).atTime(0, 0).toInstant(zone)
    return (endOfDay - now).inWholeSeconds.coerceAtLeast(0)
}

internal fun formatDayCountdown(totalSeconds: Long): String {
    val clamped = totalSeconds.coerceAtLeast(0)
    val hours = (clamped / 3600).toInt()
    val minutes = ((clamped % 3600) / 60).toInt()
    val seconds = (clamped % 60).toInt()
    return buildString {
        append(hours.toString().padStart(2, '0'))
        append(':')
        append(minutes.toString().padStart(2, '0'))
        append(':')
        append(seconds.toString().padStart(2, '0'))
    }
}
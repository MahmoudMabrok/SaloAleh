package tools.mo3ta.salo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.ui.components.ChallengeCountSheet
import tools.mo3ta.salo.ui.components.ChallengeSheetAction
import tools.mo3ta.salo.ui.components.creamChallengeSheet
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.analytics.AnalyticsManager
import tools.mo3ta.salo.analytics.AppAnalytics
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.challenge_sheet_unit
import tools.mo3ta.salo.generated.resources.challenge_sheet_today
import tools.mo3ta.salo.generated.resources.challenge_sheet_lifetime
import tools.mo3ta.salo.generated.resources.challenge_sheet_goal
import tools.mo3ta.salo.generated.resources.quran_back_cd
import tools.mo3ta.salo.generated.resources.quran_mushaf_download_wait
import tools.mo3ta.salo.generated.resources.quran_mushaf_downloading
import tools.mo3ta.salo.generated.resources.quran_mushaf_restart_action
import tools.mo3ta.salo.generated.resources.quran_mushaf_restart_body
import tools.mo3ta.salo.generated.resources.quran_mushaf_restart_title
import tools.mo3ta.salo.generated.resources.quran_rank_number
import tools.mo3ta.salo.generated.resources.quran_rank_subtitle
import tools.mo3ta.salo.generated.resources.quran_rank_unranked
import tools.mo3ta.salo.generated.resources.khatma_seed_body
import tools.mo3ta.salo.generated.resources.khatma_seed_no
import tools.mo3ta.salo.generated.resources.khatma_seed_title
import tools.mo3ta.salo.generated.resources.khatma_seed_yes
import tools.mo3ta.salo.generated.resources.quran_view_rewards
import tools.mo3ta.salo.presentation.QuranChallengeViewModel
import tools.mo3ta.salo.ui.quran.QuranColors
import tools.mo3ta.salo.ui.quran.QuranLeaderboardSheet
import tools.mo3ta.salo.ui.quran.QuranMilestoneCelebration
import tools.mo3ta.salo.ui.quran.QuranRewardsSheet
import tools.mo3ta.salo.ui.quran.KhatmaCelebration
import tools.mo3ta.salo.ui.quran.KhatmaHistoryScreen
import tools.mo3ta.salo.ui.quran.KhatmaGoalSheet
import tools.mo3ta.salo.ui.quran.KhatmaWirdEditSheet
import tools.mo3ta.salo.ui.quran.KhatmaHomeCard
import tools.mo3ta.salo.ui.quran.KhatmaPhase2Section
import tools.mo3ta.salo.ui.quran.KhatmaReadFromPositionSheet
import tools.mo3ta.salo.ui.quran.KhatmaPageMap
import tools.mo3ta.salo.ui.quran.ManualQuranSheet
import tools.mo3ta.salo.ui.quran.MushafStatus
import tools.mo3ta.salo.ui.quran.MushafChallengeSettingsIcon
import tools.mo3ta.salo.ui.quran.MushafChallengeSettingsRow
import tools.mo3ta.salo.ui.quran.MushafKhatmaBarActions
import tools.mo3ta.salo.ui.quran.QuranMushafReader
import tools.mo3ta.salo.ui.quran.mushafReaderAvailable
import tools.mo3ta.salo.ui.quran.rememberMushafAccess
import androidx.compose.runtime.key
import tools.mo3ta.salo.ui.areNotificationsEnabled
import tools.mo3ta.salo.ui.openNotificationSettings
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

@Composable
fun QuranChallengeScreen(
    onBack: () -> Unit,
    openLeaderboard: Boolean = false,
    onLeaderboardAutoOpened: () -> Unit = {},
    manualEntryEnabled: Boolean = true,
    viewModel: QuranChallengeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val analyticsManager: AnalyticsManager = koinInject()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        viewModel.onScreenEntered()
        analyticsManager.logAction(AppAnalytics.QURAN_SCREEN_VIEW)
    }

    LaunchedEffect(openLeaderboard) {
        if (openLeaderboard) {
            viewModel.onLeaderboardOpened()
            onLeaderboardAutoOpened()
        }
    }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onScreenEntered()
                Lifecycle.Event.ON_STOP -> viewModel.onScreenLeft()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.onScreenLeft()
        }
    }

    // The virtues live behind a button now — the sheet opens on demand instead of filling the screen.
    var showRewardsSheet by remember { mutableStateOf(false) }
    var showMushaf by remember { mutableStateOf(false) }
    var showKhatmaMap by remember { mutableStateOf(false) }
    var showKhatmaHistory by remember { mutableStateOf(false) }
    var showKhatmaGoalSheet by remember { mutableStateOf(false) }
    var showKhatmaWirdEdit by remember { mutableStateOf(false) }
    val cairoToday = remember { Clock.System.todayIn(TimeZone.of("Africa/Cairo")) }
    var showReadFromPosition by remember { mutableStateOf(false) }
    var initialPage by remember { mutableStateOf<Int?>(null) }
    val mushaf = rememberMushafAccess()
    val mushafReady = mushaf.status == MushafStatus.Ready
    fun openMushaf(page: Int) {
        if (!mushafReady) return
        initialPage = page
        showKhatmaMap = false
        showKhatmaHistory = false
        analyticsManager.logAction(AppAnalytics.OPEN_MUSHAF)
        showMushaf = true
    }
    val rankChip = if (state.rank > 0 && state.participantCount > 0) {
        "${stringResource(Res.string.quran_rank_number, state.rank)} · ${stringResource(Res.string.quran_rank_subtitle, state.participantCount)}"
    } else {
        stringResource(Res.string.quran_rank_unranked)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(QuranColors.Cream),
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(Res.string.quran_back_cd),
                        tint = QuranColors.Ink,
                    )
                }
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (mushafReaderAvailable) {
                        MushafChallengeSettingsIcon()
                    }
                    Surface(
                        onClick = { viewModel.onLeaderboardOpened() },
                        shape = CircleShape,
                        color = QuranColors.Card,
                        border = BorderStroke(1.dp, QuranColors.Stroke),
                    ) {
                        Text(
                            text = rankChip,
                            color = QuranColors.Muted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp),
            ) {
                if (mushafReaderAvailable) {
                    MushafChallengeSettingsRow(
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
                KhatmaHomeCard(
                    khatma = state.khatma,
                    mushafReady = mushafReady,
                    logVisible = manualEntryEnabled,
                    challengeTodayCount = state.todayCount,
                    onReadFromPosition = { showReadFromPosition = true },
                    onContinueLast = {
                        state.khatma.lastPage?.let { page ->
                            openMushaf((page + 1).coerceAtMost(604))
                        }
                    },
                    onLog = {
                        analyticsManager.logAction(AppAnalytics.OPEN_MANUAL_QURAN)
                        viewModel.showManualQuranSheet()
                    },
                    onOpenMap = { showKhatmaMap = true },
                    onOpenHistory = { showKhatmaHistory = true },
                    onStartNext = { viewModel.startNewKhatma() },
                    onOpenGoalSheet = { showKhatmaGoalSheet = true },
                    phase2Section = {
                        KhatmaPhase2Section(
                            phase2 = state.khatma.phase2,
                            isComplete = state.khatma.isComplete,
                            onOpenGoalSheet = { showKhatmaGoalSheet = true },
                            onOpenWirdEdit = { showKhatmaWirdEdit = true },
                        )
                    },
                    footer = {
                        Spacer(Modifier.height(8.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(QuranColors.Stroke),
                        )
                        ChallengeCountSheet(
                            todayCount = state.todayCount,
                            dailyGoal = state.dailyGoal,
                            lifetimeCount = state.lifetimeCount,
                            todayLabel = stringResource(Res.string.challenge_sheet_today),
                            goalLabel = stringResource(Res.string.challenge_sheet_goal),
                            lifetimeLabel = stringResource(Res.string.challenge_sheet_lifetime),
                            unitLabel = stringResource(Res.string.challenge_sheet_unit),
                            colors = creamChallengeSheet(
                                accent = QuranColors.Teal,
                                cream = QuranColors.Cream,
                                muted = QuranColors.Muted,
                                stroke = QuranColors.Stroke,
                                track = QuranColors.Track,
                                progressStart = QuranColors.LightTeal,
                                progressEnd = QuranColors.Teal,
                                primaryButton = QuranColors.Ink,
                            ),
                            challengeId = ChallengeType.QURAN.id,
                            embedded = true,
                            primaryAction = ChallengeSheetAction(
                                label = stringResource(Res.string.quran_view_rewards),
                                onClick = { showRewardsSheet = true },
                            ),
                        )
                    },
                )
            }
        }

        if (showMushaf) {
            val khatmaBar = if (manualEntryEnabled) {
                MushafKhatmaBarActions(
                    lastPage = state.khatma.lastPage,
                    onContinueLast = {
                        val page = state.khatma.lastPage?.let { (it + 1).coerceAtMost(604) } ?: 1
                        initialPage = page
                    },
                    onLogPages = {
                        showMushaf = false
                        analyticsManager.logAction(AppAnalytics.OPEN_MANUAL_QURAN)
                        viewModel.showManualQuranSheet()
                    },
                )
            } else {
                null
            }
            key(initialPage) {
                QuranMushafReader(
                    initialPage = initialPage,
                    alreadyCounted = viewModel.countedPagesToday(),
                    onPageQualified = { page ->
                        viewModel.onMushafPageQualified(page)
                        analyticsManager.logAction(
                            AppAnalytics.QURAN_PAGE_COUNTED,
                            mapOf(AppAnalytics.PARAM_COUNT to page.toString()),
                        )
                    },
                    onClose = {
                        showMushaf = false
                        viewModel.onScreenLeft()
                    },
                    modifier = Modifier.fillMaxSize(),
                    khatmaBar = khatmaBar,
                )
            }
        }

        if (mushaf.status == MushafStatus.Downloading) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text(stringResource(Res.string.quran_mushaf_downloading)) },
                text = {
                    Column {
                        Text(stringResource(Res.string.quran_mushaf_download_wait))
                        Spacer(Modifier.height(12.dp))
                        val fraction = mushaf.progress
                        if (fraction != null) {
                            LinearProgressIndicator(progress = { fraction.coerceIn(0f, 1f) })
                            Text(
                                text = "${(fraction * 100).toInt().coerceIn(0, 100)}%",
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        } else {
                            LinearProgressIndicator()
                        }
                    }
                },
                confirmButton = {},
            )
        }

        if (mushaf.status == MushafStatus.NeedsRestart) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text(stringResource(Res.string.quran_mushaf_restart_title)) },
                text = { Text(stringResource(Res.string.quran_mushaf_restart_body)) },
                confirmButton = {
                    TextButton(onClick = mushaf.restartApp) {
                        Text(stringResource(Res.string.quran_mushaf_restart_action))
                    }
                },
            )
        }

        if (showKhatmaMap) {
            KhatmaPageMap(
                khatma = state.khatma,
                mushafReady = mushafReady,
                onBack = { showKhatmaMap = false },
                onOpenPage = { page -> openMushaf(page) },
            )
        }
        if (showKhatmaHistory) {
            KhatmaHistoryScreen(
                khatma = state.khatma,
                onBack = { showKhatmaHistory = false },
            )
        }
        KhatmaGoalSheet(
            visible = showKhatmaGoalSheet,
            phase2 = state.khatma.phase2,
            readCount = state.khatma.readCount,
            newUniquePagesToday = state.khatma.todayNewForKhatma,
            today = cairoToday,
            onDismiss = { showKhatmaGoalSheet = false },
            onSave = { goalDate, reminderEnabled, hour, minute, abandonmentReminderEnabled ->
                if ((reminderEnabled || abandonmentReminderEnabled) && !areNotificationsEnabled()) {
                    openNotificationSettings()
                }
                viewModel.saveKhatmaGoalSettings(goalDate, reminderEnabled, hour, minute, abandonmentReminderEnabled)
            },
        )
        KhatmaWirdEditSheet(
            visible = showKhatmaWirdEdit,
            phase2 = state.khatma.phase2,
            readCount = state.khatma.readCount,
            newUniquePagesToday = state.khatma.todayNewForKhatma,
            today = cairoToday,
            onDismiss = { showKhatmaWirdEdit = false },
            onSave = { goalDate, reminderEnabled, hour, minute, abandonmentReminderEnabled ->
                if ((reminderEnabled || abandonmentReminderEnabled) && !areNotificationsEnabled()) {
                    openNotificationSettings()
                }
                viewModel.saveKhatmaWirdEdit(goalDate, reminderEnabled, hour, minute, abandonmentReminderEnabled)
            },
        )
        if (state.showKhatmaCelebration) {
            KhatmaCelebration(
                khatma = state.khatma,
                onStartNext = { viewModel.startNewKhatma() },
                onOpenHistory = {
                    viewModel.dismissKhatmaCelebration()
                    showKhatmaHistory = true
                },
                onDismiss = { viewModel.dismissKhatmaCelebration() },
            )
        }
        val seedPage = state.khatmaSeedPage
        if (seedPage != null) {
            AlertDialog(
                onDismissRequest = { viewModel.declineKhatmaSeed() },
                title = { Text(stringResource(Res.string.khatma_seed_title)) },
                text = { Text(stringResource(Res.string.khatma_seed_body, seedPage)) },
                confirmButton = {
                    TextButton(onClick = { viewModel.declineKhatmaSeed() }) {
                        Text(stringResource(Res.string.khatma_seed_no))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.acceptKhatmaSeed() }) {
                        Text(stringResource(Res.string.khatma_seed_yes))
                    }
                },
            )
        }

        QuranMilestoneCelebration(
            milestone = state.celebrationMilestone,
            visible = state.showCelebration,
            onDismiss = { viewModel.onCelebrationDismissed() },
            modifier = Modifier.fillMaxSize(),
        )

        QuranRewardsSheet(
            visible = showRewardsSheet,
            onDismiss = { showRewardsSheet = false },
            modifier = Modifier.fillMaxSize(),
        )
    }

    if (state.showLeaderboard) {
        QuranLeaderboardSheet(
            entries = state.leaderboard,
            currentUid = state.currentUid,
            participantCount = state.participantCount,
            isLoading = state.isLeaderboardLoading,
            onDismiss = { viewModel.onLeaderboardClosed() },
        )
    }

    KhatmaReadFromPositionSheet(
        isOpen = showReadFromPosition,
        onDismiss = { showReadFromPosition = false },
        onOpenPage = { page ->
            showReadFromPosition = false
            openMushaf(page)
        },
    )

    ManualQuranSheet(
        isOpen = state.showManualQuranSheet,
        remaining = state.manualRemainingToday,
        lastPage = state.khatma.lastPage,
        readPages = state.khatma.pages,
        onDismiss = { viewModel.dismissManualQuranSheet() },
        onSubmitPages = { pages -> viewModel.submitKhatmaPages(pages) },
        onSubtract = { count -> viewModel.subtractManualQuran(count) },
    )
}


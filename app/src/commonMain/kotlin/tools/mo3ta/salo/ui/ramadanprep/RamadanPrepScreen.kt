package tools.mo3ta.salo.ui.ramadanprep

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.domain.rajab.RajabPrepMonth
import tools.mo3ta.salo.domain.rajab.isRajabMonthOn
import tools.mo3ta.salo.domain.rajab.rajabPrepMonthCertificateLockHintMonthName
import tools.mo3ta.salo.presentation.RajabPrepViewModel
import tools.mo3ta.salo.rajab.RajabNavigator
import tools.mo3ta.salo.rajab.RajabWorksCoachController
import tools.mo3ta.salo.rajab.RajabWorksCoachPhase
import tools.mo3ta.salo.ui.rajab.RajabWorksCoachLayer
import tools.mo3ta.salo.ui.rajab.rememberCoachMarkTarget
import tools.mo3ta.salo.ui.rajab.RajabMonthCertificateEntryButton
import tools.mo3ta.salo.ui.rajab.RajabMonthCertificateScreen
import tools.mo3ta.salo.ui.rajab.RajabWorksSection
import tools.mo3ta.salo.ui.rajab.ShabanWorksSection
import tools.mo3ta.salo.ui.rajab.rememberRajabMonthCertificateShareAction
import tools.mo3ta.salo.ui.rajab.rememberRajabMonthCertificateSharerDisplayName
import tools.mo3ta.salo.domain.rajab.isShabanMonthOn
import tools.mo3ta.salo.analytics.AnalyticsManager
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.ramadan_prep_done
import tools.mo3ta.salo.generated.resources.ramadan_prep_duration_minutes
import tools.mo3ta.salo.generated.resources.ramadan_prep_empty_body
import tools.mo3ta.salo.generated.resources.ramadan_prep_empty_title
import tools.mo3ta.salo.generated.resources.ramadan_prep_error_body
import tools.mo3ta.salo.generated.resources.ramadan_prep_error_retry
import tools.mo3ta.salo.generated.resources.ramadan_prep_error_title
import tools.mo3ta.salo.generated.resources.ramadan_prep_item_count
import tools.mo3ta.salo.generated.resources.ramadan_prep_lesson_count
import tools.mo3ta.salo.generated.resources.ramadan_prep_offline_notice
import tools.mo3ta.salo.generated.resources.ramadan_prep_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_prep_title
import tools.mo3ta.salo.generated.resources.ramadan_prep_type_course
import tools.mo3ta.salo.generated.resources.ramadan_prep_type_playlist
import tools.mo3ta.salo.generated.resources.ramadan_prep_type_series
import tools.mo3ta.salo.generated.resources.ramadan_prep_type_video
import tools.mo3ta.salo.generated.resources.ramadan_prep_type_webpage
import tools.mo3ta.salo.generated.resources.ramadan_prep_week_label
import tools.mo3ta.salo.generated.resources.ramadan_prep_weekly_plan_title
import tools.mo3ta.salo.presentation.RamadanPrepUiState
import tools.mo3ta.salo.presentation.RamadanPrepViewModel
import tools.mo3ta.salo.ramadanprep.RamadanPrepItem
import tools.mo3ta.salo.ramadanprep.RamadanPrepItemType
import tools.mo3ta.salo.ramadanprep.RamadanPrepSeries
import tools.mo3ta.salo.ramadanprep.RamadanPrepWeekPlan
import tools.mo3ta.salo.ramadanprep.openUrl
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_locked_hint
import tools.mo3ta.salo.ui.showPlatformToast
import tools.mo3ta.salo.data.rajab.RajabMonthCertificateDisplayStore

@Composable
fun RamadanPrepScreen(
    onBack: () -> Unit,
    viewModel: RamadanPrepViewModel = koinViewModel(),
    rajabViewModel: RajabPrepViewModel = koinViewModel(),
    rajabNavigator: RajabNavigator = koinInject(),
) {
    val analyticsManager: AnalyticsManager = koinInject()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val rajabState by rajabViewModel.state.collectAsStateWithLifecycle()

    val coachController: RajabWorksCoachController = koinInject()
    val coachPhase by coachController.phase.collectAsStateWithLifecycle()
    var monthCertificateMonth by remember { mutableStateOf<RajabPrepMonth?>(null) }
    val certificateDisplayStore: RajabMonthCertificateDisplayStore = koinInject()
    var certificateShowSadaqaTotal by remember {
        mutableStateOf(certificateDisplayStore.showSadaqaTotalOnCertificate())
    }
    val highlightRajab = coachPhase == RajabWorksCoachPhase.HighlightRajabSection && rajabState.showRajabSection
    val (rajabWorksTarget, rajabWorksModifier) = rememberCoachMarkTarget(highlightRajab)
    val finishCoach = remember(coachController) { { coachController.finishCoach() } }

    LaunchedEffect(Unit) {
        analyticsManager.logView("RamadanPrepScreen")
        rajabViewModel.onScreenEntered()
    }

    val lockedCertificateHint = stringResource(
        Res.string.rajab_month_certificate_locked_hint,
        rajabPrepMonthCertificateLockHintMonthName(RajabPrepMonth.Rajab),
    )
    val lockedShabanCertificateHint = stringResource(
        Res.string.rajab_month_certificate_locked_hint,
        rajabPrepMonthCertificateLockHintMonthName(RajabPrepMonth.Shaban),
    )
    val onMonthCertificateLockedClick: (RajabPrepMonth) -> Unit = { month ->
        val hint = when (month) {
            RajabPrepMonth.Rajab -> lockedCertificateHint
            RajabPrepMonth.Shaban -> lockedShabanCertificateHint
        }
        showPlatformToast(hint)
    }
    val openCertificate: (RajabPrepMonth) -> Unit = { month ->
        if (!rajabViewModel.monthCertificateUnlocked(month)) {
            onMonthCertificateLockedClick(month)
        } else {
            rajabViewModel.setActivePrepMonth(month)
            certificateShowSadaqaTotal = certificateDisplayStore.showSadaqaTotalOnCertificate()
            monthCertificateMonth = month
        }
    }
    val sharerName = rememberRajabMonthCertificateSharerDisplayName()

    Box(Modifier.fillMaxSize()) {
        RamadanPrepScreenContent(
            state = state,
            onBack = onBack,
            onRetry = viewModel::refresh,
            onItemClick = { item ->
                viewModel.markWatched(item)
            },
            rajabSection = if (rajabState.visible) {
                {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (rajabState.showRajabSection) {
                            RajabWorksSection(
                                state = rajabState,
                                onOpenKhatma = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Rajab)
                                    rajabNavigator.openKhatmaDetail()
                                },
                                onOpenAlBaqara = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Rajab)
                                    rajabNavigator.openAlBaqaraDetail()
                                },
                                onOpenSalawat = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Rajab)
                                    rajabNavigator.openSalawatDetail()
                                },
                                onOpenAdhkar = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Rajab)
                                    rajabNavigator.openAdhkar()
                                },
                                onOpenSadaqah = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Rajab)
                                    rajabNavigator.openSadaqahDetail()
                                },
                                onOpenSilatRahim = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Rajab)
                                    rajabNavigator.openSilatRahimDetail()
                                },
                                onOpenQiyam = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Rajab)
                                    rajabNavigator.openQiyamDetail()
                                },
                                onApplyRajabKhatmaGoal = rajabViewModel::applyRajabKhatmaGoal,
                                showRajabKhatmaCta = isRajabMonthOn(rajabState.today),
                                onOpenMonthCertificate = { openCertificate(RajabPrepMonth.Rajab) },
                                onMonthCertificateLockedClick = {
                                    onMonthCertificateLockedClick(RajabPrepMonth.Rajab)
                                },
                                monthCertificateHighlighted = rajabViewModel.monthCertificateHighlight(RajabPrepMonth.Rajab),
                                monthCertificateUnlocked = rajabViewModel.monthCertificateUnlocked(RajabPrepMonth.Rajab),
                                modifier = Modifier.then(rajabWorksModifier),
                            )
                        } else if (isShabanMonthOn(rajabState.today)) {
                            RajabMonthCertificateEntryButton(
                                highlighted = rajabViewModel.monthCertificateHighlight(RajabPrepMonth.Rajab),
                                locked = !rajabViewModel.monthCertificateUnlocked(RajabPrepMonth.Rajab),
                                onClick = { openCertificate(RajabPrepMonth.Rajab) },
                                onLockedClick = { onMonthCertificateLockedClick(RajabPrepMonth.Rajab) },
                                pastRajabLabel = true,
                            )
                        }
                        if (rajabState.showShabanSection) {
                            ShabanWorksSection(
                                state = rajabState,
                                onOpenKhatma = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Shaban)
                                    rajabNavigator.openKhatmaDetail()
                                },
                                onOpenAlBaqara = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Shaban)
                                    rajabNavigator.openAlBaqaraDetail()
                                },
                                onOpenSalawat = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Shaban)
                                    rajabNavigator.openSalawatDetail()
                                },
                                onOpenAdhkar = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Shaban)
                                    rajabNavigator.openAdhkar()
                                },
                                onOpenSadaqah = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Shaban)
                                    rajabNavigator.openSadaqahDetail()
                                },
                                onOpenSilatRahim = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Shaban)
                                    rajabNavigator.openSilatRahimDetail()
                                },
                                onOpenQiyam = {
                                    rajabViewModel.setActivePrepMonth(RajabPrepMonth.Shaban)
                                    rajabNavigator.openQiyamDetail()
                                },
                                onApplyShabanKhatmaGoal = rajabViewModel::applyShabanKhatmaGoal,
                                showShabanKhatmaCta = isShabanMonthOn(rajabState.today),
                                onOpenMonthCertificate = { openCertificate(RajabPrepMonth.Shaban) },
                                onMonthCertificateLockedClick = {
                                    onMonthCertificateLockedClick(RajabPrepMonth.Shaban)
                                },
                                monthCertificateHighlighted = rajabViewModel.monthCertificateHighlight(RajabPrepMonth.Shaban),
                                monthCertificateUnlocked = rajabViewModel.monthCertificateUnlocked(RajabPrepMonth.Shaban),
                            )
                        }
                    }
                }
            } else {
                null
            },
        )
        monthCertificateMonth?.let { prepMonth ->
            val snapshot = rajabViewModel.monthCertificateSnapshot(prepMonth) ?: return@let
            val shareAction = rememberRajabMonthCertificateShareAction(snapshot, sharerName)
            RajabMonthCertificateScreen(
                snapshot = snapshot,
                sharerDisplayName = sharerName,
                showSadaqaTotal = certificateShowSadaqaTotal,
                onShowSadaqaTotalChange = { checked ->
                    certificateShowSadaqaTotal = checked
                    certificateDisplayStore.setShowSadaqaTotalOnCertificate(checked)
                },
                onDismiss = { monthCertificateMonth = null },
                onShare = shareAction,
            )
        }
        if (highlightRajab) {
            RajabWorksCoachLayer(
                phase = coachPhase,
                stepIndex = RajabWorksCoachPhase.stepIndex(coachPhase),
                targetBounds = rajabWorksTarget.boundsInRoot,
                onNext = finishCoach,
                onDone = finishCoach,
                onSkip = finishCoach,
            )
        }
    }
}

@Composable
fun RamadanPrepScreenContent(
    state: RamadanPrepUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onItemClick: (RamadanPrepItem) -> Unit,
    initialExpandedSeriesIds: Set<String> = emptySet(),
    initialWeeklyPlanExpanded: Boolean = false,
    rajabSection: (@Composable () -> Unit)? = null,
) {
    val uriHandler = LocalUriHandler.current
    var expandedSeriesIds by remember(initialExpandedSeriesIds) {
        mutableStateOf(initialExpandedSeriesIds)
    }
    var weeklyPlanExpanded by remember(initialWeeklyPlanExpanded) {
        mutableStateOf(initialWeeklyPlanExpanded)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RamadanPrepPalette.PageBackground)
            .testTag("ramadan_prep_screen"),
    ) {
        RamadanPrepHeader(onBack = onBack)
        when {
            state.loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = RamadanPrepPalette.HeaderGreen)
                }
            }
            state.loadFailed -> {
                RamadanPrepMessageCard(
                    title = stringResource(Res.string.ramadan_prep_error_title),
                    body = stringResource(Res.string.ramadan_prep_error_body),
                    actionLabel = stringResource(Res.string.ramadan_prep_error_retry),
                    onAction = onRetry,
                    modifier = Modifier.testTag("ramadan_prep_error"),
                )
            }
            state.empty -> {
                RamadanPrepMessageCard(
                    title = stringResource(Res.string.ramadan_prep_empty_title),
                    body = stringResource(Res.string.ramadan_prep_empty_body),
                    modifier = Modifier.testTag("ramadan_prep_empty"),
                )
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    rajabSection?.invoke()
                    if (state.offlineNotice) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RamadanPrepPalette.CreamTag,
                            border = BorderStroke(1.dp, RamadanPrepPalette.GoldStart.copy(alpha = 0.35f)),
                        ) {
                            Text(
                                text = stringResource(Res.string.ramadan_prep_offline_notice),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                color = RamadanPrepPalette.TitleGreen,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                    state.manifest?.weeklyPlan.orEmpty().takeIf { it.isNotEmpty() }?.let { plan ->
                        RamadanPrepWeeklyPlanCard(
                            plan = plan,
                            expanded = weeklyPlanExpanded,
                            onToggle = { weeklyPlanExpanded = !weeklyPlanExpanded },
                        )
                    }
                    state.manifest?.series.orEmpty().forEach { series ->
                        val expanded = series.id in expandedSeriesIds
                        RamadanPrepSeriesCard(
                            series = series,
                            expanded = expanded,
                            watchedIds = state.watchedIds,
                            onToggle = {
                                expandedSeriesIds = if (expanded) {
                                    expandedSeriesIds - series.id
                                } else {
                                    expandedSeriesIds + series.id
                                }
                            },
                            onItemClick = { item ->
                                onItemClick(item)
                                item.openUrl()?.let { url ->
                                    runCatching { uriHandler.openUri(url) }
                                }
                            },
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun RamadanPrepHeader(onBack: () -> Unit) {
    val headerGradient = Brush.verticalGradient(
        listOf(RamadanPrepPalette.HeaderGreenLight, RamadanPrepPalette.HeaderGreen),
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerGradient),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(bottom = 20.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = Color.White,
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(Res.string.ramadan_prep_title),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(Res.string.ramadan_prep_subtitle),
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

@Composable
private fun RamadanPrepWeeklyPlanCard(
    plan: List<RamadanPrepWeekPlan>,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = RamadanPrepPalette.CreamTag,
        border = BorderStroke(1.dp, RamadanPrepPalette.GoldStart.copy(alpha = 0.4f)),
    ) {
        Column(
            Modifier
                .animateContentSize()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .testTag("ramadan_prep_weekly_plan_header"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(Res.string.ramadan_prep_weekly_plan_title),
                    color = RamadanPrepPalette.TitleGreen,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = RamadanPrepPalette.HeaderGreen,
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(Modifier.padding(top = 10.dp)) {
                    plan.forEach { week ->
                        Text(
                            text = "${stringResource(Res.string.ramadan_prep_week_label, week.week)} · ${week.speaker} — ${week.topic}",
                            color = RamadanPrepPalette.BodyMuted,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(vertical = 3.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RamadanPrepSeriesCard(
    series: RamadanPrepSeries,
    expanded: Boolean,
    watchedIds: Set<String>,
    onToggle: () -> Unit,
    onItemClick: (RamadanPrepItem) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = RamadanPrepPalette.CardWhite,
        border = BorderStroke(1.dp, RamadanPrepPalette.CardStroke),
        tonalElevation = 0.dp,
    ) {
        Column(
            Modifier
                .animateContentSize()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .testTag("ramadan_prep_series_header_${series.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = series.title,
                        color = RamadanPrepPalette.TitleGreen,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${series.speaker} · ${stringResource(Res.string.ramadan_prep_item_count, series.items.size)}",
                        color = RamadanPrepPalette.BodyMuted,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = RamadanPrepPalette.HeaderGreen,
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(Modifier.padding(top = 12.dp)) {
                    series.items.forEach { item ->
                        RamadanPrepItemRow(
                            item = item,
                            watched = item.id in watchedIds,
                            onClick = { onItemClick(item) },
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RamadanPrepItemRow(
    item: RamadanPrepItem,
    watched: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = RamadanPrepPalette.PageBackground,
        border = BorderStroke(1.dp, RamadanPrepPalette.CardStroke),
        modifier = Modifier.testTag("ramadan_prep_item_${item.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            Text(
                text = item.title,
                color = RamadanPrepPalette.TitleGreen,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RamadanPrepTypeChip(type = item.type)
                item.lessonCount?.let { count ->
                    Text(
                        text = stringResource(Res.string.ramadan_prep_lesson_count, count),
                        color = RamadanPrepPalette.BodyMuted,
                        fontSize = 12.sp,
                    )
                }
                item.durationMinutes?.let { minutes ->
                    Text(
                        text = stringResource(Res.string.ramadan_prep_duration_minutes, minutes),
                        color = RamadanPrepPalette.BodyMuted,
                        fontSize = 12.sp,
                    )
                }
            }
            if (watched) {
                Spacer(Modifier.height(8.dp))
                RamadanPrepWatchedBadge()
            }
        }
    }
}

@Composable
private fun RamadanPrepTypeChip(type: RamadanPrepItemType) {
    val label = when (type) {
        RamadanPrepItemType.VIDEO -> stringResource(Res.string.ramadan_prep_type_video)
        RamadanPrepItemType.PLAYLIST -> stringResource(Res.string.ramadan_prep_type_playlist)
        RamadanPrepItemType.SERIES -> stringResource(Res.string.ramadan_prep_type_series)
        RamadanPrepItemType.COURSE -> stringResource(Res.string.ramadan_prep_type_course)
        RamadanPrepItemType.WEBPAGE -> stringResource(Res.string.ramadan_prep_type_webpage)
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = RamadanPrepPalette.AccentMintSoft.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, RamadanPrepPalette.HeaderGreenLight.copy(alpha = 0.45f)),
    ) {
        Text(
            text = label,
            modifier = Modifier
                .testTag("ramadan_prep_type_${type.name.lowercase()}")
                .padding(horizontal = 8.dp, vertical = 3.dp),
            color = RamadanPrepPalette.TitleGreen,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun RamadanPrepWatchedBadge() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.testTag("ramadan_prep_watched_badge"),
    ) {
        Icon(
            Icons.Default.Check,
            contentDescription = null,
            tint = RamadanPrepPalette.DoneGreen,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(Res.string.ramadan_prep_done),
            color = RamadanPrepPalette.DoneGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun RamadanPrepMessageCard(
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(RamadanPrepPalette.AccentMintSoft.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (actionLabel != null) Icons.Default.Refresh else Icons.Default.VideocamOff,
                contentDescription = null,
                tint = RamadanPrepPalette.HeaderGreen,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            color = RamadanPrepPalette.TitleGreen,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            color = RamadanPrepPalette.BodyMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onAction) {
                Text(actionLabel, color = RamadanPrepPalette.HeaderGreenLight)
            }
        }
    }
}
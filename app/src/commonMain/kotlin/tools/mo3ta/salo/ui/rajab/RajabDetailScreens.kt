package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.collectAsState
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.domain.rajab.RAJAB_SALAWAT_DAILY_TARGET
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.formatRajabWirdDateLine
import tools.mo3ta.salo.domain.rajab.RajabPrepMonth
import tools.mo3ta.salo.domain.rajab.isRajabMonthOn
import tools.mo3ta.salo.domain.rajab.isShabanMonthOn
import tools.mo3ta.salo.domain.rajab.formatRajabDistinctMushafPagesPhrase
import tools.mo3ta.salo.domain.rajab.formatRajabKhatmaDailyProgress
import tools.mo3ta.salo.domain.rajab.formatRajabPagesPerDay
import tools.mo3ta.salo.domain.rajab.formatRajabSalawatDailyProgress
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_albaqara_title
import tools.mo3ta.salo.generated.resources.rajab_khatma_distinct_pages_month
import tools.mo3ta.salo.generated.resources.rajab_khatma_progress
import tools.mo3ta.salo.generated.resources.rajab_khatma_rajab_goal_cta
import tools.mo3ta.salo.generated.resources.shaban_khatma_shaban_goal_cta
import tools.mo3ta.salo.generated.resources.khatma_continue_last
import tools.mo3ta.salo.generated.resources.rajab_khatma_title
import tools.mo3ta.salo.generated.resources.rajab_wird_open_challenge
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.domain.alBaqaraMushafResumePage
import tools.mo3ta.salo.data.quran.MushafLastPageReader
import tools.mo3ta.salo.ui.quran.mushafReaderAvailable
import org.koin.compose.koinInject
import tools.mo3ta.salo.generated.resources.rajab_salawat_progress
import tools.mo3ta.salo.generated.resources.rajab_salawat_title
import tools.mo3ta.salo.presentation.RajabPrepViewModel
import tools.mo3ta.salo.ui.components.DailyWirdCompletionCard

object RajabDetailTags {
    const val KHATMA_SCREEN = "rajab_khatma_detail_screen"
    const val ALBAQARA_SCREEN = "rajab_albaqara_detail_screen"
    const val OPEN_CHALLENGE = "rajab_wird_open_challenge_button"
    const val CONTINUE_MUSHAF = "rajab_wird_continue_mushaf_button"
}

@Composable
fun RajabKhatmaDetailScreen(
    onBack: () -> Unit,
    onOpenQuranChallenge: () -> Unit,
    onOpenMushafAtPage: (Int) -> Unit,
    viewModel: RajabPrepViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val prepMonth by viewModel.activePrepMonth.collectAsState()
    LaunchedEffect(Unit) { viewModel.onScreenEntered() }
    val today = state.today
    val attestedKhatma = RajabWirdId.KhatmaWird in state.attestedWirdIds
    val shareAction = rememberRajabWirdShareAction(RajabWirdId.KhatmaWird, today, attestedKhatma)
    val sharerName = rememberRajabWirdSharerDisplayName(RajabWirdId.KhatmaWird)
    RajabDetailScaffold(
        title = stringResource(Res.string.rajab_khatma_title),
        onBack = onBack,
        screenTestTag = RajabDetailTags.KHATMA_SCREEN,
    ) {
        DailyWirdCompletionCard(
            badgeLabel = rajabWirdBadgeLabel(RajabWirdId.KhatmaWird),
            title = rajabWirdTitle(RajabWirdId.KhatmaWird, today),
            dateLine = formatRajabWirdDateLine(today),
            communityCount = state.communityCounts[RajabWirdId.KhatmaWird],
            communityLoading = state.communityCountsLoading,
            objectiveDone = state.khatmaWirdDone,
            attested = attestedKhatma,
            onAttest = {},
            onShare = shareAction,
            hexBandLabel = rajabWirdHexBandLabel(RajabWirdId.KhatmaWird),
            sharerDisplayName = sharerName,
            showShareAction = attestedKhatma,
        )
        Spacer(Modifier.height(12.dp))
        RajabWirdReadingActions(
            mushafEnabled = mushafReaderAvailable,
            onOpenChallenge = onOpenQuranChallenge,
            onContinueMushaf = {
                val last = state.khatmaLastPage
                val page = last?.let { (it + 1).coerceAtMost(KHATMA_PAGE_COUNT) } ?: 1
                onOpenMushafAtPage(page)
            },
        )
        if (state.khatmaWirdTarget > 0) {
            Spacer(Modifier.height(14.dp))
            RajabDetailProgressPanel(
                label = stringResource(
                    Res.string.rajab_khatma_progress,
                    formatRajabKhatmaDailyProgress(state.khatmaTodayNew, state.khatmaWirdTarget),
                ),
                progress = state.khatmaTodayNew.toFloat() / state.khatmaWirdTarget,
            )
        }
        val distinctMonth = when (prepMonth) {
            RajabPrepMonth.Rajab -> state.khatmaDistinctPagesRajabMonth
            RajabPrepMonth.Shaban -> state.khatmaDistinctPagesShabanMonth
        }
        if (distinctMonth > 0) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(
                    Res.string.rajab_khatma_distinct_pages_month,
                    formatRajabDistinctMushafPagesPhrase(distinctMonth),
                ),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                color = RajabUiTheme.bodyText(),
                textAlign = TextAlign.Start,
            )
        }
        val rajabPagesPreview = state.khatmaRajabPagesPreview
        val shabanPagesPreview = state.khatmaShabanPagesPreview
        when (prepMonth) {
            RajabPrepMonth.Rajab -> if (isRajabMonthOn(today) && rajabPagesPreview != null && !state.khatmaGoalIsRajabEnd) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = viewModel::applyRajabKhatmaGoal,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        stringResource(
                            Res.string.rajab_khatma_rajab_goal_cta,
                            formatRajabPagesPerDay(rajabPagesPreview),
                        ),
                        color = RajabUiTheme.accent(),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            RajabPrepMonth.Shaban -> if (isShabanMonthOn(today) && shabanPagesPreview != null && !state.khatmaGoalIsShabanEnd) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = viewModel::applyShabanKhatmaGoal,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        stringResource(
                            Res.string.shaban_khatma_shaban_goal_cta,
                            formatRajabPagesPerDay(shabanPagesPreview),
                        ),
                        color = RajabUiTheme.accent(),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
fun RajabAlBaqaraDetailScreen(
    onBack: () -> Unit,
    onOpenAlBaqaraChallenge: () -> Unit,
    onOpenMushafAtPage: (Int) -> Unit,
    viewModel: RajabPrepViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val mushafLastPage = koinInject<MushafLastPageReader>()
    LaunchedEffect(Unit) { viewModel.onScreenEntered() }
    val attestedAlBaqara = RajabWirdId.AlBaqara in state.attestedWirdIds
    val shareAction = rememberRajabWirdShareAction(RajabWirdId.AlBaqara, state.today, attestedAlBaqara)
    val sharerName = rememberRajabWirdSharerDisplayName(RajabWirdId.AlBaqara)
    RajabDetailScaffold(
        title = stringResource(Res.string.rajab_albaqara_title),
        onBack = onBack,
        screenTestTag = RajabDetailTags.ALBAQARA_SCREEN,
    ) {
        DailyWirdCompletionCard(
            badgeLabel = rajabWirdBadgeLabel(RajabWirdId.AlBaqara),
            title = rajabWirdTitle(RajabWirdId.AlBaqara, state.today),
            dateLine = formatRajabWirdDateLine(state.today),
            communityCount = state.communityCounts[RajabWirdId.AlBaqara],
            communityLoading = state.communityCountsLoading,
            objectiveDone = state.alBaqaraDone,
            attested = attestedAlBaqara,
            onAttest = {},
            onShare = shareAction,
            hexBandLabel = rajabWirdHexBandLabel(RajabWirdId.AlBaqara),
            sharerDisplayName = sharerName,
            showShareAction = attestedAlBaqara,
        )
        Spacer(Modifier.height(12.dp))
        RajabWirdReadingActions(
            mushafEnabled = mushafReaderAvailable,
            onOpenChallenge = onOpenAlBaqaraChallenge,
            onContinueMushaf = {
                onOpenMushafAtPage(alBaqaraMushafResumePage(mushafLastPage.lastOpenedPage()))
            },
        )
    }
}

@Composable
fun RajabSalawatDetailScreen(
    onBack: () -> Unit,
    onOpenMainSalawat: () -> Unit,
    viewModel: RajabPrepViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val attestedSalawat = RajabWirdId.Salawat1000 in state.attestedWirdIds
    val shareAction = rememberRajabWirdShareAction(RajabWirdId.Salawat1000, state.today, attestedSalawat)
    val sharerName = rememberRajabWirdSharerDisplayName(RajabWirdId.Salawat1000)
    RajabDetailScaffold(title = stringResource(Res.string.rajab_salawat_title), onBack = onBack) {
        DailyWirdCompletionCard(
            badgeLabel = rajabWirdBadgeLabel(RajabWirdId.Salawat1000),
            title = rajabWirdTitle(RajabWirdId.Salawat1000, state.today),
            dateLine = formatRajabWirdDateLine(state.today),
            communityCount = state.communityCounts[RajabWirdId.Salawat1000],
            communityLoading = state.communityCountsLoading,
            objectiveDone = state.salawatDone,
            attested = attestedSalawat,
            onAttest = {},
            onShare = shareAction,
            hexBandLabel = rajabWirdHexBandLabel(RajabWirdId.Salawat1000),
            sharerDisplayName = sharerName,
            showShareAction = attestedSalawat,
        )
        Spacer(Modifier.height(14.dp))
        RajabDetailProgressPanel(
            label = stringResource(
                Res.string.rajab_salawat_progress,
                formatRajabSalawatDailyProgress(state.salawatToday, RAJAB_SALAWAT_DAILY_TARGET),
            ),
            progress = state.salawatToday.toFloat() / RAJAB_SALAWAT_DAILY_TARGET,
        )
    }
}

@Composable
private fun RajabWirdReadingActions(
    mushafEnabled: Boolean,
    onOpenChallenge: () -> Unit,
    onContinueMushaf: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
            onClick = onOpenChallenge,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(RajabDetailTags.OPEN_CHALLENGE),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                stringResource(Res.string.rajab_wird_open_challenge),
                color = RajabUiTheme.accent(),
                fontWeight = FontWeight.SemiBold,
            )
        }
        if (mushafEnabled) {
            OutlinedButton(
                onClick = onContinueMushaf,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(RajabDetailTags.CONTINUE_MUSHAF),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    stringResource(Res.string.khatma_continue_last),
                    color = RajabUiTheme.accent(),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun RajabDetailProgressPanel(label: String, progress: Float) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = RajabUiTheme.cardSurface(),
        border = androidx.compose.foundation.BorderStroke(1.dp, RajabUiTheme.border()),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = RajabUiTheme.bodyText(),
            )
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                color = RajabUiTheme.accent(),
                trackColor = RajabUiTheme.trackColor(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RajabDetailScaffold(
    title: String,
    onBack: () -> Unit,
    screenTestTag: String? = null,
    content: @Composable () -> Unit,
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .then(if (screenTestTag != null) Modifier.testTag(screenTestTag) else Modifier),
        containerColor = RajabUiTheme.pageBackground(),
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RajabUiTheme.pageBackground(),
                    titleContentColor = RajabUiTheme.titleText(),
                ),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            content()
        }
    }
}
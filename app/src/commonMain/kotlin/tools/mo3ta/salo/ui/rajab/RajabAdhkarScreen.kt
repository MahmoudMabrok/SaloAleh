package tools.mo3ta.salo.ui.rajab

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.rajab.RajabNavigator
import tools.mo3ta.salo.data.rajab.RajabAdhkarItem
import tools.mo3ta.salo.data.rajab.RajabAdhkarPeriod
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.formatRajabWirdDateLine
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_adhkar_screen_title
import tools.mo3ta.salo.generated.resources.rajab_adhkar_tab_evening
import tools.mo3ta.salo.generated.resources.rajab_adhkar_tab_morning
import tools.mo3ta.salo.presentation.RajabAdhkarViewModel
import tools.mo3ta.salo.presentation.RajabPrepViewModel
import tools.mo3ta.salo.ui.components.DailyWirdCompletionCard
import tools.mo3ta.salo.ui.components.rajabRippleClickable
import tools.mo3ta.salo.ui.performSuccessHaptic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RajabAdhkarScreen(
    onBack: () -> Unit,
    adhkarViewModel: RajabAdhkarViewModel = koinViewModel(),
    rajabViewModel: RajabPrepViewModel = koinViewModel(),
) {
    val rajabNavigator: RajabNavigator = koinInject()
    val adhkar by adhkarViewModel.state.collectAsStateWithLifecycle()
    val rajab by rajabViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        val period = rajabNavigator.pendingAdhkarPeriod
        if (period != null) {
            adhkarViewModel.selectPeriod(period)
            rajabNavigator.pendingAdhkarPeriod = null
        }
    }
    val period = adhkar.period
    val wirdId = if (period == RajabAdhkarPeriod.Morning) RajabWirdId.AdhkarMorning else RajabWirdId.AdhkarEvening
    val objectiveDone = if (period == RajabAdhkarPeriod.Morning) rajab.adhkarMorningDone else rajab.adhkarEveningDone
    val attested = wirdId in rajab.attestedWirdIds
    val shareAction = rememberRajabWirdShareAction(wirdId, rajab.today, attested)
    val sharerName = rememberRajabWirdSharerDisplayName(wirdId)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = RajabUiTheme.pageBackground(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.rajab_adhkar_screen_title),
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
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
                .padding(padding),
        ) {
            TabRow(
                selectedTabIndex = if (period == RajabAdhkarPeriod.Morning) 0 else 1,
                containerColor = RajabUiTheme.cardSurface(),
            ) {
                Tab(
                    selected = period == RajabAdhkarPeriod.Morning,
                    onClick = { adhkarViewModel.selectPeriod(RajabAdhkarPeriod.Morning) },
                    text = { Text(stringResource(Res.string.rajab_adhkar_tab_morning)) },
                )
                Tab(
                    selected = period == RajabAdhkarPeriod.Evening,
                    onClick = { adhkarViewModel.selectPeriod(RajabAdhkarPeriod.Evening) },
                    text = { Text(stringResource(Res.string.rajab_adhkar_tab_evening)) },
                )
            }
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DailyWirdCompletionCard(
                    badgeLabel = rajabWirdBadgeLabel(wirdId),
                    title = rajabWirdTitle(wirdId, rajab.today),
                    dateLine = formatRajabWirdDateLine(rajab.today),
                    communityCount = rajab.communityCounts[wirdId],
                    communityLoading = rajab.communityCountsLoading,
                    objectiveDone = objectiveDone,
                    attested = attested,
                    onAttest = {},
                    onShare = shareAction,
                    hexBandLabel = rajabWirdHexBandLabel(wirdId),
                    sharerDisplayName = sharerName,
                    showShareAction = attested,
                )
                adhkar.items.forEach { item ->
                    val count = adhkar.counts[item.id] ?: 0
                    RajabAdhkarDhikrCard(
                        item = item,
                        count = count,
                        onTap = {
                            val before = count
                            adhkarViewModel.tapDhikr(item.id)
                            if (before + 1 >= item.targetCount) {
                                performSuccessHaptic()
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun RajabAdhkarDhikrCard(
    item: RajabAdhkarItem,
    count: Int,
    onTap: () -> Unit,
) {
    val done = count >= item.targetCount
    val progress = (count.toFloat() / item.targetCount).coerceIn(0f, 1f)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = RajabUiTheme.cardSurface(),
        border = androidx.compose.foundation.BorderStroke(1.dp, RajabUiTheme.border()),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .rajabRippleClickable(onClick = onTap),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnimatedVisibility(
                        visible = !done,
                        enter = expandVertically(),
                        exit = shrinkVertically(),
                    ) {
                        Text(
                            text = item.textForUi(),
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 17.sp,
                            lineHeight = 30.sp,
                            color = RajabUiTheme.titleText(),
                        )
                    }
                    if (done) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = RajabUiTheme.accent(),
                            )
                            Text(
                                text = item.collapsedLabel(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 26.sp,
                                color = RajabUiTheme.bodyText(),
                            )
                        }
                    }
                    Text(
                        text = item.source,
                        style = MaterialTheme.typography.labelMedium,
                        color = RajabUiTheme.mutedText(),
                        lineHeight = 18.sp,
                    )
                }
                Text(
                    text = "${count.toArabicDigits()} / ${item.targetCount.toArabicDigits()}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (done) RajabUiTheme.accent() else RajabUiTheme.bodyText(),
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = RajabUiTheme.accent(),
                trackColor = RajabUiTheme.trackColor(),
            )
        }
    }
}
package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.formatRajabWirdDateLine
import tools.mo3ta.salo.rajab.RajabNavigator
import tools.mo3ta.salo.rajab.RajabNavigator.DeedTab
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_deed_attest_cta
import tools.mo3ta.salo.generated.resources.rajab_deed_detail_title
import tools.mo3ta.salo.generated.resources.rajab_deed_tab_sadaqah
import tools.mo3ta.salo.generated.resources.rajab_deed_tab_silat_rahim
import tools.mo3ta.salo.presentation.RajabPrepViewModel
import tools.mo3ta.salo.ui.components.DailyWirdCompletionCard
import tools.mo3ta.salo.ui.performSuccessHaptic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RajabDeedDetailScreen(
    onBack: () -> Unit,
    viewModel: RajabPrepViewModel = koinViewModel(),
) {
    val rajabNavigator: RajabNavigator = koinInject()
    val state by viewModel.state.collectAsStateWithLifecycle()

    val tab = remember {
        val initial = if (rajabNavigator.pendingDeedTab != null) {
            // Consume the pending deep-link tab exactly once.
            val consumed = rajabNavigator.pendingDeedTab
            rajabNavigator.pendingDeedTab = null
            consumed
        } else {
            null
        }
        mutableStateOf(initial ?: DeedTab.Sadaqah)
    }
    val currentTab = tab.value
    val wirdId = when (currentTab) {
        DeedTab.Sadaqah -> RajabWirdId.Sadaqah
        DeedTab.SilatRahim -> RajabWirdId.SilatRahim
    }
    val attested = wirdId in state.attestedWirdIds
    val shareAction = rememberRajabWirdShareAction(wirdId, state.today, attested)
    val sharerName = rememberRajabWirdSharerDisplayName()

    RajabDetailScaffold(
        title = stringResource(Res.string.rajab_deed_detail_title),
        onBack = onBack,
    ) {
        TabRow(
            selectedTabIndex = if (currentTab == DeedTab.Sadaqah) 0 else 1,
            containerColor = RajabUiTheme.cardSurface(),
        ) {
            Tab(
                selected = currentTab == DeedTab.Sadaqah,
                onClick = { tab.value = DeedTab.Sadaqah },
            ) {
                Text(stringResource(Res.string.rajab_deed_tab_sadaqah))
            }
            Tab(
                selected = currentTab == DeedTab.SilatRahim,
                onClick = { tab.value = DeedTab.SilatRahim },
            ) {
                Text(stringResource(Res.string.rajab_deed_tab_silat_rahim))
            }
        }
        Spacer(Modifier.height(14.dp))
        DailyWirdCompletionCard(
            badgeLabel = rajabWirdBadgeLabel(wirdId),
            title = rajabWirdTitle(wirdId, state.today),
            dateLine = formatRajabWirdDateLine(state.today),
            communityCount = state.communityCounts[wirdId],
            communityLoading = state.communityCountsLoading,
            objectiveDone = attested,
            attested = attested,
            onAttest = {},
            onShare = shareAction,
            hexBandLabel = rajabWirdHexBandLabel(wirdId),
            sharerDisplayName = sharerName,
            showShareAction = attested,
        )
        if (!attested) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    performSuccessHaptic()
                    viewModel.attestDeed(wirdId, viewModel.activePrepMonth.value)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = RajabUiTheme.accent(),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(Res.string.rajab_deed_attest_cta),
                    color = RajabUiTheme.accent(),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

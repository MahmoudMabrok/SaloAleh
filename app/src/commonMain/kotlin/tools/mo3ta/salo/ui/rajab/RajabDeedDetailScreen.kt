package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import tools.mo3ta.salo.generated.resources.rajab_sadaqa_add_amount
import tools.mo3ta.salo.generated.resources.rajab_sadaqa_amount_hint
import tools.mo3ta.salo.generated.resources.rajab_sadaqa_community_month_total
import tools.mo3ta.salo.generated.resources.rajab_sadaqa_community_today_total
import tools.mo3ta.salo.generated.resources.rajab_sadaqa_month_total
import tools.mo3ta.salo.generated.resources.rajab_sadaqa_today_total
import tools.mo3ta.salo.presentation.RajabPrepViewModel
import tools.mo3ta.salo.ui.components.DailyWirdCompletionCard
import tools.mo3ta.salo.ui.performSuccessHaptic
import tools.mo3ta.salo.ui.toArabicIndicDigits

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
    val sharerName = rememberRajabWirdSharerDisplayName(wirdId)
    var amountWestern by remember { mutableStateOf("") }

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
        if (currentTab == DeedTab.Sadaqah) {
            Spacer(Modifier.height(10.dp))
            Column(Modifier.fillMaxWidth(), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
                Text(
                    stringResource(
                        Res.string.rajab_sadaqa_community_today_total,
                        formatRajabAmountLabel(state.communitySadaqaTodayTotal),
                    ),
                    color = RajabUiTheme.bodyText(),
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    stringResource(
                        Res.string.rajab_sadaqa_community_month_total,
                        formatRajabAmountLabel(state.communitySadaqaMonthTotal),
                    ),
                    color = RajabUiTheme.bodyText(),
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    stringResource(
                        Res.string.rajab_sadaqa_today_total,
                        formatRajabAmountLabel(state.sadaqaDailyTotal),
                    ),
                    color = RajabUiTheme.mutedText(),
                )
                Text(
                    stringResource(
                        Res.string.rajab_sadaqa_month_total,
                        formatRajabAmountLabel(state.sadaqaMonthlyTotal),
                    ),
                    color = RajabUiTheme.mutedText(),
                )
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = amountWestern.toArabicIndicDigits(),
                onValueChange = { amountWestern = filterRajabNumericInput(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(Res.string.rajab_sadaqa_amount_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
        }
        if (!attested) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    performSuccessHaptic()
                    val amount = amountWestern.toLongOrNull()
                    viewModel.attestDeed(
                        wirdId,
                        viewModel.activePrepMonth.value,
                        sadaqaAmount = if (currentTab == DeedTab.Sadaqah) amount else null,
                    )
                    amountWestern = ""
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
        } else if (currentTab == DeedTab.Sadaqah) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    val amount = amountWestern.toLongOrNull() ?: return@OutlinedButton
                    performSuccessHaptic()
                    viewModel.addSadaqaAmount(amount)
                    amountWestern = ""
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                enabled = amountWestern.isNotBlank(),
            ) {
                Text(
                    stringResource(Res.string.rajab_sadaqa_add_amount),
                    color = RajabUiTheme.accent(),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
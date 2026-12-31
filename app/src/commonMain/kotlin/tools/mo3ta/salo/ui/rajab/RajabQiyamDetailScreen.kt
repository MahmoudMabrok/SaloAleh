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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.formatRajabWirdDateLine
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_qiyam_attest_cta
import tools.mo3ta.salo.generated.resources.rajab_qiyam_hadith
import tools.mo3ta.salo.generated.resources.rajab_qiyam_hadith_sanad
import tools.mo3ta.salo.generated.resources.rajab_qiyam_screen_title
import tools.mo3ta.salo.presentation.RajabPrepViewModel
import tools.mo3ta.salo.ui.components.DailyWirdCompletionCard
import tools.mo3ta.salo.ui.performSuccessHaptic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RajabQiyamDetailScreen(
    onBack: () -> Unit,
    viewModel: RajabPrepViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val wirdId = RajabWirdId.QiyamLayl
    val attested = wirdId in state.attestedWirdIds
    val shareAction = rememberRajabWirdShareAction(wirdId, state.today, attested)
    val sharerName = rememberRajabWirdSharerDisplayName(wirdId)

    RajabDetailScaffold(
        title = stringResource(Res.string.rajab_qiyam_screen_title),
        onBack = onBack,
    ) {
        Text(
            text = stringResource(Res.string.rajab_qiyam_hadith),
            color = RajabUiTheme.bodyText(),
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(Res.string.rajab_qiyam_hadith_sanad),
            color = RajabUiTheme.mutedText(),
            lineHeight = 20.sp,
            fontSize = 13.sp,
        )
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
                    stringResource(Res.string.rajab_qiyam_attest_cta),
                    color = RajabUiTheme.accent(),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
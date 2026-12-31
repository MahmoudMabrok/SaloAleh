package tools.mo3ta.salo.ui.rajab

import androidx.compose.runtime.Composable
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.presentation.RajabPrepViewModel
import tools.mo3ta.salo.presentation.RajabWorksUiState

@Composable
fun RajabWirdRewardOverlay(
    wirdId: RajabWirdId,
    state: RajabWorksUiState,
    viewModel: RajabPrepViewModel,
) {
    val shareAction = rememberRajabWirdShareAction(wirdId, state.today, attested = true)
    val sharerName = rememberRajabWirdSharerDisplayName(wirdId)
    RajabWirdCompletionRewardScreen(
        wirdId = wirdId,
        today = state.today,
        communityCount = state.communityCounts[wirdId],
        communityLoading = state.communityCountsLoading,
        onCelebrationAcknowledged = { viewModel.acknowledgeCelebration(wirdId) },
        onDismiss = viewModel::dismissCelebration,
        onShare = shareAction,
        sharerDisplayName = sharerName,
    )
}
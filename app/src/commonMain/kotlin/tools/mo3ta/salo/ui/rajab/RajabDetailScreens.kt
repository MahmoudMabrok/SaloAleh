package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.domain.rajab.RAJAB_SALAWAT_DAILY_TARGET
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.formatRajabWirdDateLine
import tools.mo3ta.salo.domain.rajab.isRajabMonthOn
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_albaqara_title
import tools.mo3ta.salo.generated.resources.rajab_khatma_rajab_goal_cta
import tools.mo3ta.salo.generated.resources.rajab_khatma_title
import tools.mo3ta.salo.generated.resources.rajab_salawat_progress
import tools.mo3ta.salo.generated.resources.rajab_salawat_title
import tools.mo3ta.salo.presentation.RajabPrepViewModel
import tools.mo3ta.salo.ui.components.DailyWirdCompletionCard
import tools.mo3ta.salo.ui.quran.QuranColors

@Composable
fun RajabKhatmaDetailScreen(
    onBack: () -> Unit,
    onOpenQuran: () -> Unit,
    viewModel: RajabPrepViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val today = state.today
    val shareAction = rememberRajabWirdShareAction(RajabWirdId.KhatmaWird)
    RajabDetailScaffold(title = stringResource(Res.string.rajab_khatma_title), onBack = onBack) {
        DailyWirdCompletionCard(
            badgeLabel = rajabWirdBadgeLabel(RajabWirdId.KhatmaWird),
            title = rajabWirdTitle(RajabWirdId.KhatmaWird, today),
            dateLine = formatRajabWirdDateLine(today),
            communityCount = state.communityCounts[RajabWirdId.KhatmaWird],
            objectiveDone = state.khatmaWirdDone,
            attested = viewModel.isAttested(RajabWirdId.KhatmaWird),
            onAttest = { viewModel.attestWird(RajabWirdId.KhatmaWird, state.khatmaWirdDone) },
            onShare = shareAction,
            openChallenge = if (!state.khatmaWirdDone) onOpenQuran else null,
        )
        val rajabPagesPreview = state.khatmaRajabPagesPreview
        if (isRajabMonthOn(today) && rajabPagesPreview != null && !state.khatmaGoalIsRajabEnd) {
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = viewModel::applyRajabKhatmaGoal) {
                Text(
                    stringResource(
                        Res.string.rajab_khatma_rajab_goal_cta,
                        rajabPagesPreview.toArabicDigits(),
                    ),
                    color = QuranColors.LightTeal,
                )
            }
        }
    }
}

@Composable
fun RajabAlBaqaraDetailScreen(
    onBack: () -> Unit,
    onOpenAlBaqara: () -> Unit,
    viewModel: RajabPrepViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val shareAction = rememberRajabWirdShareAction(RajabWirdId.AlBaqara)
    RajabDetailScaffold(title = stringResource(Res.string.rajab_albaqara_title), onBack = onBack) {
        DailyWirdCompletionCard(
            badgeLabel = rajabWirdBadgeLabel(RajabWirdId.AlBaqara),
            title = rajabWirdTitle(RajabWirdId.AlBaqara, state.today),
            dateLine = formatRajabWirdDateLine(state.today),
            communityCount = state.communityCounts[RajabWirdId.AlBaqara],
            objectiveDone = state.alBaqaraDone,
            attested = viewModel.isAttested(RajabWirdId.AlBaqara),
            onAttest = { viewModel.attestWird(RajabWirdId.AlBaqara, state.alBaqaraDone) },
            onShare = shareAction,
            openChallenge = if (!state.alBaqaraDone) onOpenAlBaqara else null,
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
    val shareAction = rememberRajabWirdShareAction(RajabWirdId.Salawat1000)
    RajabDetailScaffold(title = stringResource(Res.string.rajab_salawat_title), onBack = onBack) {
        DailyWirdCompletionCard(
            badgeLabel = rajabWirdBadgeLabel(RajabWirdId.Salawat1000),
            title = rajabWirdTitle(RajabWirdId.Salawat1000, state.today),
            dateLine = formatRajabWirdDateLine(state.today),
            communityCount = state.communityCounts[RajabWirdId.Salawat1000],
            objectiveDone = state.salawatDone,
            attested = viewModel.isAttested(RajabWirdId.Salawat1000),
            onAttest = { viewModel.attestWird(RajabWirdId.Salawat1000, state.salawatDone) },
            onShare = shareAction,
            openChallenge = if (!state.salawatDone) onOpenMainSalawat else null,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(
                Res.string.rajab_salawat_progress,
                state.salawatToday.toArabicDigits(),
                RAJAB_SALAWAT_DAILY_TARGET.toArabicDigits(),
            ),
        )
        LinearProgressIndicator(
            progress = { (state.salawatToday.toFloat() / RAJAB_SALAWAT_DAILY_TARGET).coerceIn(0f, 1f) },
            modifier = Modifier.padding(top = 8.dp),
            color = QuranColors.LightTeal,
        )
    }
}

@Composable
private fun RajabDetailScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8F6))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
        }
        Text(text = title, modifier = Modifier.padding(bottom = 12.dp))
        content()
    }
}
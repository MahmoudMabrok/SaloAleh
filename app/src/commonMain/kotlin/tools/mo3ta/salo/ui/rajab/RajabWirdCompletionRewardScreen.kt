package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.daily_wird_share
import tools.mo3ta.salo.generated.resources.rajab_wird_reward_close
import tools.mo3ta.salo.generated.resources.rajab_wird_reward_title
import tools.mo3ta.salo.ui.PlatformBackHandler
import tools.mo3ta.salo.ui.components.DailyWirdCompletionCard
import tools.mo3ta.salo.ui.performSuccessHaptic

object RajabWirdRewardTags {
    const val SCREEN = "rajab_wird_reward_screen"
}

@Composable
fun RajabWirdCompletionRewardScreen(
    wirdId: RajabWirdId,
    today: LocalDate,
    communityCount: Int?,
    communityLoading: Boolean,
    onCelebrationAcknowledged: () -> Unit,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    sharerDisplayName: String?,
) {
    LaunchedEffect(wirdId) {
        performSuccessHaptic()
        onCelebrationAcknowledged()
    }
    PlatformBackHandler(enabled = true, onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RajabUiTheme.pageBackground())
            .testTag(RajabWirdRewardTags.SCREEN),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(Res.string.rajab_wird_reward_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = RajabUiTheme.titleText(),
                textAlign = TextAlign.Center,
            )
            DailyWirdCompletionCard(
                badgeLabel = rajabWirdBadgeLabel(wirdId),
                title = rajabWirdTitle(wirdId, today),
                dateLine = tools.mo3ta.salo.domain.rajab.formatRajabWirdDateLine(today),
                communityCount = communityCount,
                communityLoading = communityLoading,
                objectiveDone = true,
                attested = true,
                onAttest = {},
                onShare = onShare,
                hexBandLabel = rajabWirdHexBandLabel(wirdId),
                sharerDisplayName = sharerDisplayName,
                showSharerByline = true,
                showShareAction = false,
            )
            Button(
                onClick = onShare,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RajabUiTheme.accent(),
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(stringResource(Res.string.daily_wird_share), fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.Share, contentDescription = null)
            }
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(Res.string.rajab_wird_reward_close),
                    color = RajabUiTheme.bodyText(),
                    fontSize = 15.sp,
                )
            }
        }
    }
}
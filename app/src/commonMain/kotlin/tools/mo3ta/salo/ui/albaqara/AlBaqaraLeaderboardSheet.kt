package tools.mo3ta.salo.ui.albaqara

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.AlBaqaraLeaderboardEntry
import tools.mo3ta.salo.ui.components.ChallengeLeaderboardRow
import tools.mo3ta.salo.ui.components.ChallengeLeaderboardRowColors
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.albaqara_count_unit
import tools.mo3ta.salo.generated.resources.albaqara_leaderboard_empty
import tools.mo3ta.salo.generated.resources.albaqara_leaderboard_rank_new
import tools.mo3ta.salo.generated.resources.albaqara_leaderboard_title
import tools.mo3ta.salo.generated.resources.albaqara_rank_subtitle

private fun alBaqaraRowColors() = ChallengeLeaderboardRowColors(
    ink = AlBaqaraColors.Ink,
    muted = AlBaqaraColors.Muted,
    accent = AlBaqaraColors.Accent,
    lightAccent = AlBaqaraColors.LightAccent,
    avatarTrack = AlBaqaraColors.Track,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlBaqaraLeaderboardSheet(
    entries: List<AlBaqaraLeaderboardEntry>,
    currentUid: String,
    participantCount: Int,
    isLoading: Boolean,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AlBaqaraColors.Cream,
        contentColor = AlBaqaraColors.Ink,
    ) {
        AlBaqaraLeaderboardPanel(
            entries = entries,
            currentUid = currentUid,
            participantCount = participantCount,
            isLoading = isLoading,
            modifier = Modifier.padding(bottom = 32.dp),
        )
    }
}

@Composable
internal fun AlBaqaraLeaderboardPanel(
    entries: List<AlBaqaraLeaderboardEntry>,
    currentUid: String,
    participantCount: Int,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SheetHeader(participantCount = participantCount)

        HorizontalDivider(color = AlBaqaraColors.Stroke, modifier = Modifier.padding(horizontal = 20.dp))

        Spacer(Modifier.height(8.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = AlBaqaraColors.Accent,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }

            entries.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.albaqara_leaderboard_empty),
                        color = AlBaqaraColors.Muted,
                        fontSize = 14.sp,
                    )
                }
            }

            else -> {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(entries, key = { it.uid }) { entry ->
                        LeaderboardRow(
                            entry = entry,
                            isCurrentUser = entry.uid == currentUid,
                        )
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SheetHeader(participantCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(Res.string.albaqara_leaderboard_title),
            color = AlBaqaraColors.Ink,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
        )
        if (participantCount > 0) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AlBaqaraColors.Accent.copy(alpha = 0.09f),
            ) {
                Text(
                    text = stringResource(Res.string.albaqara_rank_subtitle, participantCount),
                    color = AlBaqaraColors.Accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    entry: AlBaqaraLeaderboardEntry,
    isCurrentUser: Boolean,
) {
    ChallengeLeaderboardRow(
        rank = entry.rank,
        rankChange = entry.rankChange,
        countryCode = entry.countryCode,
        nickname = entry.nickname,
        isSupporter = entry.isSupporter,
        isCurrentUser = isCurrentUser,
        count = entry.count,
        countUnit = stringResource(Res.string.albaqara_count_unit),
        newRankLabel = stringResource(Res.string.albaqara_leaderboard_rank_new),
        colors = alBaqaraRowColors(),
        goldMedals = entry.goldMedals,
        silverMedals = entry.silverMedals,
        bronzeMedals = entry.bronzeMedals,
    )
}
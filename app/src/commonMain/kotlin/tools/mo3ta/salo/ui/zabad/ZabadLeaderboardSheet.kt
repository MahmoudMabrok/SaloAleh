package tools.mo3ta.salo.ui.zabad

import androidx.compose.foundation.background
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
import tools.mo3ta.salo.domain.ZabadLeaderboardEntry
import tools.mo3ta.salo.ui.components.ChallengeLeaderboardRow
import tools.mo3ta.salo.ui.components.ChallengeLeaderboardRowColors
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.zabad_leaderboard_empty
import tools.mo3ta.salo.generated.resources.zabad_leaderboard_rank_new
import tools.mo3ta.salo.generated.resources.zabad_leaderboard_title
import tools.mo3ta.salo.generated.resources.zabad_rank_subtitle


private fun zabadRowColors() = ChallengeLeaderboardRowColors(

    ink = ZabadColors.Ink,
    muted = ZabadColors.Muted,
    accent = ZabadColors.Amber,
    lightAccent = ZabadColors.LightAmber,
    avatarTrack = ZabadColors.Track,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZabadLeaderboardSheet(
    entries: List<ZabadLeaderboardEntry>,
    currentUid: String,
    participantCount: Int,
    isLoading: Boolean,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ZabadColors.Cream,
        contentColor = ZabadColors.Ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
        ) {
            SheetHeader(participantCount = participantCount)

            HorizontalDivider(color = ZabadColors.Stroke, modifier = Modifier.padding(horizontal = 20.dp))

            Spacer(Modifier.height(8.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = ZabadColors.Amber,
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
                            text = stringResource(Res.string.zabad_leaderboard_empty),
                            color = ZabadColors.Muted,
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
            text = stringResource(Res.string.zabad_leaderboard_title),
            color = ZabadColors.Ink,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
        )
        if (participantCount > 0) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ZabadColors.Amber.copy(alpha = 0.09f),
            ) {
                Text(
                    text = stringResource(Res.string.zabad_rank_subtitle, participantCount),
                    color = ZabadColors.Amber,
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
    entry: ZabadLeaderboardEntry,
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
        countUnit = "مرة",
        newRankLabel = stringResource(Res.string.zabad_leaderboard_rank_new),
        colors = zabadRowColors(),
        streak = entry.streak,
        goldMedals = entry.goldMedals,
        silverMedals = entry.silverMedals,
        bronzeMedals = entry.bronzeMedals,
    )
}

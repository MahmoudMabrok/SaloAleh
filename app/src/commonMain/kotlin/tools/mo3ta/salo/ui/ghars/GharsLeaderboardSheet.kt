package tools.mo3ta.salo.ui.ghars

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.GharsLeaderboardEntry
import tools.mo3ta.salo.ui.components.ChallengeLeaderboardRow
import tools.mo3ta.salo.ui.components.ChallengeLeaderboardRowColors
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.ghars_unit
import tools.mo3ta.salo.generated.resources.zabad_leaderboard_empty
import tools.mo3ta.salo.generated.resources.zabad_leaderboard_rank_new
import tools.mo3ta.salo.generated.resources.zabad_leaderboard_title
import tools.mo3ta.salo.generated.resources.zabad_rank_subtitle

private fun gharsRowColors() = ChallengeLeaderboardRowColors(
    ink = GharsColors.SheetInk,
    muted = GharsColors.SheetMuted,
    accent = GharsColors.Accent,
    lightAccent = GharsColors.Accent,
    avatarTrack = GharsColors.SheetTrack,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GharsLeaderboardSheet(
    entries: List<GharsLeaderboardEntry>,
    currentUid: String,
    participantCount: Int,
    isLoading: Boolean,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = GharsColors.SandPale,
        contentColor = GharsColors.SheetInk,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
        ) {
            SheetHeader(participantCount = participantCount)

            HorizontalDivider(color = GharsColors.SheetStroke, modifier = Modifier.padding(horizontal = 20.dp))

            Spacer(Modifier.height(8.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = GharsColors.Accent,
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
                            color = GharsColors.SheetMuted,
                            fontSize = 14.sp,
                            fontFamily = ibmPlexArabicFamily(),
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
            color = GharsColors.SheetInk,
            fontSize = 22.sp,
            fontWeight = FontWeight.Normal,
            fontFamily = arefRuqaaFamily(),
        )
        if (participantCount > 0) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GharsColors.Accent.copy(alpha = 0.09f),
            ) {
                Text(
                    text = stringResource(Res.string.zabad_rank_subtitle, participantCount),
                    color = GharsColors.Accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = ibmPlexArabicFamily(),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    entry: GharsLeaderboardEntry,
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
        countUnit = stringResource(Res.string.ghars_unit),
        newRankLabel = stringResource(Res.string.zabad_leaderboard_rank_new),
        colors = gharsRowColors(),
        streak = entry.streak,
        goldMedals = entry.goldMedals,
        silverMedals = entry.silverMedals,
        bronzeMedals = entry.bronzeMedals,
        fontFamily = ibmPlexArabicFamily(),
    )
}

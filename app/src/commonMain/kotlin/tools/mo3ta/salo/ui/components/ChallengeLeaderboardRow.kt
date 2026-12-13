package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tools.mo3ta.salo.ui.countryCodeToFlag

private val RankColumnWidth = 38.dp
private val CountColumnWidth = 52.dp
private val AvatarSize = 40.dp
private val SupporterGold = Color(0xFFC9A227)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChallengeLeaderboardRow(
    rank: Int,
    rankChange: String,
    countryCode: String,
    nickname: String,
    isSupporter: Boolean,
    isCurrentUser: Boolean,
    count: Int,
    countUnit: String,
    newRankLabel: String,
    colors: ChallengeLeaderboardRowColors,
    modifier: Modifier = Modifier,
    streak: Int = 0,
    goldMedals: Int = 0,
    silverMedals: Int = 0,
    bronzeMedals: Int = 0,
    fontFamily: FontFamily? = null,
) {
    val rankColor = when (rank) {
        1 -> colors.podiumGold
        2 -> colors.podiumSilver
        3 -> colors.podiumBronze
        else -> if (isCurrentUser) colors.accent else colors.ink.copy(alpha = 0.45f)
    }
    val nameColor = if (isCurrentUser) colors.accent else colors.ink
    val hasExtras = streak > 0 || goldMedals > 0 || silverMedals > 0 || bronzeMedals > 0

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(14.dp))
            .supporterRowHighlight(
                shape = RoundedCornerShape(14.dp),
                isSupporter = isSupporter,
                isCurrentUser = isCurrentUser,
                currentUserFill = colors.accent.copy(alpha = 0.07f),
                currentUserBorder = colors.lightAccent.copy(alpha = 0.35f),
            )
            .testTag("challenge_leaderboard_row")
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.width(RankColumnWidth),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = rank.toString(),
                color = rankColor,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily ?: FontFamily.Serif,
                lineHeight = 20.sp,
            )
            ChallengeLeaderboardRankChangeLabel(
                rankChange = rankChange,
                newRankLabel = newRankLabel,
                rankUpColor = colors.rankUp,
                rankDownColor = colors.rankDown,
                newRankLabelColor = colors.lightAccent,
            )
        }

        Spacer(Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(AvatarSize)
                .clip(CircleShape)
                .background(colors.avatarTrack)
                .then(
                    when {
                        rank == 1 -> Modifier.border(1.5.dp, colors.podiumGold, CircleShape)
                        isCurrentUser -> Modifier.border(1.5.dp, colors.lightAccent.copy(alpha = 0.5f), CircleShape)
                        else -> Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = countryCodeToFlag(countryCode),
                fontSize = 20.sp,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            ChallengeLeaderboardNicknameLine(
                nickname = nickname,
                isSupporter = isSupporter,
                nameColor = nameColor,
                supporterHighlight = SupporterGold,
                fontFamily = fontFamily,
            )
            if (hasExtras) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    if (streak > 0) {
                        Text(
                            text = "🔥$streak",
                            color = colors.podiumGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.podiumGold.copy(alpha = 0.15f))
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                    ChallengeMedalPills(
                        goldMedals = goldMedals,
                        silverMedals = silverMedals,
                        bronzeMedals = bronzeMedals,
                    )
                }
            }
        }

        Column(
            modifier = Modifier.width(CountColumnWidth),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = count.toString(),
                color = nameColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily ?: FontFamily.Serif,
                maxLines = 1,
            )
            Text(
                text = countUnit,
                color = colors.muted,
                fontSize = 10.sp,
                maxLines = 1,
                fontFamily = fontFamily,
            )
        }
    }
}
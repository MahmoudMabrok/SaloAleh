package tools.mo3ta.salo.ui.challenges

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.info_sheet_supporter_label
import tools.mo3ta.salo.ui.components.ChallengeLeaderboardRowColors
import tools.mo3ta.salo.ui.components.ChallengeMedalPills
import tools.mo3ta.salo.ui.components.supporterRowHighlight
import tools.mo3ta.salo.ui.countryCodeToFlag

/**
 * Pre-fix leaderboard row layout captured from main-branch sheets — used only for
 * Robolectric before/after screenshots (inline medals on row, dash for unchanged rank).
 */
@Composable
internal fun LegacyChallengeLeaderboardRow(
    rank: Int,
    rankChange: String,
    countryCode: String,
    nickname: String,
    isSupporter: Boolean,
    isCurrentUser: Boolean,
    count: Int,
    countUnit: String,
    colors: ChallengeLeaderboardRowColors,
    inlineMedals: Boolean,
    goldMedals: Int = 0,
    silverMedals: Int = 0,
    bronzeMedals: Int = 0,
    streak: Int = 0,
) {
    val rankColor = when (rank) {
        1 -> colors.podiumGold
        2 -> colors.podiumSilver
        3 -> colors.podiumBronze
        else -> if (isCurrentUser) colors.accent else colors.ink.copy(alpha = 0.45f)
    }
  val nameColor = if (isCurrentUser) colors.accent else colors.ink

    Row(
        modifier = Modifier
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
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.width(38.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = rank.toString(),
                color = rankColor,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                lineHeight = 20.sp,
            )
            when (rankChange) {
                "up" -> Text("▲", color = colors.rankUp, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                "down" -> Text("▼", color = colors.rankDown, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                "new" -> Text("جديد", color = colors.lightAccent, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                else -> Text("—", color = colors.muted, fontSize = 9.sp)
            }
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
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
            Text(countryCodeToFlag(countryCode), fontSize = 20.sp, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = nickname,
                    color = nameColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                if (isSupporter) {
                    Text(
                        text = stringResource(Res.string.info_sheet_supporter_label),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.W600,
                        color = Color(0xFFC9A227),
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFC9A227).copy(alpha = 0.18f))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    )
                }
            }
            if (!inlineMedals && (streak > 0 || goldMedals > 0 || silverMedals > 0 || bronzeMedals > 0)) {
                Row(
                    modifier = Modifier.padding(top = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (streak > 0) {
                        Text("🔥$streak", color = colors.podiumGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    ChallengeMedalPills(goldMedals, silverMedals, bronzeMedals)
                }
            }
        }
        if (inlineMedals) {
            ChallengeMedalPills(
                goldMedals = goldMedals,
                silverMedals = silverMedals,
                bronzeMedals = bronzeMedals,
                modifier = Modifier.padding(end = 6.dp),
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = count.toString(),
                color = nameColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
            )
            Text(countUnit, color = colors.muted, fontSize = 10.sp)
        }
    }
}
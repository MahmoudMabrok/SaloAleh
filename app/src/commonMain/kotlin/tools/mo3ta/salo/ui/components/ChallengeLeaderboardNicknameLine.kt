package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Name row for daily challenge leaderboard sheets — includes the salawat ⭐ داعم pill when set. */
@Composable
fun ChallengeLeaderboardNicknameLine(
    nickname: String,
    isSupporter: Boolean,
    nameColor: Color,
    supporterHighlight: Color,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily? = null,
) {
    val showName = nickname.isNotBlank()
    if (!showName && !isSupporter) return
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (showName) {
            Text(
                text = nickname,
                color = nameColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f, fill = true)
                    .widthIn(min = 0.dp),
            )
        }
        if (isSupporter) {
            SupporterBadgeLabel(
                highlightColor = supporterHighlight,
                fontSize = 9.sp,
            )
        }
    }
}
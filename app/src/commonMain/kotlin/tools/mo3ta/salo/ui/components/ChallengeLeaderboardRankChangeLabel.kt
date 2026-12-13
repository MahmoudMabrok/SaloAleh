package tools.mo3ta.salo.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Rank movement under the rank digit. Renders nothing when there is no change (`same` / unknown). */
@Composable
fun ChallengeLeaderboardRankChangeLabel(
    rankChange: String,
    newRankLabel: String,
    rankUpColor: Color,
    rankDownColor: Color,
    newRankLabelColor: Color,
) {
    when (rankChange) {
        "up" -> Text(
            text = "▲",
            color = rankUpColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 10.sp,
        )
        "down" -> Text(
            text = "▼",
            color = rankDownColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 10.sp,
        )
        "new" -> Text(
            text = newRankLabel,
            color = newRankLabelColor,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 10.sp,
        )
    }
}
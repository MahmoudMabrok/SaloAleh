package tools.mo3ta.salo.ui.components

import androidx.compose.ui.graphics.Color

/** Per-challenge palette for [ChallengeLeaderboardRow]. */
data class ChallengeLeaderboardRowColors(
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val lightAccent: Color,
    val avatarTrack: Color,
    val rankUp: Color = Color(0xFF5FA882),
    val rankDown: Color = Color(0xFFC47A6B),
    val podiumGold: Color = Color(0xFFC9A84C),
    val podiumSilver: Color = Color(0xFF9BA8C0),
    val podiumBronze: Color = Color(0xFFB07A50),
)
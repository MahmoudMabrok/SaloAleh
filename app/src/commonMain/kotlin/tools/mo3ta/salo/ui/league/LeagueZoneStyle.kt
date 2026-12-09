package tools.mo3ta.salo.ui.league

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tools.mo3ta.salo.domain.league.LeagueZone
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

internal val LeaguePromotionGreen = Color(0xFF3DA86A)
internal val LeagueRelegationRed = Color(0xFFB84A4A)

internal data class LeagueRowChrome(
    val background: Color,
    val borderColor: Color,
    val borderWidth: Dp,
)

internal fun leagueRowChrome(zone: LeagueZone, isCurrentUser: Boolean): LeagueRowChrome = when (zone) {
    LeagueZone.Promotion -> LeagueRowChrome(
        background = LeaguePromotionGreen.copy(alpha = if (isCurrentUser) 0.28f else 0.16f),
        borderColor = LeaguePromotionGreen.copy(alpha = if (isCurrentUser) 1f else 0.85f),
        borderWidth = if (isCurrentUser) 2.dp else 1.dp,
    )
    LeagueZone.Safe -> LeagueRowChrome(
        background = MohamedLoversPalette.GoldGlow.copy(alpha = if (isCurrentUser) 0.07f else 0f),
        borderColor = if (isCurrentUser) {
            MohamedLoversPalette.GoldHighlight.copy(alpha = 0.65f)
        } else {
            MohamedLoversPalette.GoldBase.copy(alpha = 0.12f)
        },
        borderWidth = if (isCurrentUser) 1.5.dp else 0.dp,
    )
    LeagueZone.Relegation -> LeagueRowChrome(
        background = LeagueRelegationRed.copy(alpha = if (isCurrentUser) 0.32f else 0.18f),
        borderColor = LeagueRelegationRed.copy(alpha = if (isCurrentUser) 1f else 0.85f),
        borderWidth = if (isCurrentUser) 2.dp else 1.dp,
    )
}
package tools.mo3ta.salo.ui.league

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.league.LeagueStanding
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.league_detail_legend_promotion
import tools.mo3ta.salo.generated.resources.league_detail_legend_relegation
import tools.mo3ta.salo.generated.resources.league_detail_legend_safe
import tools.mo3ta.salo.ui.components.MohamedLoversFonts
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.toArabicIndicDigits

@Composable
internal fun LeagueZoneColorLegend(standing: LeagueStanding, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MohamedLoversPalette.GoldGlow.copy(alpha = 0.06f))
            .border(1.dp, MohamedLoversPalette.GoldBase.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        LegendLine(
            color = LeaguePromotionGreen,
            text = stringResource(
                Res.string.league_detail_legend_promotion,
                standing.promoteCount.toArabicIndicDigits(),
            ),
        )
        LegendLine(
            color = MohamedLoversPalette.GoldBase.copy(alpha = 0.5f),
            text = stringResource(Res.string.league_detail_legend_safe),
        )
        LegendLine(
            color = LeagueRelegationRed,
            text = stringResource(
                Res.string.league_detail_legend_relegation,
                standing.relegateCount.toArabicIndicDigits(),
            ),
        )
    }
}

@Composable
private fun LegendLine(color: androidx.compose.ui.graphics.Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier
                .size(width = 22.dp, height = 7.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color.copy(alpha = 0.85f)),
        )
        Text(
            text = text,
            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 11.sp),
            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.88f),
        )
    }
}
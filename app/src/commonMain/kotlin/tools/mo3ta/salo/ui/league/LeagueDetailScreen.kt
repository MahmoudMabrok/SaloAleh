package tools.mo3ta.salo.ui.league

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.data.league.LeagueSeedRepository
import tools.mo3ta.salo.domain.league.LeagueMember
import tools.mo3ta.salo.domain.league.LeagueStanding
import tools.mo3ta.salo.domain.league.LeagueZone
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.league_detail_legend_promotion
import tools.mo3ta.salo.generated.resources.league_detail_legend_relegation
import tools.mo3ta.salo.generated.resources.league_detail_legend_safe
import tools.mo3ta.salo.generated.resources.league_detail_score_weekly
import tools.mo3ta.salo.generated.resources.league_detail_subtitle
import tools.mo3ta.salo.generated.resources.league_detail_title
import tools.mo3ta.salo.generated.resources.league_detail_you
import tools.mo3ta.salo.generated.resources.mohamed_lovers_rank_number
import tools.mo3ta.salo.ui.components.MohamedLoversFonts
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.components.MohamedLoversSkyBackground
import tools.mo3ta.salo.ui.formatLongArabicIndicGrouped
import tools.mo3ta.salo.ui.toArabicIndicDigits

@Composable
fun LeagueDetailScreen(
    standing: LeagueStanding,
    onBack: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        MohamedLoversSkyBackground(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            LeagueDetailTopBar(onBack = onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.league_detail_title),
                            style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 20.sp),
                            color = MohamedLoversPalette.GoldHighlight,
                        )
                        Text(
                            text = stringResource(Res.string.league_detail_subtitle),
                            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 12.sp),
                            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.6f),
                        )
                    }
                    LeagueTierChip(tier = standing.tier)
                }
                LeagueZoneLegend(standing = standing)
                standing.members.forEachIndexed { index, member ->
                    val rank = index + 1
                    val zone = LeagueSeedRepository.zoneForRank(
                        rank = rank,
                        groupSize = standing.groupSize,
                        promote = standing.promoteCount,
                        relegate = standing.relegateCount,
                    )
                    LeagueMemberRow(rank = rank, member = member, zone = zone)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun LeagueDetailTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = MohamedLoversPalette.GoldGlow,
            )
        }
    }
}

@Composable
private fun LeagueZoneLegend(standing: LeagueStanding) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MohamedLoversPalette.GoldGlow.copy(alpha = 0.04f))
            .border(1.dp, MohamedLoversPalette.GoldBase.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        LegendLine(
            color = MohamedLoversPalette.ForestCore,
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
            color = androidx.compose.ui.graphics.Color(0xFF8B3A3A),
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
                .size(width = 24.dp, height = 8.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color.copy(alpha = 0.85f)),
        )
        Text(
            text = text,
            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 11.sp),
            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.85f),
        )
    }
}

@Composable
private fun LeagueMemberRow(rank: Int, member: LeagueMember, zone: LeagueZone) {
    val bg = when (zone) {
        LeagueZone.Promotion -> MohamedLoversPalette.ForestCore.copy(alpha = if (member.isCurrentUser) 0.45f else 0.22f)
        LeagueZone.Safe -> MohamedLoversPalette.GoldGlow.copy(alpha = if (member.isCurrentUser) 0.08f else 0.03f)
        LeagueZone.Relegation -> androidx.compose.ui.graphics.Color(0xFF5C2A2A).copy(alpha = if (member.isCurrentUser) 0.5f else 0.25f)
    }
  Row(
      modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(bg)
          .border(
              width = if (member.isCurrentUser) 1.dp else 0.dp,
              color = MohamedLoversPalette.GoldHighlight.copy(alpha = 0.7f),
              shape = RoundedCornerShape(10.dp),
          )
          .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
      Text(
          text = stringResource(Res.string.mohamed_lovers_rank_number, rank.toArabicIndicDigits()),
          style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 14.sp, fontWeight = FontWeight.W600),
          color = MohamedLoversPalette.GoldHighlight,
          modifier = Modifier.padding(end = 4.dp),
      )
      Column(Modifier.weight(1f)) {
          val tag = if (member.isCurrentUser) {
              stringResource(Res.string.league_detail_you)
          } else {
              member.displayTag
          }
          Text(
              text = tag,
              style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 13.sp),
              color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.95f),
          )
          Text(
              text = stringResource(
                  Res.string.league_detail_score_weekly,
                  formatLongArabicIndicGrouped(member.weeklyScore.toLong()),
              ),
              style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 11.sp),
              color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f),
          )
      }
  }
}
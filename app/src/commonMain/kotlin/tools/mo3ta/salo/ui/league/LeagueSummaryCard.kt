package tools.mo3ta.salo.ui.league

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.league.LeagueStanding
import tools.mo3ta.salo.domain.league.LeagueTier
import tools.mo3ta.salo.domain.league.LeagueZone
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.league_card_cta
import tools.mo3ta.salo.generated.resources.league_card_global_note
import tools.mo3ta.salo.generated.resources.league_card_rank_in_group
import tools.mo3ta.salo.generated.resources.league_card_title
import tools.mo3ta.salo.generated.resources.league_card_weekly_score
import tools.mo3ta.salo.generated.resources.league_countdown_label
import tools.mo3ta.salo.generated.resources.league_tier_baraka
import tools.mo3ta.salo.generated.resources.league_tier_dhahab
import tools.mo3ta.salo.generated.resources.league_tier_fadaa
import tools.mo3ta.salo.generated.resources.league_tier_fidda
import tools.mo3ta.salo.generated.resources.league_tier_nur
import tools.mo3ta.salo.generated.resources.league_zone_promotion
import tools.mo3ta.salo.generated.resources.league_zone_relegation
import tools.mo3ta.salo.generated.resources.league_zone_safe
import tools.mo3ta.salo.generated.resources.mohamed_lovers_countdown_day
import tools.mo3ta.salo.generated.resources.mohamed_lovers_countdown_hour
import tools.mo3ta.salo.generated.resources.mohamed_lovers_countdown_minute
import tools.mo3ta.salo.ui.components.MohamedLoversFonts
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.formatLongArabicIndicGrouped
import tools.mo3ta.salo.ui.toArabicIndicDigits

@Composable
internal fun LeagueSummaryCard(
    standing: LeagueStanding,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(MohamedLoversPalette.ForestCore.copy(alpha = 0.35f))
          .border(1.dp, MohamedLoversPalette.GoldBase.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
          .clickable(onClick = onOpenDetail)
          .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
          Text(
              text = stringResource(Res.string.league_card_title),
              style = TextStyle(
                  fontFamily = MohamedLoversFonts.display,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.W500,
              ),
              color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.95f),
              modifier = Modifier.weight(1f),
          )
          LeagueTierChip(tier = standing.tier)
      }
      Text(
          text = stringResource(Res.string.league_card_global_note),
          style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 11.sp),
          color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f),
      )
      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
      ) {
          Column {
              Text(
                  text = stringResource(
                      Res.string.league_card_rank_in_group,
                      standing.myRank.toArabicIndicDigits(),
                      standing.groupSize.toArabicIndicDigits(),
                  ),
                  style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 20.sp),
                  color = MohamedLoversPalette.GoldHighlight,
              )
              Text(
                  text = stringResource(
                      Res.string.league_card_weekly_score,
                      formatLongArabicIndicGrouped(standing.myWeeklyScore.toLong()),
                  ),
                  style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 12.sp),
                  color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.7f),
              )
          }
          LeagueZonePill(zone = standing.zone)
      }
      LeagueMiniZoneBar(
          groupSize = standing.groupSize,
          promoteCount = standing.promoteCount,
          relegateCount = standing.relegateCount,
      )
      LeagueRoundCountdown(epochSeconds = standing.roundEndsAtEpochSeconds)
      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
      ) {
          Text(
              text = stringResource(Res.string.league_card_cta),
              style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 12.sp),
              color = MohamedLoversPalette.GoldBase,
          )
          Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
              contentDescription = null,
              tint = MohamedLoversPalette.GoldBase,
          )
      }
  }
}

@Composable
internal fun LeagueTierChip(tier: LeagueTier, modifier: Modifier = Modifier) {
    val label = tierName(tier)
    val accent = when (tier) {
        LeagueTier.Baraka -> MohamedLoversPalette.RankBronze
        LeagueTier.Nur -> MohamedLoversPalette.RankBronze.copy(alpha = 0.85f)
        LeagueTier.Fidda -> MohamedLoversPalette.RankSilver
        LeagueTier.Dhahab -> MohamedLoversPalette.GoldHighlight
        LeagueTier.Fadaa -> MohamedLoversPalette.GoldGlow
    }
    Text(
        text = label,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(accent.copy(alpha = 0.18f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 11.sp, fontWeight = FontWeight.W600),
        color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.92f),
    )
}

@Composable
internal fun tierName(tier: LeagueTier): String = when (tier) {
    LeagueTier.Baraka -> stringResource(Res.string.league_tier_baraka)
    LeagueTier.Nur -> stringResource(Res.string.league_tier_nur)
    LeagueTier.Fidda -> stringResource(Res.string.league_tier_fidda)
    LeagueTier.Dhahab -> stringResource(Res.string.league_tier_dhahab)
    LeagueTier.Fadaa -> stringResource(Res.string.league_tier_fadaa)
}

@Composable
private fun LeagueZonePill(zone: LeagueZone) {
    val (label, color) = when (zone) {
        LeagueZone.Promotion -> stringResource(Res.string.league_zone_promotion) to MohamedLoversPalette.ForestCore
        LeagueZone.Safe -> stringResource(Res.string.league_zone_safe) to MohamedLoversPalette.GoldBase
        LeagueZone.Relegation -> stringResource(Res.string.league_zone_relegation) to androidx.compose.ui.graphics.Color(0xFF8B3A3A)
    }
    Text(
        text = label,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.25f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 11.sp),
        color = MohamedLoversPalette.GoldGlow,
    )
}

@Composable
private fun LeagueMiniZoneBar(
    groupSize: Int,
    promoteCount: Int,
    relegateCount: Int,
) {
    val safeCount = (groupSize - promoteCount - relegateCount).coerceAtLeast(0)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
    ) {
        Box(Modifier.weight(promoteCount.toFloat()).fillMaxWidth().height(8.dp).background(MohamedLoversPalette.ForestCore.copy(alpha = 0.85f)))
        Box(Modifier.weight(safeCount.toFloat()).fillMaxWidth().height(8.dp).background(MohamedLoversPalette.GoldBase.copy(alpha = 0.2f)))
        Box(Modifier.weight(relegateCount.toFloat()).fillMaxWidth().height(8.dp).background(androidx.compose.ui.graphics.Color(0xFF5C2A2A)))
    }
    Spacer(Modifier.height(2.dp))
}

@Composable
private fun LeagueRoundCountdown(epochSeconds: Long) {
    val end = Instant.fromEpochSeconds(epochSeconds)
    var remaining by remember { mutableStateOf(0L) }
    LaunchedEffect(end) {
        while (true) {
            remaining = (end - Clock.System.now()).inWholeSeconds.coerceAtLeast(0)
            delay(1000)
        }
    }
    val days = (remaining / 86400).toInt()
    val hours = ((remaining % 86400) / 3600).toInt()
    val minutes = ((remaining % 3600) / 60).toInt()
    val parts = buildList {
        if (days > 0) add(stringResource(Res.string.mohamed_lovers_countdown_day, days.toArabicIndicDigits()))
        if (hours > 0 || days > 0) add(stringResource(Res.string.mohamed_lovers_countdown_hour, hours.toArabicIndicDigits()))
        add(stringResource(Res.string.mohamed_lovers_countdown_minute, minutes.toArabicIndicDigits()))
    }
    Text(
        text = stringResource(Res.string.league_countdown_label, parts.joinToString(" ")),
        style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 11.sp),
        color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.6f),
    )
}
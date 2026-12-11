package tools.mo3ta.salo.ui.league

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.league.LeagueMember
import tools.mo3ta.salo.domain.league.LeagueZone
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.achievements_dialog_ok
import tools.mo3ta.salo.generated.resources.league_detail_rank
import tools.mo3ta.salo.generated.resources.league_detail_score_weekly
import tools.mo3ta.salo.generated.resources.league_detail_you
import tools.mo3ta.salo.generated.resources.league_member_detail_title
import tools.mo3ta.salo.generated.resources.league_zone_promotion
import tools.mo3ta.salo.generated.resources.league_zone_relegation
import tools.mo3ta.salo.generated.resources.league_zone_safe
import tools.mo3ta.salo.ui.components.LeaderboardFlagAvatar
import tools.mo3ta.salo.domain.maskCurrentRoundWeekScore
import tools.mo3ta.salo.generated.resources.mohamed_lovers_round_score_hidden
import tools.mo3ta.salo.ui.components.MohamedLoversFonts
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.formatLongArabicIndicGrouped
import tools.mo3ta.salo.ui.toArabicIndicDigits

@Composable
fun LeagueMemberDetailDialog(
    rank: Int,
    member: LeagueMember,
    zone: LeagueZone,
    roundScoreMaskActive: Boolean = false,
    onDismiss: () -> Unit,
) {
    val maskScore = maskCurrentRoundWeekScore(roundScoreMaskActive, member.isCurrentUser)
    val zoneLabel = when (zone) {
        LeagueZone.Promotion -> stringResource(Res.string.league_zone_promotion)
        LeagueZone.Safe -> stringResource(Res.string.league_zone_safe)
        LeagueZone.Relegation -> stringResource(Res.string.league_zone_relegation)
    }
    val name = if (member.isCurrentUser) {
        stringResource(Res.string.league_detail_you)
    } else {
        member.displayName
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MohamedLoversPalette.SkyTop,
        shape = RoundedCornerShape(18.dp),
        title = null,
        text = {
            LeagueMemberDetailBody(
                rank = rank,
                member = member,
                zoneLabel = zoneLabel,
                displayName = name,
                maskWeeklyScore = maskScore,
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(Res.string.achievements_dialog_ok),
                    color = MohamedLoversPalette.GoldHighlight,
                )
            }
        },
    )
}

@Composable
internal fun LeagueMemberDetailBody(
    rank: Int,
    member: LeagueMember,
    zoneLabel: String,
    displayName: String,
    maskWeeklyScore: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LeaderboardFlagAvatar(countryCode = member.countryCode, size = 48.dp)
        Text(
            text = stringResource(Res.string.league_member_detail_title),
            style = TextStyle(
                fontFamily = MohamedLoversFonts.display,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MohamedLoversPalette.GoldHighlight,
        )
        Text(
            text = displayName,
            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 15.sp),
            color = MohamedLoversPalette.GoldGlow,
        )
        Spacer(Modifier.height(4.dp))
        DetailRow(stringResource(Res.string.league_detail_rank, rank.toArabicIndicDigits()))
        DetailRow(
            if (maskWeeklyScore) {
                stringResource(Res.string.mohamed_lovers_round_score_hidden)
            } else {
                stringResource(
                    Res.string.league_detail_score_weekly,
                    formatLongArabicIndicGrouped(member.weeklyScore.toLong()),
                )
            },
        )
        DetailRow(zoneLabel)
    }
}

@Composable
private fun DetailRow(text: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Text(
            text = text,
            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 13.sp),
            color = MohamedLoversPalette.GoldBase.copy(alpha = 0.85f),
        )
    }
}
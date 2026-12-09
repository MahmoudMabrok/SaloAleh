package tools.mo3ta.salo.ui.league

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.league.LeagueMember
import tools.mo3ta.salo.domain.league.LeagueZone
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.achievements_dialog_ok
import tools.mo3ta.salo.generated.resources.league_detail_you
import tools.mo3ta.salo.generated.resources.league_zone_promotion
import tools.mo3ta.salo.generated.resources.league_zone_relegation
import tools.mo3ta.salo.generated.resources.league_zone_safe
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

/** Robolectric-only: [AlertDialog] is not drawn into decorView snapshots. */
@Composable
internal fun LeagueInfoDialogScreenshotFrame(
    promoteCount: Int,
    relegateCount: Int,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.58f)))
        Column(
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = 22.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MohamedLoversPalette.SkyTop)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LeagueInfoDialogBody(promoteCount = promoteCount, relegateCount = relegateCount)
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(Res.string.achievements_dialog_ok),
                    color = MohamedLoversPalette.GoldHighlight,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
internal fun LeagueMemberDetailScreenshotFrame(
    rank: Int,
    member: LeagueMember,
    zone: LeagueZone,
    modifier: Modifier = Modifier,
) {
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
    Box(modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.58f)))
        Column(
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MohamedLoversPalette.SkyTop)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LeagueMemberDetailBody(
                rank = rank,
                member = member,
                zoneLabel = zoneLabel,
                displayName = name,
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(Res.string.achievements_dialog_ok),
                    color = MohamedLoversPalette.GoldHighlight,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
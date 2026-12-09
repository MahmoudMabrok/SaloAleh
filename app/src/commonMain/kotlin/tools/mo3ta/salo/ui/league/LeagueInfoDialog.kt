package tools.mo3ta.salo.ui.league

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.achievements_dialog_ok
import tools.mo3ta.salo.generated.resources.league_info_close_time
import tools.mo3ta.salo.generated.resources.league_info_inactive
import tools.mo3ta.salo.generated.resources.league_info_promotion
import tools.mo3ta.salo.generated.resources.league_info_relegation
import tools.mo3ta.salo.generated.resources.league_info_safe
import tools.mo3ta.salo.generated.resources.league_info_tiers_body
import tools.mo3ta.salo.generated.resources.league_coach_replay
import tools.mo3ta.salo.generated.resources.league_detail_subtitle
import tools.mo3ta.salo.generated.resources.league_info_title
import tools.mo3ta.salo.domain.league.LeagueStanding
import tools.mo3ta.salo.ui.components.MohamedLoversFonts
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.toArabicIndicDigits

@Composable
fun LeagueInfoDialog(
    standing: LeagueStanding,
    onDismiss: () -> Unit,
    onReplayCoachMark: (() -> Unit)? = null,
) {
    val promoteCount = standing.promoteCount
    val relegateCount = standing.relegateCount
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MohamedLoversPalette.SkyTop,
        shape = RoundedCornerShape(20.dp),
        title = null,
        text = {
            LeagueInfoDialogBody(standing = standing)
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(Res.string.achievements_dialog_ok),
                    color = MohamedLoversPalette.GoldHighlight,
                )
            }
        },
        dismissButton = if (onReplayCoachMark != null) {
            {
                TextButton(onClick = {
                    onDismiss()
                    onReplayCoachMark()
                }) {
                    Text(
                        text = stringResource(Res.string.league_coach_replay),
                        color = MohamedLoversPalette.GoldBase,
                    )
                }
            }
        } else {
            null
        },
    )
}

@Composable
internal fun LeagueInfoDialogBody(
    standing: LeagueStanding,
    modifier: Modifier = Modifier,
) {
    val promoteCount = standing.promoteCount
    val relegateCount = standing.relegateCount
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(text = "🏆", fontSize = 36.sp)
        Text(
            text = stringResource(Res.string.league_info_title),
            style = TextStyle(
                fontFamily = MohamedLoversFonts.display,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MohamedLoversPalette.GoldHighlight,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(Res.string.league_info_tiers_body),
            style = bodyStyle(),
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(Res.string.league_detail_subtitle),
            style = bodyStyle(),
            textAlign = TextAlign.Center,
        )
        LeagueZoneColorLegend(standing = standing)
        InfoBullet(
            stringResource(
                Res.string.league_info_promotion,
                promoteCount.toArabicIndicDigits(),
            ),
        )
        InfoBullet(stringResource(Res.string.league_info_safe))
        InfoBullet(
            stringResource(
                Res.string.league_info_relegation,
                relegateCount.toArabicIndicDigits(),
            ),
        )
        InfoBullet(stringResource(Res.string.league_info_inactive))
        InfoBullet(stringResource(Res.string.league_info_close_time))
    }
}

@Composable
private fun InfoBullet(text: String) {
    Text(
        text = "• $text",
        modifier = Modifier.fillMaxWidth(),
        style = bodyStyle(),
        textAlign = TextAlign.Start,
    )
}

private fun bodyStyle() = TextStyle(
    fontFamily = MohamedLoversFonts.arabic,
    fontSize = 13.sp,
    lineHeight = 20.sp,
    color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.88f),
)
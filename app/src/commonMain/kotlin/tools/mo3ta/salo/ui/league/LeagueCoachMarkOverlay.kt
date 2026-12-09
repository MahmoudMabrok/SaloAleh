package tools.mo3ta.salo.ui.league

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.league_coach_next
import tools.mo3ta.salo.generated.resources.league_coach_done
import tools.mo3ta.salo.generated.resources.league_coach_step_info
import tools.mo3ta.salo.generated.resources.league_coach_step_tier
import tools.mo3ta.salo.generated.resources.league_coach_step_you
import tools.mo3ta.salo.generated.resources.league_coach_step_zones
import tools.mo3ta.salo.ui.components.MohamedLoversFonts
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.toArabicIndicDigits

private const val COACH_STEPS = 4

@Composable
internal fun LeagueCoachMarkOverlay(
    step: Int,
    onNext: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val body = when (step) {
        0 -> stringResource(Res.string.league_coach_step_tier)
        1 -> stringResource(Res.string.league_coach_step_zones)
        2 -> stringResource(Res.string.league_coach_step_you)
        else -> stringResource(Res.string.league_coach_step_info)
    }
    val stepLabel = "${(step + 1).toArabicIndicDigits()} / ${COACH_STEPS.toArabicIndicDigits()}"
  Column(
      modifier = modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.62f))
          .padding(20.dp),
      verticalArrangement = Arrangement.Bottom,
      horizontalAlignment = Alignment.CenterHorizontally,
  ) {
      Column(
          modifier = Modifier
              .fillMaxWidth()
              .background(MohamedLoversPalette.ForestCore.copy(alpha = 0.95f), RoundedCornerShape(16.dp))
              .padding(horizontal = 18.dp, vertical = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
      ) {
          Text(
              text = stepLabel,
              style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 12.sp),
              color = MohamedLoversPalette.GoldBase.copy(alpha = 0.7f),
          )
          Spacer(Modifier.height(8.dp))
          Text(
              text = body,
              style = TextStyle(
                  fontFamily = MohamedLoversFonts.arabic,
                  fontSize = 15.sp,
                  lineHeight = 22.sp,
                  fontWeight = FontWeight.Medium,
              ),
              color = MohamedLoversPalette.GoldGlow,
              textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(12.dp))
          TextButton(onClick = { if (step >= COACH_STEPS - 1) onDone() else onNext() }) {
              Text(
                  text = if (step >= COACH_STEPS - 1) {
                      stringResource(Res.string.league_coach_done)
                  } else {
                      stringResource(Res.string.league_coach_next)
                  },
                  color = MohamedLoversPalette.GoldHighlight,
                  fontWeight = FontWeight.Bold,
              )
          }
      }
  }
}
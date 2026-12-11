package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.mohamed_lovers_round_score_hidden
import tools.mo3ta.salo.generated.resources.mohamed_lovers_round_score_mask_banner

@Composable
fun HiddenRoundScoreDots(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(Res.string.mohamed_lovers_round_score_hidden),
        modifier = modifier,
        style = TextStyle(
            fontFamily = MohamedLoversFonts.display,
            fontSize = 15.sp,
            fontWeight = FontWeight.W700,
            letterSpacing = 2.sp,
        ),
        color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f),
    )
}

@Composable
fun RoundScoreMaskBanner(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(Res.string.mohamed_lovers_round_score_mask_banner),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MohamedLoversPalette.GoldHighlight.copy(alpha = 0.1f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        style = TextStyle(
            fontFamily = MohamedLoversFonts.arabic,
            fontSize = 11.sp,
            fontWeight = FontWeight.W600,
        ),
        color = MohamedLoversPalette.GoldHighlight,
    )
}

@Composable
fun RoundWeekScoreText(
    scoreText: String,
    masked: Boolean,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(
        fontFamily = MohamedLoversFonts.display,
        fontSize = 15.sp,
        fontWeight = FontWeight.W700,
    ),
    color: androidx.compose.ui.graphics.Color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.85f),
) {
    if (masked) {
        HiddenRoundScoreDots(modifier)
    } else {
        Text(text = scoreText, modifier = modifier, style = style, color = color)
    }
}
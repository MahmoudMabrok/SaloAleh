package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_challenges_teaser_body
import tools.mo3ta.salo.generated.resources.rajab_challenges_teaser_title
import tools.mo3ta.salo.ui.quran.QuranColors

@Composable
fun RajabChallengesTeaserCard(
    onOpenRamadanPrep: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenRamadanPrep)
            .testTag("rajab_challenges_teaser"),
        shape = RoundedCornerShape(14.dp),
        color = QuranColors.LightTeal.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, QuranColors.LightTeal.copy(alpha = 0.45f)),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = stringResource(Res.string.rajab_challenges_teaser_title),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = QuranColors.Ink,
            )
            Text(
                text = stringResource(Res.string.rajab_challenges_teaser_body),
                fontSize = 13.sp,
                color = QuranColors.Ink.copy(alpha = 0.85f),
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
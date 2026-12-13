package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.info_sheet_supporter_label

/** ⭐ داعم pill — same look as the salawat leaderboard (MohamedLoversInfoSheet). */
@Composable
fun SupporterBadgeLabel(
    highlightColor: Color,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 9.sp,
    backgroundAlpha: Float = 0.18f,
    onClick: (() -> Unit)? = null,
) {
    val clickable = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }
    Text(
        text = stringResource(Res.string.info_sheet_supporter_label),
        fontSize = fontSize,
        fontWeight = FontWeight.W600,
        color = highlightColor,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        modifier = modifier
            .wrapContentWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(highlightColor.copy(alpha = backgroundAlpha))
            .then(clickable)
            .padding(horizontal = 4.dp, vertical = 1.dp),
    )
}
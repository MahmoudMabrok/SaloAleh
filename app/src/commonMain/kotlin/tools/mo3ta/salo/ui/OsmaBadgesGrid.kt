package tools.mo3ta.salo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.OsmaBadgeSection
import tools.mo3ta.salo.domain.OsmaBadgeState
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.osma_progress_label
import tools.mo3ta.salo.generated.resources.osma_section_challenges
import tools.mo3ta.salo.generated.resources.osma_section_lifetime
import tools.mo3ta.salo.generated.resources.osma_section_special
import tools.mo3ta.salo.generated.resources.osma_section_streak
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@Composable
fun OsmaBadgesGrid(
    badges: List<OsmaBadgeState>,
    onBadgeClick: (OsmaBadgeState) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OsmaBadgeSection.entries.forEach { section ->
            val sectionBadges = badges.filter { it.definition.section == section }
            if (sectionBadges.isEmpty()) return@forEach
            Text(
                text = stringResource(
                    when (section) {
                        OsmaBadgeSection.STREAK -> Res.string.osma_section_streak
                        OsmaBadgeSection.LIFETIME -> Res.string.osma_section_lifetime
                        OsmaBadgeSection.SPECIAL -> Res.string.osma_section_special
                        OsmaBadgeSection.CHALLENGES -> Res.string.osma_section_challenges
                    },
                ),
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
            sectionBadges.chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEach { state ->
                        OsmaBadgeCell(state, Modifier.weight(1f), onBadgeClick)
                    }
                    repeat(3 - row.size) {
                        Box(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
internal fun OsmaBadgeCell(
    state: OsmaBadgeState,
    modifier: Modifier = Modifier,
    onClick: (OsmaBadgeState) -> Unit = {},
) {
    val def = state.definition
    val title = osmaBadgeTitle(def)
    val achieved = state.unlocked
    val progressFrac = if (state.target > 0) {
        (state.progress.toFloat() / state.target.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val progressLabel = stringResource(
        Res.string.osma_progress_label,
        formatOsmaProgress(state.progress),
        formatOsmaProgress(state.target),
    )

    Box(
        modifier = modifier
            .aspectRatio(0.92f)
            .background(
                if (achieved) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.03f),
                RoundedCornerShape(16.dp),
            )
            .border(
                1.dp,
                if (achieved) MohamedLoversPalette.Gold.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f),
                RoundedCornerShape(16.dp),
            )
            .clickable { onClick(state) }
            .padding(8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().alpha(if (achieved || state.progress > 0) 1f else 0.35f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = def.emoji, fontSize = 28.sp)
            Text(
                text = title,
                color = if (achieved) MohamedLoversPalette.Gold else Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 3,
                lineHeight = 12.sp,
            )
            if (!achieved && state.target > 1) {
                LinearProgressIndicator(
                    progress = { progressFrac },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = MohamedLoversPalette.Gold.copy(alpha = 0.75f),
                    trackColor = Color.White.copy(alpha = 0.12f),
                )
                Text(
                    text = progressLabel,
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 8.sp,
                    textAlign = TextAlign.Center,
                )
            } else if (achieved) {
                Text(text = "✓", color = MohamedLoversPalette.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (!achieved) {
            Text(
                text = "🔒",
                fontSize = 10.sp,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
    }
}

internal fun formatOsmaProgress(value: Long): String =
    if (value >= 1000) formatLongArabicIndicGrouped(value) else value.toString().toArabicIndicDigits()
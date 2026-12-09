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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.OsmaBadgeSection
import tools.mo3ta.salo.domain.OsmaBadgeSeriesState
import tools.mo3ta.salo.domain.OsmaBadgeState
import tools.mo3ta.salo.domain.OsmaDisplayCell
import tools.mo3ta.salo.domain.buildOsmaCardCells
import tools.mo3ta.salo.domain.osmaSectionLabelForCardIndex
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.osma_progress_label
import tools.mo3ta.salo.generated.resources.osma_section_challenges
import tools.mo3ta.salo.generated.resources.osma_section_special
import tools.mo3ta.salo.generated.resources.osma_section_streak
import tools.mo3ta.salo.generated.resources.osma_series_tier_complete
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@Composable
fun OsmaBadgesGrid(
    badges: List<OsmaBadgeState>,
    onBadgeClick: (OsmaBadgeState) -> Unit,
    onSeriesClick: (OsmaBadgeSeriesState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cards = remember(badges) { buildOsmaCardCells(badges) }
    val rows = remember(cards) { cards.chunked(3) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        var cardIndex = 0
        rows.forEach { row ->
            osmaSectionLabelForCardIndex(cardIndex)?.let { SectionTitle(it) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { cell ->
                    when (cell) {
                        is OsmaDisplayCell.Series -> OsmaSeriesBadgeCell(
                            state = cell.state,
                            modifier = Modifier.weight(1f),
                            onClick = { onSeriesClick(cell.state) },
                        )
                        is OsmaDisplayCell.Single -> OsmaSingleBadgeCell(
                            state = cell.state,
                            modifier = Modifier.weight(1f),
                            onClick = { onBadgeClick(cell.state) },
                        )
                    }
                }
                repeat(3 - row.size) {
                    Box(Modifier.weight(1f))
                }
            }
            cardIndex += row.size
        }
    }
}

@Composable
private fun SectionTitle(section: OsmaBadgeSection) {
    Text(
        text = stringResource(
            when (section) {
                OsmaBadgeSection.STREAK -> Res.string.osma_section_streak
                OsmaBadgeSection.LIFETIME -> Res.string.osma_section_streak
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
}

@Composable
internal fun OsmaSeriesBadgeCell(
    state: OsmaBadgeSeriesState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val title = osmaSeriesTitle(state)
    val achieved = state.anyUnlocked
    val next = state.nextThreshold
    val progressFrac = when {
        state.allComplete -> 1f
        next == null -> 0f
        else -> {
            val floor = state.previousThreshold
            val span = (next - floor).coerceAtLeast(1)
            ((state.progress - floor).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
    }
    val progressLabel = when {
        state.allComplete -> stringResource(Res.string.osma_series_tier_complete)
        next == null -> ""
        else -> stringResource(
            Res.string.osma_progress_label,
            formatOsmaProgress(state.progress),
            formatOsmaProgress(next),
        )
    }
    val tierLevelsLine = state.tierThresholds.joinToString(" ") { formatOsmaProgress(it) }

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
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().alpha(if (achieved || state.progress > 0) 1f else 0.35f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(text = state.emoji, fontSize = 26.sp)
            OsmaTierDots(tierCount = state.tierCount, completedTiers = state.completedTiers)
            Text(
                text = title,
                color = if (achieved) MohamedLoversPalette.Gold else Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 12.sp,
            )
            Text(
                text = tierLevelsLine,
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 7.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            if (!state.allComplete && next != null) {
                LinearProgressIndicator(
                    progress = { progressFrac },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = MohamedLoversPalette.Gold.copy(alpha = 0.75f),
                    trackColor = Color.White.copy(alpha = 0.12f),
                )
                if (progressLabel.isNotEmpty()) {
                    Text(
                        text = progressLabel,
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 8.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            } else if (state.allComplete) {
                Text(text = "✓", color = MohamedLoversPalette.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (!achieved && state.progress <= 0) {
            Text(text = "🔒", fontSize = 10.sp, modifier = Modifier.align(Alignment.TopEnd))
        }
    }
}

@Composable
internal fun OsmaSingleBadgeCell(
    state: OsmaBadgeState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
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
            .clickable(onClick = onClick)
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
            Text(text = "🔒", fontSize = 10.sp, modifier = Modifier.align(Alignment.TopEnd))
        }
    }
}

@Composable
private fun OsmaTierDots(tierCount: Int, completedTiers: Int) {
    val tierColors = listOf(
        Color(0xFFCD7F32),
        Color(0xFFC0C0C0),
        Color(0xFFFFD54F),
        MohamedLoversPalette.Gold,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(tierCount) { index ->
            val filled = index < completedTiers
            val ringColor = tierColors.getOrElse(index) { MohamedLoversPalette.Gold }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (filled) ringColor else Color.White.copy(alpha = 0.12f))
                    .border(
                        1.dp,
                        if (filled) ringColor.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.2f),
                        CircleShape,
                    ),
            )
        }
    }
}

internal fun formatOsmaProgress(value: Long): String =
    if (value >= 1000) formatLongArabicIndicGrouped(value) else value.toString().toArabicIndicDigits()
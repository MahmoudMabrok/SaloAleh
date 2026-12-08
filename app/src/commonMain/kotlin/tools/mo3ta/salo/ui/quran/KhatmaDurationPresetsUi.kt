package tools.mo3ta.salo.ui.quran

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.KHATMA_DURATION_PRESET_DAYS
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_hadith_guidance_title
import tools.mo3ta.salo.generated.resources.khatma_hadith_one
import tools.mo3ta.salo.generated.resources.khatma_hadith_two
import tools.mo3ta.salo.generated.resources.khatma_long_plan_hint
import tools.mo3ta.salo.generated.resources.khatma_preset_chip_3
import tools.mo3ta.salo.generated.resources.khatma_preset_chip_30
import tools.mo3ta.salo.generated.resources.khatma_preset_chip_7
import tools.mo3ta.salo.generated.resources.khatma_scholar_plan_note
import tools.mo3ta.salo.generated.resources.khatma_scholar_plan_note_label

@Composable
internal fun KhatmaDurationPresetRow(
    selectedPresetDays: Int?,
    onPresetSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        KHATMA_DURATION_PRESET_DAYS.forEach { days ->
            val label = when (days) {
                3 -> stringResource(Res.string.khatma_preset_chip_3)
                7 -> stringResource(Res.string.khatma_preset_chip_7)
                30 -> stringResource(Res.string.khatma_preset_chip_30)
                else -> error("unexpected preset $days")
            }
            KhatmaDurationPresetChip(
                label = label,
                selected = selectedPresetDays == days,
                onClick = { onPresetSelected(days) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun KhatmaDurationPresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = when {
            selected -> QuranColors.GoldDeep
            else -> QuranColors.Card
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) QuranColors.Gold else QuranColors.Teal.copy(alpha = 0.45f),
        ),
    ) {
        Text(
            text = label,
            color = when {
                selected -> Color.White
                else -> QuranColors.Ink
            },
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
        )
    }
}

@Composable
internal fun KhatmaHadithGuidanceCard(modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    var slide by remember { mutableIntStateOf(0) }
    val hadithTexts = listOf(
        stringResource(Res.string.khatma_hadith_one),
        stringResource(Res.string.khatma_hadith_two),
    )
    LaunchedEffect(Unit) {
        while (true) {
            delay(12.seconds)
            slide = (slide + 1) % hadithTexts.size
        }
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = QuranColors.PosTile,
        border = BorderStroke(1.dp, QuranColors.Stroke),
        onClick = { expanded = !expanded },
    ) {
        Column(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.khatma_hadith_guidance_title),
                    color = QuranColors.Teal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = QuranColors.Muted,
                )
            }
            if (expanded) {
                AnimatedContent(
                    targetState = slide,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "khatmaHadithRotate",
                ) { index ->
                    Text(
                        text = hadithTexts[index],
                        color = QuranColors.Ink,
                        fontSize = 12.5.sp,
                        lineHeight = 21.sp,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(Res.string.khatma_scholar_plan_note_label),
                        color = QuranColors.Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(Res.string.khatma_scholar_plan_note),
                        color = QuranColors.Muted,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                    )
                }
            } else {
                Text(
                    text = hadithTexts[slide],
                    color = QuranColors.Ink,
                    fontSize = 12.sp,
                    lineHeight = 20.sp,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
internal fun KhatmaLongPlanHint(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = QuranColors.WarnBanner,
        border = BorderStroke(1.dp, QuranColors.WarnBannerStroke),
    ) {
        Text(
            text = stringResource(Res.string.khatma_long_plan_hint),
            color = QuranColors.WarnBannerInk,
            fontSize = 12.5.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}
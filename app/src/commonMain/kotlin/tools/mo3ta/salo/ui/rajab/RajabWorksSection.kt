package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.rajab.RAJAB_SALAWAT_DAILY_TARGET
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_adhkar_evening_short
import tools.mo3ta.salo.generated.resources.rajab_adhkar_morning_short
import tools.mo3ta.salo.generated.resources.rajab_albaqara_done
import tools.mo3ta.salo.generated.resources.rajab_albaqara_not_done
import tools.mo3ta.salo.generated.resources.rajab_albaqara_title
import tools.mo3ta.salo.generated.resources.rajab_adhkar_title
import tools.mo3ta.salo.generated.resources.rajab_khatma_progress
import tools.mo3ta.salo.generated.resources.rajab_khatma_rajab_goal_cta
import tools.mo3ta.salo.generated.resources.rajab_khatma_title
import tools.mo3ta.salo.generated.resources.rajab_salawat_progress
import tools.mo3ta.salo.generated.resources.rajab_salawat_title
import tools.mo3ta.salo.generated.resources.rajab_works_section_subtitle
import tools.mo3ta.salo.generated.resources.rajab_works_section_title
import tools.mo3ta.salo.presentation.RajabWorksUiState
import tools.mo3ta.salo.ui.quran.QuranColors
import tools.mo3ta.salo.ui.ramadanprep.RamadanPrepPalette

object RajabWorksTags {
    const val SECTION = "rajab_works_section"
}

@Composable
fun RajabWorksSection(
    state: RajabWorksUiState,
    onOpenKhatma: () -> Unit,
    onOpenAlBaqara: () -> Unit,
    onOpenSalawat: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onApplyRajabKhatmaGoal: () -> Unit,
    showRajabKhatmaCta: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(RajabWorksTags.SECTION),
        shape = RoundedCornerShape(16.dp),
        color = RamadanPrepPalette.CreamTag,
        border = BorderStroke(1.dp, QuranColors.LightTeal.copy(alpha = 0.35f)),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(Res.string.rajab_works_section_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = RamadanPrepPalette.TitleGreen,
            )
            Text(
                text = stringResource(Res.string.rajab_works_section_subtitle),
                fontSize = 13.sp,
                color = RamadanPrepPalette.TitleGreen.copy(alpha = 0.85f),
                lineHeight = 18.sp,
            )
            RajabWorkRow(
                title = stringResource(Res.string.rajab_khatma_title),
                subtitle = if (state.khatmaWirdTarget > 0) {
                    stringResource(
                        Res.string.rajab_khatma_progress,
                        state.khatmaTodayNew.toArabicDigits(),
                        state.khatmaWirdTarget.toArabicDigits(),
                    )
                } else {
                    "${state.khatmaReadCount.toArabicDigits()} / ${tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT.toArabicDigits()}"
                },
                done = state.khatmaWirdDone,
                progress = if (state.khatmaWirdTarget > 0) {
                    state.khatmaTodayNew.toFloat() / state.khatmaWirdTarget
                } else {
                    state.khatmaReadCount.toFloat() / tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
                },
                onClick = onOpenKhatma,
            )
            if (showRajabKhatmaCta && state.khatmaRajabPagesPreview != null && !state.khatmaGoalIsRajabEnd) {
                OutlinedButton(
                    onClick = onApplyRajabKhatmaGoal,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, QuranColors.LightTeal),
                ) {
                    Text(
                        text = stringResource(
                            Res.string.rajab_khatma_rajab_goal_cta,
                            state.khatmaRajabPagesPreview.toArabicDigits(),
                        ),
                        color = QuranColors.LightTeal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            RajabWorkRow(
                title = stringResource(Res.string.rajab_albaqara_title),
                subtitle = if (state.alBaqaraDone) {
                    stringResource(Res.string.rajab_albaqara_done)
                } else {
                    stringResource(Res.string.rajab_albaqara_not_done)
                },
                done = state.alBaqaraDone,
                progress = if (state.alBaqaraDone) 1f else 0f,
                onClick = onOpenAlBaqara,
            )
            RajabWorkRow(
                title = stringResource(Res.string.rajab_salawat_title),
                subtitle = stringResource(
                    Res.string.rajab_salawat_progress,
                    state.salawatToday.toArabicDigits(),
                    RAJAB_SALAWAT_DAILY_TARGET.toArabicDigits(),
                ),
                done = state.salawatDone,
                progress = state.salawatToday.toFloat() / RAJAB_SALAWAT_DAILY_TARGET,
                onClick = onOpenSalawat,
            )
            val morningShort = stringResource(Res.string.rajab_adhkar_morning_short)
            val eveningShort = stringResource(Res.string.rajab_adhkar_evening_short)
            RajabWorkRow(
                title = stringResource(Res.string.rajab_adhkar_title),
                subtitle = buildString {
                    append(if (state.adhkarMorningDone) "$morningShort ✓" else "$morningShort —")
                    append(" · ")
                    append(if (state.adhkarEveningDone) "$eveningShort ✓" else "$eveningShort —")
                },
                done = state.adhkarMorningDone && state.adhkarEveningDone,
                progress = (
                    (if (state.adhkarMorningDone) 1 else 0) +
                        (if (state.adhkarEveningDone) 1 else 0)
                    ) / 2f,
                onClick = onOpenAdhkar,
            )
        }
    }
}

@Composable
private fun RajabWorkRow(
    title: String,
    subtitle: String,
    done: Boolean,
    progress: Float,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color(0xFF1F3D34),
                    textAlign = TextAlign.Start,
                    maxLines = 2,
                    overflow = TextOverflow.Clip,
                )
                Text(subtitle, fontSize = 12.sp, color = Color(0xFF4A6358), textAlign = TextAlign.Start)
            }
            if (done) {
                Text("✓", color = QuranColors.LightTeal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
        RajabWorkProgressBar(
            progress = progress.coerceIn(0f, 1f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .height(5.dp),
        )
    }
}

@Composable
private fun RajabWorkProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val track = Color(0xFFD8E8E0)
    val fill = QuranColors.LightTeal
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50)),
    ) {
        Box(Modifier.matchParentSize().background(track))
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .background(fill),
        )
    }
}
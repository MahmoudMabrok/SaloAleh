package tools.mo3ta.salo.ui.quran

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_forecast_behind
import tools.mo3ta.salo.generated.resources.khatma_forecast_line
import tools.mo3ta.salo.generated.resources.khatma_forecast_on_track
import tools.mo3ta.salo.generated.resources.khatma_goal_set_cta
import tools.mo3ta.salo.generated.resources.khatma_goal_summary
import tools.mo3ta.salo.generated.resources.khatma_wird_done
import tools.mo3ta.salo.generated.resources.khatma_wird_progress
import tools.mo3ta.salo.generated.resources.khatma_wird_edit
import tools.mo3ta.salo.generated.resources.khatma_wird_today
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui

@Composable
internal fun KhatmaPhase2Section(
    phase2: KhatmaPhase2Ui,
    isComplete: Boolean,
    onOpenGoalSheet: () -> Unit,
    onOpenWirdEdit: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (isComplete) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val goal = phase2.goalDate
        if (goal != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenGoalSheet),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.khatma_goal_summary, goal.toKhatmaGoalDateLabel()),
                    color = QuranColors.Muted,
                    fontSize = 12.sp,
                )
            }
            val target = phase2.dailyWirdTarget
            if (target > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (phase2.wirdDone) {
                            stringResource(Res.string.khatma_wird_done)
                        } else {
                            stringResource(Res.string.khatma_wird_today, target)
                        },
                        color = QuranColors.Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onOpenWirdEdit) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = stringResource(Res.string.khatma_wird_edit),
                            tint = QuranColors.GoldDeep,
                        )
                    }
                }
                if (!phase2.wirdDone) {
                    KhatmaWirdProgressBar(
                        progress = phase2.wirdProgress,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = stringResource(
                            Res.string.khatma_wird_progress,
                            phase2.newUniquePagesToday,
                            target,
                        ),
                        color = QuranColors.Muted,
                        fontSize = 12.sp,
                    )
                }
            }
        } else {
            Text(
                text = stringResource(Res.string.khatma_goal_set_cta),
                color = QuranColors.GoldDeep,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onOpenGoalSheet),
            )
        }
        val forecast = phase2.forecast
        if (forecast != null) {
            Text(
                text = stringResource(
                    Res.string.khatma_forecast_line,
                    forecast.projectedFinishDate.toString(),
                ),
                color = QuranColors.Muted,
                fontSize = 12.sp,
            )
            when (forecast.onTrack) {
                true -> Text(
                    text = stringResource(Res.string.khatma_forecast_on_track),
                    color = Color(0xFF2E7D32),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                false -> Text(
                    text = stringResource(Res.string.khatma_forecast_behind),
                    color = Color(0xFFC62828),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                null -> Unit
            }
        }
    }
}

/** Single rounded track; fill grows from the physical right (leading edge in Arabic RTL). */
@Composable
internal fun KhatmaWirdProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val fraction = progress.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(4.dp)
    // LTR + CenterEnd pins the fill to the physical right (Arabic reading start).
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier
                .testTag(KhatmaWirdProgressBarTrackTag)
                .height(6.dp)
                .clip(shape)
                .background(QuranColors.Track),
        ) {
            if (fraction > 0f) {
                Box(
                    Modifier
                        .testTag(KhatmaWirdProgressBarFillTag)
                        .fillMaxHeight()
                        .fillMaxWidth(fraction)
                        .align(Alignment.CenterEnd)
                        .background(QuranColors.GoldDeep, shape),
                )
            }
        }
    }
}

internal const val KhatmaWirdProgressBarTrackTag = "khatma_wird_bar_track"
internal const val KhatmaWirdProgressBarFillTag = "khatma_wird_bar_fill"
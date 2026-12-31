package tools.mo3ta.salo.ui.quran

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.MushafPageCreditFeedback
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.mushaf_page_credited
import tools.mo3ta.salo.generated.resources.quran_mushaf_milestone_10
import tools.mo3ta.salo.generated.resources.quran_mushaf_milestone_15
import tools.mo3ta.salo.generated.resources.quran_mushaf_milestone_20
import tools.mo3ta.salo.generated.resources.quran_mushaf_milestone_5

internal val MushafToastForest = Color(0xFF1A3D2E)
internal val MushafToastGold = Color(0xFFC9A227)
private val MushafToastGoldSoft = Color(0xFFE8D5A3)

internal const val MUSHAF_PAGE_CREDIT_TOAST_TAG = "mushaf_page_credit_toast"

@Composable
internal fun MushafPageCreditToast(
    feedback: MushafPageCreditFeedback?,
    visible: Boolean,
    darkPaper: Boolean,
    modifier: Modifier = Modifier,
) {
    if (feedback == null) return
    val message = mushafPageCreditMessage(feedback)
    val milestone = feedback is MushafPageCreditFeedback.DailyMilestone
    val pulse = rememberInfiniteTransition(label = "mushaf_page_credit_pulse")
    val scale by pulse.animateFloat(
        initialValue = if (milestone) 0.96f else 1f,
        targetValue = if (milestone) 1.04f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "mushaf_page_credit_scale",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + slideInVertically(
            initialOffsetY = { it / 4 },
            animationSpec = tween(280, easing = FastOutSlowInEasing),
        ),
        exit = fadeOut(tween(200)) + slideOutVertically(
            targetOffsetY = { it / 4 },
            animationSpec = tween(200),
        ),
        modifier = modifier,
    ) {
        Surface(
            modifier = Modifier
                .testTag(MUSHAF_PAGE_CREDIT_TOAST_TAG)
                .scale(scale),
            shape = RoundedCornerShape(20.dp),
            color = MushafToastForest.copy(alpha = if (darkPaper) 0.94f else 0.92f),
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, MushafToastGold.copy(alpha = if (milestone) 0.65f else 0.45f)),
        ) {
            Text(
                text = message,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                color = MushafToastGoldSoft,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 19.sp,
            )
        }
    }
}

@Composable
internal fun mushafPageCreditMessage(feedback: MushafPageCreditFeedback): String = when (feedback) {
    MushafPageCreditFeedback.WellDone -> stringResource(Res.string.mushaf_page_credited)
    is MushafPageCreditFeedback.DailyMilestone -> when (feedback.pagesCountedToday) {
        5 -> stringResource(Res.string.quran_mushaf_milestone_5)
        10 -> stringResource(Res.string.quran_mushaf_milestone_10)
        15 -> stringResource(Res.string.quran_mushaf_milestone_15)
        20 -> stringResource(Res.string.quran_mushaf_milestone_20)
        else -> stringResource(Res.string.mushaf_page_credited)
    }
}
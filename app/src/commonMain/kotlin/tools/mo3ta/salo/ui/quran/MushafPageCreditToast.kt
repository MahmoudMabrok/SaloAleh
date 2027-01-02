package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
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
    if (feedback == null || !visible) return

    val milestone = feedback is MushafPageCreditFeedback.DailyMilestone
    val pageLetters = feedback is MushafPageCreditFeedback.PageLetters
    val chipShape = RoundedCornerShape(20.dp)
    val chipColor = MushafToastForest
    val borderColor = MushafToastGold.copy(alpha = if (milestone) 0.65f else 0.45f)

    key(feedback) {
        Box(
            modifier = modifier
                .testTag(MUSHAF_PAGE_CREDIT_TOAST_TAG)
                .border(1.dp, borderColor, chipShape)
                .background(chipColor, chipShape)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Text(
                text = mushafPageCreditMessage(feedback),
                color = MushafToastGoldSoft,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = if (pageLetters) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 19.sp,
            )
        }
    }
}

@Composable
internal fun mushafPageCreditMessage(feedback: MushafPageCreditFeedback): String = when (feedback) {
    is MushafPageCreditFeedback.PageLetters -> mushafPageLettersChipText(
        pageLetters = feedback.pageLetters,
        todayLetters = feedback.todayLetters,
    )
    is MushafPageCreditFeedback.DailyMilestone -> when (feedback.pagesCountedToday) {
        5 -> stringResource(Res.string.quran_mushaf_milestone_5)
        10 -> stringResource(Res.string.quran_mushaf_milestone_10)
        15 -> stringResource(Res.string.quran_mushaf_milestone_15)
        20 -> stringResource(Res.string.quran_mushaf_milestone_20)
        else -> ""
    }
}
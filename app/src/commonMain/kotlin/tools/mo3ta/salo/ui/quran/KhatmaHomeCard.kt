package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_card_title
import tools.mo3ta.salo.generated.resources.khatma_complete_banner
import tools.mo3ta.salo.generated.resources.khatma_continue_last
import tools.mo3ta.salo.generated.resources.khatma_continue_unread
import tools.mo3ta.salo.generated.resources.khatma_history
import tools.mo3ta.salo.generated.resources.khatma_log
import tools.mo3ta.salo.generated.resources.khatma_map
import tools.mo3ta.salo.generated.resources.khatma_number
import tools.mo3ta.salo.generated.resources.khatma_percent
import tools.mo3ta.salo.generated.resources.khatma_place
import tools.mo3ta.salo.generated.resources.khatma_place_none
import tools.mo3ta.salo.generated.resources.khatma_progress
import tools.mo3ta.salo.generated.resources.khatma_remaining
import tools.mo3ta.salo.generated.resources.khatma_start_new
import tools.mo3ta.salo.generated.resources.khatma_started
import tools.mo3ta.salo.presentation.KhatmaUi

@Composable
internal fun KhatmaHomeCard(
    khatma: KhatmaUi,
    mushafReady: Boolean,
    onContinueUnread: () -> Unit,
    onContinueLast: () -> Unit,
    onLog: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenHistory: () -> Unit,
    onStartNext: () -> Unit,
    onOpenGoalSheet: () -> Unit = {},
    logVisible: Boolean = true,
    modifier: Modifier = Modifier,
    footer: @Composable ColumnScope.() -> Unit = {},
) {
    QuranPanel(modifier = modifier, contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.khatma_card_title),
                color = QuranColors.Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(Res.string.khatma_history),
                color = QuranColors.GoldDeep,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onOpenHistory),
            )
        }
        Text(
            text = stringResource(Res.string.khatma_number, khatma.number),
            color = QuranColors.GoldDeep,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 2.dp),
        )
        val start = khatma.start
        if (start != null) {
            Text(
                text = stringResource(Res.string.khatma_started, start.toString(), khatma.days),
                color = QuranColors.Muted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
        }
        if (khatma.isComplete) {
            Text(
                text = stringResource(Res.string.khatma_complete_banner),
                color = QuranColors.GoldDeep,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QuranProgressRing(
                fraction = khatma.readCount / KHATMA_PAGE_COUNT.toFloat(),
                modifier = Modifier.size(92.dp),
                fillColor = QuranColors.Gold,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(Res.string.khatma_progress, khatma.readCount, KHATMA_PAGE_COUNT),
                        color = QuranColors.Ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(Res.string.khatma_percent, khatma.percent),
                        color = QuranColors.GoldDeep,
                        fontSize = 12.sp,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f).padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val place = khatma.surahName
                Text(
                    text = if (place != null && khatma.juz != null && khatma.hizb != null) {
                        stringResource(Res.string.khatma_place, khatma.juz, khatma.hizb, place)
                    } else {
                        stringResource(Res.string.khatma_place_none)
                    },
                    color = QuranColors.Ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (!khatma.isComplete) {
                    Text(
                        text = stringResource(Res.string.khatma_remaining, khatma.remaining),
                        color = QuranColors.Muted,
                        fontSize = 13.sp,
                    )
                }
            }
        }
        KhatmaPhase2Section(
            phase2 = khatma.phase2,
            isComplete = khatma.isComplete,
            onOpenGoalSheet = onOpenGoalSheet,
        )
        if (khatma.isComplete) {
            KhatmaAction(
                label = stringResource(Res.string.khatma_start_new),
                filled = true,
                onClick = onStartNext,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
        } else if (mushafReady) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val unread = khatma.firstUnread
                if (unread != null) {
                    KhatmaAction(
                        label = stringResource(Res.string.khatma_continue_unread),
                        filled = true,
                        onClick = onContinueUnread,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (khatma.lastPage != null) {
                    KhatmaAction(
                        label = stringResource(Res.string.khatma_continue_last),
                        filled = false,
                        onClick = onContinueLast,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (logVisible) {
                KhatmaAction(
                    label = stringResource(Res.string.khatma_log),
                    filled = false,
                    onClick = onLog,
                    modifier = Modifier.weight(1f),
                )
            }
            KhatmaAction(
                label = stringResource(Res.string.khatma_map),
                filled = false,
                onClick = onOpenMap,
                modifier = Modifier.weight(1f),
            )
        }
        footer()
    }
}

@Composable
private fun KhatmaAction(
    label: String,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (filled) QuranColors.GoldDeep else QuranColors.Cream,
        border = BorderStroke(1.dp, QuranColors.Gold),
    ) {
        Text(
            text = label,
            color = if (filled) Color.White else QuranColors.Ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
        )
    }
}

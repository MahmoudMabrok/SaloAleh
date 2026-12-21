package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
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
import tools.mo3ta.salo.data.quran.MushafPageIndex
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_complete_banner
import tools.mo3ta.salo.generated.resources.khatma_continue_last_page
import tools.mo3ta.salo.generated.resources.khatma_current_title
import tools.mo3ta.salo.generated.resources.khatma_first_unread_label
import tools.mo3ta.salo.generated.resources.khatma_history
import tools.mo3ta.salo.generated.resources.khatma_hizb_label
import tools.mo3ta.salo.generated.resources.khatma_juz_label
import tools.mo3ta.salo.generated.resources.khatma_last_page_label
import tools.mo3ta.salo.generated.resources.khatma_local_note
import tools.mo3ta.salo.generated.resources.khatma_log
import tools.mo3ta.salo.generated.resources.khatma_map_link
import tools.mo3ta.salo.generated.resources.khatma_number_pill
import tools.mo3ta.salo.generated.resources.khatma_page_place
import tools.mo3ta.salo.generated.resources.khatma_percent
import tools.mo3ta.salo.generated.resources.khatma_place_none
import tools.mo3ta.salo.generated.resources.khatma_progress_big
import tools.mo3ta.salo.generated.resources.khatma_progress_of
import tools.mo3ta.salo.generated.resources.khatma_read_from_position
import tools.mo3ta.salo.generated.resources.khatma_remaining_banner
import tools.mo3ta.salo.generated.resources.khatma_remaining_detail
import tools.mo3ta.salo.generated.resources.khatma_repeat_note
import tools.mo3ta.salo.generated.resources.khatma_start_new
import tools.mo3ta.salo.generated.resources.khatma_started
import tools.mo3ta.salo.presentation.KhatmaUi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun KhatmaHomeCard(
    khatma: KhatmaUi,
    mushafReady: Boolean,
    onReadFromPosition: () -> Unit,
    onContinueLast: () -> Unit,
    onLog: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenHistory: () -> Unit,
    onStartNext: () -> Unit,
    onOpenGoalSheet: () -> Unit = {},
    onOpenLastPage: (Int) -> Unit = {},
    onOpenFirstUnread: (Int) -> Unit = {},
    challengeTodayCount: Int? = null,
    logVisible: Boolean = true,
    modifier: Modifier = Modifier,
    phase2Section: @Composable ColumnScope.() -> Unit = {},
    footer: @Composable ColumnScope.() -> Unit = {},
) {
    QuranPanel(modifier = modifier.padding(horizontal = 14.dp), contentPadding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.khatma_current_title),
                color = QuranColors.Ink,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KhatmaGoldPill(stringResource(Res.string.khatma_number_pill, khatma.number))
                Text(
                    text = stringResource(Res.string.khatma_history),
                    color = QuranColors.GoldDeep,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onOpenHistory),
                )
            }
        }
        val start = khatma.start
        if (start != null) {
            Text(
                text = stringResource(Res.string.khatma_started, start.toString(), khatma.days),
                color = QuranColors.Muted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 2.dp),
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
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QuranProgressRing(
                fraction = khatma.readCount / KHATMA_PAGE_COUNT.toFloat(),
                modifier = Modifier.size(118.dp),
                fillColor = QuranColors.Teal,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(Res.string.khatma_progress_big, khatma.readCount),
                        color = QuranColors.Ink,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        text = stringResource(Res.string.khatma_progress_of, KHATMA_PAGE_COUNT),
                        color = QuranColors.Muted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(Res.string.khatma_percent, khatma.percent),
                        color = QuranColors.Teal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    khatma.juz?.let { juz ->
                        KhatmaPosTile(
                            label = stringResource(Res.string.khatma_juz_label),
                            value = juz.toString(),
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                    khatma.hizb?.let { hizb ->
                        KhatmaPosTile(
                            label = stringResource(Res.string.khatma_hizb_label),
                            value = hizb.toString(),
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }
                khatma.lastPage?.let { page ->
                    val place = MushafPageIndex.place(page)
                    val openLast = mushafReady && page in 1..KHATMA_PAGE_COUNT
                    KhatmaPosTile(
                        label = stringResource(Res.string.khatma_last_page_label),
                        value = stringResource(Res.string.khatma_page_place, place.surahName, page),
                        span = 2,
                        onClick = if (openLast) {
                            { onOpenLastPage(page) }
                        } else {
                            null
                        },
                        testTag = if (openLast) KhatmaLastPageTileTag else null,
                    )
                } ?: KhatmaPosTile(
                    label = stringResource(Res.string.khatma_last_page_label),
                    value = stringResource(Res.string.khatma_place_none),
                    span = 2,
                )
                khatma.firstUnread?.let { page ->
                    val place = MushafPageIndex.place(page)
                    val openUnread = mushafReady && page in 1..KHATMA_PAGE_COUNT
                    KhatmaPosTile(
                        label = stringResource(Res.string.khatma_first_unread_label),
                        value = stringResource(Res.string.khatma_page_place, place.surahName, page),
                        valueColor = QuranColors.FirstUnread,
                        span = 2,
                        onClick = if (openUnread) {
                            { onOpenFirstUnread(page) }
                        } else {
                            null
                        },
                        testTag = if (openUnread) KhatmaFirstUnreadTileTag else null,
                    )
                }
            }
        }
        if (challengeTodayCount != null) {
            KhatmaCardDailyStatsRow(
                challengeTodayCount = challengeTodayCount,
                todayNewForKhatma = khatma.todayNewForKhatma,
            )
        }
        if (!khatma.isComplete) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(QuranColors.WarnBanner)
                    .border(1.dp, QuranColors.WarnBannerStroke, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.khatma_remaining_banner, khatma.remaining),
                    color = QuranColors.WarnBannerInk,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                )
                if (khatma.missedBehind > 0 && khatma.lastPage != null) {
                    Text(
                        text = stringResource(Res.string.khatma_remaining_detail, khatma.missedBehind, khatma.lastPage),
                        color = QuranColors.WarnBannerInk.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f).padding(start = 8.dp),
                    )
                }
            }
            KhatmaJuzProgressStrip(khatma.pages, modifier = Modifier.padding(top = 12.dp))
        }
        phase2Section()
        Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            if (khatma.isComplete) {
                KhatmaPrimaryButton(
                    label = stringResource(Res.string.khatma_start_new),
                    onClick = onStartNext,
                    gold = true,
                )
            } else if (mushafReady) {
                KhatmaPrimaryButton(
                    label = stringResource(Res.string.khatma_read_from_position),
                    onClick = onReadFromPosition,
                    gold = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                    if (khatma.lastPage != null) {
                        KhatmaPrimaryButton(
                            label = stringResource(Res.string.khatma_continue_last_page, khatma.lastPage),
                            onClick = onContinueLast,
                            modifier = Modifier.weight(1f),
                            gold = false,
                            multiline = true,
                        )
                    }
                    if (logVisible) {
                        KhatmaGhostButton(
                            label = stringResource(Res.string.khatma_log),
                            onClick = onLog,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                KhatmaGhostButton(label = stringResource(Res.string.khatma_map_link), onClick = onOpenMap)
            }
        }
        footer()
        Text(
            text = stringResource(Res.string.khatma_repeat_note),
            color = QuranColors.Muted,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 18.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        )
        Text(
            text = stringResource(Res.string.khatma_local_note),
            color = QuranColors.Muted,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        )
        KhatmaDailyPagesLogSection(
            log = khatma.dailyPagesLog,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}
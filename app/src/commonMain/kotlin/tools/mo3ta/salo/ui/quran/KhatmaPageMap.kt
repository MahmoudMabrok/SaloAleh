package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.data.quran.MushafPageIndex
import tools.mo3ta.salo.domain.UnreadRange
import tools.mo3ta.salo.domain.unreadGapsBeforeLast
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_back
import tools.mo3ta.salo.generated.resources.khatma_gap_read
import tools.mo3ta.salo.generated.resources.khatma_gaps_behind_title
import tools.mo3ta.salo.generated.resources.khatma_gaps_none
import tools.mo3ta.salo.generated.resources.khatma_juz
import tools.mo3ta.salo.generated.resources.khatma_juz_count
import tools.mo3ta.salo.generated.resources.khatma_juz_done
import tools.mo3ta.salo.generated.resources.khatma_juz_short
import tools.mo3ta.salo.generated.resources.khatma_legend_first
import tools.mo3ta.salo.generated.resources.khatma_legend_last
import tools.mo3ta.salo.generated.resources.khatma_legend_read
import tools.mo3ta.salo.generated.resources.khatma_legend_today
import tools.mo3ta.salo.generated.resources.khatma_legend_unread
import tools.mo3ta.salo.generated.resources.khatma_map_behind
import tools.mo3ta.salo.generated.resources.khatma_map_full_title
import tools.mo3ta.salo.generated.resources.khatma_map_jump_label
import tools.mo3ta.salo.generated.resources.khatma_map_read
import tools.mo3ta.salo.generated.resources.khatma_map_unread
import tools.mo3ta.salo.generated.resources.khatma_range
import tools.mo3ta.salo.generated.resources.khatma_range_one
import tools.mo3ta.salo.generated.resources.khatma_range_same
import tools.mo3ta.salo.generated.resources.khatma_range_span
import tools.mo3ta.salo.generated.resources.khatma_started
import tools.mo3ta.salo.presentation.KhatmaUi
import tools.mo3ta.salo.ui.PlatformBackHandler

@Composable
internal fun KhatmaPageMap(
    khatma: KhatmaUi,
    mushafReady: Boolean,
    onBack: () -> Unit,
    onOpenPage: (Int) -> Unit,
) {
    PlatformBackHandler(enabled = true, onBack = onBack)
    val gaps = remember(khatma.pages, khatma.lastPage) { unreadGapsBeforeLast(khatma.pages, khatma.lastPage) }
    var expandedJuz by remember(khatma.firstUnread) {
        mutableStateOf(khatma.firstUnread?.let { MushafPageIndex.juzOf(it) })
    }
    val subtitle = khatma.start?.let { stringResource(Res.string.khatma_started, it.toString(), khatma.days) }
    Column(modifier = Modifier.fillMaxSize().background(QuranColors.Cream).statusBarsPadding()) {
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.khatma_back), tint = Color.White)
                }
            }
            KhatmaHeroHeader(
                title = stringResource(Res.string.khatma_map_full_title, khatma.number),
                subtitle = subtitle,
                stats = {
                    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KhatmaMapSummaryStat(stringResource(Res.string.khatma_map_read), khatma.readCount.toString())
                        KhatmaMapSummaryStat(
                            stringResource(Res.string.khatma_map_unread),
                            khatma.remaining.toString(),
                            QuranColors.GoldLight,
                        )
                        KhatmaMapSummaryStat(
                            stringResource(Res.string.khatma_map_behind),
                            khatma.missedBehind.toString(),
                            QuranColors.GoldLight,
                        )
                    }
                },
            )
        }
        LegendRow(Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize().navigationBarsPadding().padding(horizontal = 12.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item {
                QuranPanel(contentPadding = 10.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (juz in 1..MushafPageIndex.JUZ_COUNT) {
                            CompactJuzRow(
                                juz = juz,
                                khatma = khatma,
                                expanded = expandedJuz == juz,
                                onToggle = { expandedJuz = if (expandedJuz == juz) null else juz },
                            )
                        }
                    }
                }
            }
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(QuranColors.WarnBanner)
                        .border(1.dp, QuranColors.WarnBannerStroke, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        stringResource(Res.string.khatma_gaps_behind_title),
                        color = QuranColors.WarnBannerInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                    )
                    if (gaps.isEmpty()) {
                        Text(
                            stringResource(Res.string.khatma_gaps_none),
                            color = QuranColors.Muted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
            items(gaps, key = { it.fromPage }) { gap ->
                GapRow(gap, mushafReady, onOpenPage)
            }
            item {
                val first = khatma.firstUnread
                if (mushafReady && first != null) {
                    val surah = MushafPageIndex.surahOf(first).nameArabic
                    KhatmaPrimaryButton(
                        label = stringResource(Res.string.khatma_map_jump_label, surah, first),
                        onClick = { onOpenPage(first) },
                        gold = true,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendRow(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        LegendChip(QuranColors.LightTeal, stringResource(Res.string.khatma_legend_read))
        LegendChip(QuranColors.GoldMid, stringResource(Res.string.khatma_legend_today))
        LegendChip(Color.White, stringResource(Res.string.khatma_legend_unread), border = Color(0xFFC9DDD3))
        LegendChip(Color.White, stringResource(Res.string.khatma_legend_first), outline = QuranColors.FirstUnread)
        LegendChip(QuranColors.LightTeal, stringResource(Res.string.khatma_legend_last), outline = QuranColors.Ink)
    }
}

@Composable
private fun LegendChip(color: Color, label: String, border: Color = Color.Transparent, outline: Color? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(11.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
                .then(
                    when {
                        outline != null -> Modifier.border(2.dp, outline, RoundedCornerShape(3.dp))
                        border != Color.Transparent -> Modifier.border(1.dp, border, RoundedCornerShape(3.dp))
                        else -> Modifier
                    },
                ),
        )
        Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = QuranColors.Muted, modifier = Modifier.padding(start = 4.dp))
    }
}

@Composable
private fun CompactJuzRow(juz: Int, khatma: KhatmaUi, expanded: Boolean, onToggle: () -> Unit) {
    val pages = MushafPageIndex.juzPages(juz).toList()
    val read = pages.count { it in khatma.pages }
    val total = pages.size
    val done = read == total && total > 0
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 2.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(Res.string.khatma_juz_short, juz),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = QuranColors.Muted,
                modifier = Modifier.width(30.dp),
            )
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                pages.forEach { page ->
                    val readToday = page in khatma.readToday
                    val readPage = page in khatma.pages
                    val first = page == khatma.firstUnread
                    val last = page == khatma.lastPage
                    val fill = when {
                        readToday -> QuranColors.GoldMid
                        readPage -> QuranColors.LightTeal
                        else -> Color.White
                    }
                    Box(
                        Modifier
                            .width(10.dp)
                            .height(11.dp)
                            .clip(RoundedCornerShape(2.5.dp))
                            .background(fill)
                            .border(1.dp, if (readPage || readToday) fill else Color(0xFFC9DDD3), RoundedCornerShape(2.5.dp))
                            .then(
                                when {
                                    first -> Modifier.border(2.dp, QuranColors.FirstUnread, RoundedCornerShape(2.5.dp))
                                    last -> Modifier.border(2.dp, QuranColors.Ink, RoundedCornerShape(2.5.dp))
                                    else -> Modifier
                                },
                            ),
                    )
                }
            }
            Text(
                if (done) stringResource(Res.string.khatma_juz_done) else stringResource(Res.string.khatma_juz_count, read, total),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (done) QuranColors.Teal else QuranColors.Muted,
                modifier = Modifier.width(34.dp),
            )
        }
        if (expanded) {
            BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                val gap = 3.dp
                val columns = 10
                val cellWidth = (maxWidth - gap * (columns - 1)) / columns
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    pages.chunked(columns).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                            row.forEach { page ->
                                PageCell(page, khatma, Modifier.width(cellWidth))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PageCell(page: Int, khatma: KhatmaUi, modifier: Modifier = Modifier) {
    val read = page in khatma.pages
    val readToday = page in khatma.readToday
    val first = page == khatma.firstUnread
    val last = page == khatma.lastPage
    val fill = when {
        first -> QuranColors.Card
        readToday -> QuranColors.GoldMid
        read -> QuranColors.LightTeal
        else -> Color.White
    }
    val border = when {
        first -> QuranColors.FirstUnread
        last -> QuranColors.Ink
        read || readToday -> fill
        else -> Color(0xFFC9DDD3)
    }
    val ink = if ((read || readToday) && !first) Color.White else QuranColors.Ink
    Box(
        modifier = modifier
            .height(20.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(fill)
            .border(if (first || last) 2.dp else 1.dp, border, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(page.toString(), color = ink, fontSize = 9.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun GapRow(range: UnreadRange, mushafReady: Boolean, onOpenPage: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                if (range.fromPage == range.toPage) {
                    stringResource(Res.string.khatma_range_one, range.fromPage)
                } else {
                    stringResource(Res.string.khatma_range, range.fromPage, range.toPage)
                },
                color = QuranColors.Ink,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
            )
            Text(
                if (range.startSurah == range.endSurah) {
                    stringResource(Res.string.khatma_range_same, range.startSurah, range.pageCount)
                } else {
                    stringResource(Res.string.khatma_range_span, range.startSurah, range.endSurah, range.pageCount)
                },
                color = QuranColors.Muted,
                fontSize = 11.sp,
            )
        }
        if (mushafReady) {
            Surface(onClick = { onOpenPage(range.fromPage) }, shape = RoundedCornerShape(10.dp), color = QuranColors.FirstUnread) {
                Text(
                    stringResource(Res.string.khatma_gap_read),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}
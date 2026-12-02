package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import tools.mo3ta.salo.domain.unreadRanges
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_back
import tools.mo3ta.salo.generated.resources.khatma_gap_read
import tools.mo3ta.salo.generated.resources.khatma_range
import tools.mo3ta.salo.generated.resources.khatma_range_one
import tools.mo3ta.salo.generated.resources.khatma_range_same
import tools.mo3ta.salo.generated.resources.khatma_range_span
import tools.mo3ta.salo.generated.resources.khatma_gaps_none
import tools.mo3ta.salo.generated.resources.khatma_gaps_title
import tools.mo3ta.salo.generated.resources.khatma_juz
import tools.mo3ta.salo.generated.resources.khatma_juz_count
import tools.mo3ta.salo.generated.resources.khatma_juz_done
import tools.mo3ta.salo.generated.resources.khatma_map_jump
import tools.mo3ta.salo.generated.resources.khatma_map_title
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
    val gaps = remember(khatma.pages) { unreadRanges(khatma.pages) }
    var expandedJuz by remember(khatma.firstUnread) {
        mutableStateOf(khatma.firstUnread?.let { MushafPageIndex.juzOf(it) })
    }
    Column(
        modifier = Modifier.fillMaxSize().background(QuranColors.Cream).statusBarsPadding(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.khatma_back),
                    tint = QuranColors.Ink,
                )
            }
            Text(
                text = stringResource(Res.string.khatma_map_title),
                color = QuranColors.Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().navigationBarsPadding().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                val first = khatma.firstUnread
                if (mushafReady && first != null) {
                    TextButton(onClick = { onOpenPage(first) }) {
                        Text(
                            text = stringResource(Res.string.khatma_map_jump),
                            color = QuranColors.GoldDeep,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            items(MushafPageIndex.JUZ_COUNT) { index ->
                val juz = index + 1
                JuzRow(
                    juz = juz,
                    khatma = khatma,
                    expanded = expandedJuz == juz,
                    onToggle = { expandedJuz = if (expandedJuz == juz) null else juz },
                )
            }
            item {
                Text(
                    text = stringResource(Res.string.khatma_gaps_title),
                    color = QuranColors.Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp),
                )
                if (gaps.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.khatma_gaps_none),
                        color = QuranColors.Muted,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 24.dp),
                    )
                }
            }
            items(gaps, key = { it.fromPage }) { gap ->
                RangeRow(range = gap, mushafReady = mushafReady, onOpenPage = onOpenPage)
            }
        }
    }
}

@Composable
private fun JuzRow(
    juz: Int,
    khatma: KhatmaUi,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val pages = MushafPageIndex.juzPages(juz).toList()
    val read = pages.count { it in khatma.pages }
    val total = pages.size
    val done = read == total && total > 0
    val untouched = read == 0
    val titleColor = when {
        done -> QuranColors.Teal
        untouched -> QuranColors.Muted
        else -> QuranColors.Ink
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (untouched) QuranColors.Track.copy(alpha = 0.18f) else QuranColors.Card)
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.khatma_juz, juz),
                color = titleColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (done) {
                    stringResource(Res.string.khatma_juz_done)
                } else {
                    stringResource(Res.string.khatma_juz_count, read, total)
                },
                color = titleColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        QuranLinearProgress(
            fraction = if (total == 0) 0f else read.toFloat() / total,
            modifier = Modifier.fillMaxWidth(),
        )
        if (expanded) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val gap = 3.dp
                val columns = 10
                val cellWidth = (maxWidth - gap * (columns - 1)) / columns
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    pages.chunked(columns).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                            row.forEach { page ->
                                PageCell(
                                    page = page,
                                    khatma = khatma,
                                    modifier = Modifier.width(cellWidth),
                                )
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
        readToday -> QuranColors.Gold
        read -> QuranColors.Teal
        else -> QuranColors.Track.copy(alpha = 0.35f)
    }
    val border = when {
        first -> QuranColors.Gold
        last -> QuranColors.Ink
        else -> Color.Transparent
    }
    val ink = if ((read || readToday) && !first) Color.White else QuranColors.Ink
    Box(
        modifier = modifier
            .height(20.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(fill)
            .border(1.dp, border, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = page.toString(), color = ink, fontSize = 9.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun RangeRow(
    range: UnreadRange,
    mushafReady: Boolean,
    onOpenPage: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (range.fromPage == range.toPage) {
                    stringResource(Res.string.khatma_range_one, range.fromPage)
                } else {
                    stringResource(Res.string.khatma_range, range.fromPage, range.toPage)
                },
                color = QuranColors.Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (range.startSurah == range.endSurah) {
                    stringResource(Res.string.khatma_range_same, range.startSurah, range.pageCount)
                } else {
                    stringResource(
                        Res.string.khatma_range_span,
                        range.startSurah,
                        range.endSurah,
                        range.pageCount,
                    )
                },
                color = QuranColors.Muted,
                fontSize = 12.sp,
            )
        }
        if (mushafReady) {
            TextButton(onClick = { onOpenPage(range.fromPage) }) {
                Text(
                    text = stringResource(Res.string.khatma_gap_read),
                    color = QuranColors.Teal,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

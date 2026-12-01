package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.data.quran.MushafPageIndex
import tools.mo3ta.salo.domain.KhatmaGap
import tools.mo3ta.salo.domain.unreadGaps
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_back
import tools.mo3ta.salo.generated.resources.khatma_gap
import tools.mo3ta.salo.generated.resources.khatma_gap_one
import tools.mo3ta.salo.generated.resources.khatma_gap_read
import tools.mo3ta.salo.generated.resources.khatma_gaps_none
import tools.mo3ta.salo.generated.resources.khatma_gaps_title
import tools.mo3ta.salo.generated.resources.khatma_juz
import tools.mo3ta.salo.generated.resources.khatma_legend_first
import tools.mo3ta.salo.generated.resources.khatma_legend_last
import tools.mo3ta.salo.generated.resources.khatma_legend_read
import tools.mo3ta.salo.generated.resources.khatma_legend_today
import tools.mo3ta.salo.generated.resources.khatma_legend_unread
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
    val gaps = remember(khatma.pages) { unreadGaps(khatma.pages) }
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
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                LegendRow()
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
                JuzRow(juz = index + 1, khatma = khatma)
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
            items(gaps, key = { "${it.surahNumber}-${it.fromPage}" }) { gap ->
                GapRow(gap = gap, mushafReady = mushafReady, onOpenPage = onOpenPage)
            }
        }
    }
}

@Composable
private fun LegendRow() {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LegendChip(QuranColors.Teal, stringResource(Res.string.khatma_legend_read))
            LegendChip(QuranColors.Gold, stringResource(Res.string.khatma_legend_today))
            LegendChip(QuranColors.Track.copy(alpha = 0.45f), stringResource(Res.string.khatma_legend_unread))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LegendChip(QuranColors.Card, stringResource(Res.string.khatma_legend_first), QuranColors.Gold)
            LegendChip(QuranColors.Teal, stringResource(Res.string.khatma_legend_last), QuranColors.Ink)
        }
    }
}

@Composable
private fun LegendChip(fill: Color, label: String, border: Color = Color.Transparent) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(fill)
                .border(1.dp, border, RoundedCornerShape(3.dp)),
        )
        Text(text = label, color = QuranColors.Muted, fontSize = 9.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun JuzRow(juz: Int, khatma: KhatmaUi) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(Res.string.khatma_juz, juz),
            color = QuranColors.Teal,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        MushafPageIndex.juzPages(juz).toList().chunked(15).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                row.forEach { page -> PageCell(page = page, khatma = khatma) }
            }
        }
    }
}

@Composable
private fun PageCell(page: Int, khatma: KhatmaUi) {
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
        modifier = Modifier
            .size(width = 22.dp, height = 18.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(fill)
            .border(1.dp, border, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = page.toString(), color = ink, fontSize = 7.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun GapRow(
    gap: KhatmaGap,
    mushafReady: Boolean,
    onOpenPage: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (gap.fromPage == gap.toPage) {
                stringResource(Res.string.khatma_gap_one, gap.surahName, gap.fromPage)
            } else {
                stringResource(Res.string.khatma_gap, gap.surahName, gap.fromPage, gap.toPage)
            },
            color = QuranColors.Ink,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f),
        )
        if (mushafReady) {
            TextButton(onClick = { onOpenPage(gap.fromPage) }) {
                Text(
                    text = stringResource(Res.string.khatma_gap_read),
                    color = QuranColors.Teal,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

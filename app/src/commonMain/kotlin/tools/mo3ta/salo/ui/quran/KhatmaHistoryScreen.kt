package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_back
import tools.mo3ta.salo.generated.resources.khatma_history_average_label
import tools.mo3ta.salo.generated.resources.khatma_history_compare_ongoing
import tools.mo3ta.salo.generated.resources.khatma_history_compare_title
import tools.mo3ta.salo.generated.resources.khatma_history_completed
import tools.mo3ta.salo.generated.resources.khatma_history_completed_count
import tools.mo3ta.salo.generated.resources.khatma_history_dates_note
import tools.mo3ta.salo.generated.resources.khatma_history_duration_col
import tools.mo3ta.salo.generated.resources.khatma_history_duration_note
import tools.mo3ta.salo.generated.resources.khatma_history_duration_ongoing
import tools.mo3ta.salo.generated.resources.khatma_history_end_col
import tools.mo3ta.salo.generated.resources.khatma_history_fastest_badge
import tools.mo3ta.salo.generated.resources.khatma_history_fastest_label
import tools.mo3ta.salo.generated.resources.khatma_history_faster_than
import tools.mo3ta.salo.generated.resources.khatma_history_first
import tools.mo3ta.salo.generated.resources.khatma_history_in_progress
import tools.mo3ta.salo.generated.resources.khatma_history_progress_left
import tools.mo3ta.salo.generated.resources.khatma_history_progress_read
import tools.mo3ta.salo.generated.resources.khatma_history_start_col
import tools.mo3ta.salo.generated.resources.khatma_history_title
import tools.mo3ta.salo.generated.resources.khatma_number
import tools.mo3ta.salo.generated.resources.khatma_stat_pages
import tools.mo3ta.salo.generated.resources.khatma_stat_rate
import tools.mo3ta.salo.presentation.KhatmaHistoryUi
import tools.mo3ta.salo.presentation.KhatmaUi
import tools.mo3ta.salo.ui.PlatformBackHandler

@Composable
internal fun KhatmaHistoryScreen(
    khatma: KhatmaUi,
    onBack: () -> Unit,
) {
    PlatformBackHandler(enabled = true, onBack = onBack)
    val completedCount = khatma.history.count { !it.inProgress }
    val maxDays = remember(khatma.history) { khatma.history.maxOfOrNull { it.days }?.coerceAtLeast(1) ?: 1 }
    Column(modifier = Modifier.fillMaxSize().background(QuranColors.Cream).statusBarsPadding()) {
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.khatma_back), tint = Color.White)
                }
            }
            KhatmaHeroHeader(
                title = stringResource(Res.string.khatma_history_title),
                subtitle = null,
                modifier = Modifier.padding(bottom = 12.dp),
                stats = {
                    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KhatmaMapSummaryStat(
                            stringResource(Res.string.khatma_history_completed_count),
                            completedCount.toString(),
                        )
                        KhatmaMapSummaryStat(
                            stringResource(Res.string.khatma_history_fastest_label),
                            khatma.fastestDays?.let { "$it" }.orEmpty(),
                            QuranColors.GoldLight,
                        )
                        KhatmaMapSummaryStat(
                            stringResource(Res.string.khatma_history_average_label),
                            khatma.averageDaysLabel.orEmpty(),
                        )
                    }
                },
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(khatma.history, key = { it.number }) { entry ->
                HistoryCard(entry, khatma.fastestDays, khatma.history)
            }
            item {
                CompareCard(khatma.history, maxDays)
                Text(
                    text = stringResource(Res.string.khatma_history_duration_note),
                    color = QuranColors.Muted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                )
                Text(
                    text = stringResource(Res.string.khatma_history_dates_note),
                    color = QuranColors.Muted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 24.dp),
                )
            }
        }
    }
}

@Composable
private fun HistoryCard(entry: KhatmaHistoryUi, fastestDays: Int?, all: List<KhatmaHistoryUi>) {
    val isFastest = !entry.inProgress && fastestDays != null && entry.days == fastestDays
    val border = if (entry.inProgress) QuranColors.LightTeal else QuranColors.Stroke
    QuranPanel(modifier = Modifier.border(1.5.dp, border, QuranShapes.Panel), contentPadding = 14.dp) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.khatma_number, entry.number), color = QuranColors.Ink, fontWeight = FontWeight.Black, fontSize = 16.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isFastest) HistoryTag(stringResource(Res.string.khatma_history_fastest_badge), gold = true)
                if (entry.inProgress) {
                    HistoryTag(stringResource(Res.string.khatma_history_in_progress), ongoing = true)
                } else {
                    HistoryTag(stringResource(Res.string.khatma_history_completed), done = true)
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(12.dp)).background(QuranColors.PosTile).padding(vertical = 5.dp),
        ) {
            DateCol(stringResource(Res.string.khatma_history_start_col), entry.start.toString(), Modifier.weight(1f))
            DateCol(stringResource(Res.string.khatma_history_end_col), entry.end?.toString() ?: "—", Modifier.weight(1f))
            DateCol(
                stringResource(Res.string.khatma_history_duration_col),
                if (entry.inProgress) {
                    stringResource(Res.string.khatma_history_duration_ongoing, entry.days)
                } else {
                    entry.days.toString()
                },
                Modifier.weight(1f),
            )
        }
        if (entry.inProgress) {
            Box(
                Modifier.fillMaxWidth().padding(top = 9.dp).height(8.dp).clip(RoundedCornerShape(5.dp)).background(QuranColors.Track),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(entry.pageCount / KHATMA_PAGE_COUNT.toFloat())
                        .height(8.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Brush.horizontalGradient(listOf(QuranColors.Teal, QuranColors.LightTeal))),
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    stringResource(Res.string.khatma_history_progress_read, entry.pageCount, KHATMA_PAGE_COUNT),
                    color = QuranColors.Muted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    stringResource(Res.string.khatma_history_progress_left, KHATMA_PAGE_COUNT - entry.pageCount),
                    color = QuranColors.Muted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        } else {
            val prior = all.filter { !it.inProgress && it.number < entry.number }.maxByOrNull { it.number }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "${stringResource(Res.string.khatma_stat_pages, entry.pageCount)} · ${stringResource(Res.string.khatma_stat_rate, entry.pagesPerDay)}",
                    color = QuranColors.Muted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                )
                when {
                    prior != null && entry.days < prior.days ->
                        Text(
                            stringResource(Res.string.khatma_history_faster_than, prior.days - entry.days),
                            color = QuranColors.Muted,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    entry.number == all.minOfOrNull { it.number } ->
                        Text(stringResource(Res.string.khatma_history_first), color = QuranColors.Muted, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DateCol(label: String, value: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = QuranColors.Muted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
        Text(value, color = QuranColors.Ink, fontSize = 13.5.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun HistoryTag(text: String, ongoing: Boolean = false, done: Boolean = false, gold: Boolean = false) {
    val bg = when {
        gold -> Brush.verticalGradient(listOf(QuranColors.GoldLight, QuranColors.Gold))
        done -> Brush.verticalGradient(listOf(QuranColors.GoldLight, QuranColors.Gold))
        ongoing -> Brush.linearGradient(listOf(QuranColors.PosTile, QuranColors.PosTile))
        else -> Brush.linearGradient(listOf(QuranColors.Track, QuranColors.Track))
    }
    val color = when {
        gold || done -> QuranColors.GoldBrown
        ongoing -> QuranColors.Teal
        else -> QuranColors.Ink
    }
    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .then(if (gold) Modifier.border(1.dp, QuranColors.GoldMid, RoundedCornerShape(20.dp)) else Modifier)
            .padding(horizontal = 10.dp, vertical = 2.dp),
    ) {
        Text(text, color = color, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun CompareCard(history: List<KhatmaHistoryUi>, maxDays: Int) {
    QuranPanel(contentPadding = 14.dp) {
        Text(stringResource(Res.string.khatma_history_compare_title), fontWeight = FontWeight.Black, fontSize = 13.sp, color = QuranColors.Ink)
        history.forEach { entry ->
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(Res.string.khatma_number, entry.number), Modifier.fillMaxWidth(0.22f), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = QuranColors.Muted)
                Box(
                    Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (entry.inProgress) {
                                Brush.horizontalGradient(listOf(QuranColors.LightTeal, QuranColors.Track))
                            } else if (entry.days == history.filter { !it.inProgress }.minOfOrNull { it.days }) {
                                Brush.horizontalGradient(listOf(QuranColors.GoldMid, QuranColors.Gold))
                            } else {
                                Brush.horizontalGradient(listOf(QuranColors.LightTeal, QuranColors.LightTeal))
                            },
                        ),
                ) {}
                Text(
                    if (entry.inProgress) stringResource(Res.string.khatma_history_compare_ongoing, entry.days) else entry.days.toString(),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = QuranColors.Muted,
                )
            }
        }
    }
}
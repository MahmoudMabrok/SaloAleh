package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_back
import tools.mo3ta.salo.generated.resources.khatma_history_average
import tools.mo3ta.salo.generated.resources.khatma_history_fastest
import tools.mo3ta.salo.generated.resources.khatma_history_in_progress
import tools.mo3ta.salo.generated.resources.khatma_history_open
import tools.mo3ta.salo.generated.resources.khatma_history_row
import tools.mo3ta.salo.generated.resources.khatma_history_title
import tools.mo3ta.salo.generated.resources.khatma_number
import tools.mo3ta.salo.presentation.KhatmaHistoryUi
import tools.mo3ta.salo.presentation.KhatmaUi
import tools.mo3ta.salo.ui.PlatformBackHandler

@Composable
internal fun KhatmaHistoryScreen(
    khatma: KhatmaUi,
    onBack: () -> Unit,
) {
    PlatformBackHandler(enabled = true, onBack = onBack)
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
                text = stringResource(Res.string.khatma_history_title),
                color = QuranColors.Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                val fastest = khatma.fastestDays
                val average = khatma.averageDaysLabel
                if (fastest != null && average != null) {
                    Text(
                        text = stringResource(Res.string.khatma_history_fastest, fastest),
                        color = QuranColors.GoldDeep,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = stringResource(Res.string.khatma_history_average, average),
                        color = QuranColors.Muted,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
            }
            items(khatma.history, key = { it.number }) { entry ->
                HistoryRow(entry)
            }
        }
    }
}

@Composable
private fun HistoryRow(entry: KhatmaHistoryUi) {
    QuranPanel(topOverlap = true, contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.khatma_number, entry.number),
                color = QuranColors.Ink,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            )
            if (entry.inProgress) {
                Text(
                    text = stringResource(Res.string.khatma_history_in_progress),
                    color = QuranColors.GoldDeep,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                )
            }
        }
        val detail = if (entry.end != null) {
            stringResource(
                Res.string.khatma_history_row,
                entry.start.toString(),
                entry.end.toString(),
                entry.days,
                entry.pagesPerDay,
            )
        } else {
            stringResource(
                Res.string.khatma_history_open,
                entry.start.toString(),
                entry.days,
                entry.pagesPerDay,
            )
        }
        Text(
            text = detail,
            color = QuranColors.Muted,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

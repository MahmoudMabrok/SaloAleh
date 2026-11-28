package tools.mo3ta.salo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.domain.AhlAlfadlEntry
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.ahl_alfadl_empty
import tools.mo3ta.salo.generated.resources.ahl_alfadl_entry_referrals
import tools.mo3ta.salo.generated.resources.ahl_alfadl_entry_salawat
import tools.mo3ta.salo.generated.resources.ahl_alfadl_stale
import tools.mo3ta.salo.generated.resources.ahl_alfadl_stale_undated
import tools.mo3ta.salo.generated.resources.ahl_alfadl_subtitle
import tools.mo3ta.salo.generated.resources.ahl_alfadl_summary
import tools.mo3ta.salo.generated.resources.ahl_alfadl_title
import tools.mo3ta.salo.generated.resources.experiences_retry
import tools.mo3ta.salo.presentation.AhlAlfadlViewModel

// Same visual language as أهل الذكر / Achievements dark screens.
private val AFNavy = Color(0xFF09142B)
private val AFMidNavy = Color(0xFF0F2040)
private val AFCardNavy = Color(0xFF132545)
private val AFGold = Color(0xFFD4AF37)
private val AFCream = Color(0xFFFFF8E7)
private val AFMuted = Color(0xFF9FAFC9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AhlAlfadlScreen(
    onBack: () -> Unit,
    viewModel: AhlAlfadlViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = AFNavy,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.ahl_alfadl_title),
                        color = AFCream,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = AFCream)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.load() }, enabled = !state.isRefreshing) {
                        if (state.isRefreshing) {
                            CircularProgressIndicator(modifier = Modifier.height(20.dp), color = AFGold, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.Refresh, contentDescription = stringResource(Res.string.experiences_retry), tint = AFCream)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AFMidNavy),
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.load() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
            ) {
                if (state.showingStale) {
                    StaleBanner(state.snapshotDate)
                }

                Text(
                    stringResource(Res.string.ahl_alfadl_subtitle),
                    color = AFMuted,
                    fontSize = 12.sp,
                    style = LocalTextStyle.current.copy(textDirection = TextDirection.Content),
                    modifier = Modifier.padding(top = 10.dp, bottom = 8.dp),
                )

                when {
                    state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AFGold)
                    }
                    state.snapshot == null || state.snapshot!!.referrers.isEmpty() -> EmptyState()
                    else -> {
                        val referrers = state.snapshot!!.referrers
                        Text(
                            stringResource(Res.string.ahl_alfadl_summary, referrers.size, state.snapshotDate),
                            color = AFMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            style = LocalTextStyle.current.copy(textDirection = TextDirection.Content),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                        )
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) {
                            itemsIndexed(referrers, key = { _, e -> e.id }) { index, entry ->
                                EntryRow(rank = index + 1, entry = entry)
                            }
                            item { Spacer(Modifier.height(24.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaleBanner(snapshotDate: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF3A2E10))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            if (snapshotDate.isBlank()) stringResource(Res.string.ahl_alfadl_stale_undated)
            else stringResource(Res.string.ahl_alfadl_stale, snapshotDate),
            color = AFGold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            style = LocalTextStyle.current.copy(textDirection = TextDirection.Content),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun EntryRow(rank: Int, entry: AhlAlfadlEntry) {
    val meta = ahlAlfadlMetaLine(entry.name, entry.id, entry.countryCode)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AFCardNavy)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(AFMidNavy)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Text(
                "$rank",
                color = when (rank) {
                    1 -> AFGold
                    2 -> Color(0xFFC8D1E0)
                    3 -> Color(0xFFCE8A54)
                    else -> AFMuted
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(Modifier.width(8.dp))
        FlagAvatar(entry.countryCode)
        Spacer(Modifier.width(10.dp))

        Column(Modifier.weight(1f)) {
            Text(
                entry.name,
                color = AFCream,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                style = LocalTextStyle.current.copy(textDirection = TextDirection.Content),
            )
            if (meta != null) {
                Text(meta, color = AFMuted, fontSize = 11.sp, maxLines = 1)
            }
            Text(
                stringResource(Res.string.ahl_alfadl_entry_referrals, entry.referralCount),
                color = AFMuted,
                fontSize = 12.sp,
                maxLines = 1,
                style = LocalTextStyle.current.copy(textDirection = TextDirection.Content),
            )
        }
        Text(
            stringResource(Res.string.ahl_alfadl_entry_salawat, formatCompact(entry.salawatTotal)),
            color = AFGold,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun FlagAvatar(countryCode: String) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(AFMidNavy),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = ahlAlfadlCountryCodeToFlag(countryCode),
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun EmptyState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            stringResource(Res.string.ahl_alfadl_empty),
            color = AFMuted,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            style = LocalTextStyle.current.copy(textDirection = TextDirection.Content),
            modifier = Modifier.padding(32.dp),
        )
    }
}

internal fun ahlAlfadlMetaLine(name: String, id: String, countryCode: String): String? {
    val showsId = id.isNotBlank() && !name.equals(id, ignoreCase = true)
    val code = countryCode.trim()
    return listOf(if (showsId) id else null, code.ifBlank { null })
        .filterNotNull()
        .joinToString(" · ")
        .ifBlank { null }
}

internal fun ahlAlfadlCountryCodeToFlag(code: String): String {
    if (code.length < 2) return "🌍"
    val base = 0x1F1E6 - 'A'.code
    return buildString {
        for (char in code.uppercase().take(2)) {
            val cp = base + char.code
            val high = ((cp - 0x10000) ushr 10) + 0xD800
            val low = ((cp - 0x10000) and 0x3FF) + 0xDC00
            append(high.toChar())
            append(low.toChar())
        }
    }
}

internal fun formatCompact(value: Long): String {
    val negative = value < 0
    val digits = (if (negative) -value else value).toString()
    val grouped = buildString {
        for ((index, char) in digits.withIndex()) {
            if (index > 0 && (digits.length - index) % 3 == 0) append(',')
            append(char)
        }
    }
    return if (negative) "-$grouped" else grouped
}

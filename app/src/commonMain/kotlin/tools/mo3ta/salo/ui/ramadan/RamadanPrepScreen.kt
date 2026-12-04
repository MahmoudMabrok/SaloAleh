@file:OptIn(ExperimentalMaterial3Api::class)

package tools.mo3ta.salo.ui.ramadan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.ramadan_prep_disclaimer
import tools.mo3ta.salo.generated.resources.ramadan_prep_empty
import tools.mo3ta.salo.generated.resources.ramadan_prep_from_diary
import tools.mo3ta.salo.generated.resources.ramadan_prep_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_prep_teaser_body
import tools.mo3ta.salo.generated.resources.ramadan_prep_title
import tools.mo3ta.salo.generated.resources.ramadan_prep_watched
import tools.mo3ta.salo.presentation.ramadan.RamadanPrepUiState
import tools.mo3ta.salo.presentation.ramadan.RamadanPrepVideoRowUi
import tools.mo3ta.salo.presentation.ramadan.RamadanPrepViewModel
import tools.mo3ta.salo.ui.PlatformBackHandler

@Composable
fun RamadanPrepHost(onBack: () -> Unit) {
    val viewModel: RamadanPrepViewModel = koinViewModel()
    val state = viewModel.state.collectAsStateWithLifecycle().value
    val uriHandler = LocalUriHandler.current
    PlatformBackHandler(enabled = true, onBack = onBack)
    RamadanPrepScreen(
        state = state,
        onBack = onBack,
        onVideoClick = { row ->
            row.watchUrl?.let { url ->
                viewModel.onVideoOpened(row.id)
                uriHandler.openUri(url)
            }
        },
    )
}

@Composable
fun RamadanPrepScreen(
    state: RamadanPrepUiState,
    onBack: () -> Unit,
    onVideoClick: (RamadanPrepVideoRowUi) -> Unit,
) {
    Scaffold(
        topBar = {
            RamadanTopBar(
                title = stringResource(Res.string.ramadan_prep_title),
                subtitle = stringResource(Res.string.ramadan_prep_subtitle),
                onBack = onBack,
            )
        },
        containerColor = RamadanPalette.Cream,
    ) { padding ->
        when {
            state.loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RamadanPalette.Forest)
            }
            state.sections.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(Res.string.ramadan_prep_empty), color = RamadanPalette.Forest.copy(alpha = 0.7f))
            }
            else -> LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                state.sections.forEach { section ->
                    item {
                        Text(
                            section.title,
                            color = RamadanPalette.Forest,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                    }
                    items(section.videos, key = { it.id }) { video ->
                        RamadanPrepVideoCard(video = video, onClick = { onVideoClick(video) })
                    }
                }
                item {
                    Text(
                        stringResource(Res.string.ramadan_prep_disclaimer),
                        color = RamadanPalette.Forest.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun RamadanPrepChallengesEntryCard(onOpen: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        colors = CardDefaults.cardColors(containerColor = RamadanPalette.Forest.copy(alpha = 0.92f)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("🎬", fontSize = 28.sp)
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(Res.string.ramadan_prep_title),
                    color = RamadanPalette.Cream,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
                Text(
                    stringResource(Res.string.ramadan_prep_teaser_body),
                    color = RamadanPalette.Cream.copy(alpha = 0.75f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

@Composable
private fun RamadanPrepVideoCard(video: RamadanPrepVideoRowUi, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        colors = CardDefaults.cardColors(containerColor = RamadanPalette.Cream),
        shape = shape,
        border = androidx.compose.foundation.BorderStroke(1.dp, RamadanPalette.Gold.copy(alpha = 0.35f)),
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RamadanPrepThumbnail(video.watched)
            Column(Modifier.weight(1f)) {
                Text(
                    video.title,
                    color = RamadanPalette.Forest,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    video.speaker,
                    color = RamadanPalette.Forest.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    video.durationLabel,
                    color = RamadanPalette.Gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            if (video.watched) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = stringResource(Res.string.ramadan_prep_watched),
                    tint = RamadanPalette.Forest,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun RamadanPrepThumbnail(watched: Boolean) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .size(width = 96.dp, height = 54.dp)
            .clip(shape)
            .background(RamadanPalette.Forest.copy(alpha = 0.85f))
            .border(1.dp, RamadanPalette.Gold.copy(alpha = 0.4f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (watched) "✓" else "▶",
            color = RamadanPalette.Gold,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
internal fun RamadanPrepLinkRow(onOpen: () -> Unit) {
    OutlinedPrepLink(onOpen)
}

@Composable
private fun OutlinedPrepLink(onOpen: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(RamadanPalette.Forest.copy(alpha = 0.08f))
            .border(1.dp, RamadanPalette.Gold.copy(alpha = 0.35f), shape)
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("🎬", fontSize = 22.sp)
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(Res.string.ramadan_prep_title),
                fontWeight = FontWeight.Bold,
                color = RamadanPalette.Forest,
                fontSize = 15.sp,
            )
            Text(
                stringResource(Res.string.ramadan_prep_from_diary),
                color = RamadanPalette.Forest.copy(alpha = 0.7f),
                fontSize = 12.sp,
            )
        }
    }
}
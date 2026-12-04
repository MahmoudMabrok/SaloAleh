package tools.mo3ta.salo.ui.ramadanprep

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.analytics.AnalyticsManager
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.ramadan_prep_done
import tools.mo3ta.salo.generated.resources.ramadan_prep_empty_body
import tools.mo3ta.salo.generated.resources.ramadan_prep_empty_title
import tools.mo3ta.salo.generated.resources.ramadan_prep_error_body
import tools.mo3ta.salo.generated.resources.ramadan_prep_error_retry
import tools.mo3ta.salo.generated.resources.ramadan_prep_error_title
import tools.mo3ta.salo.generated.resources.ramadan_prep_offline_notice
import tools.mo3ta.salo.generated.resources.ramadan_prep_subtitle
import tools.mo3ta.salo.generated.resources.ramadan_prep_title
import tools.mo3ta.salo.presentation.RamadanPrepUiState
import tools.mo3ta.salo.presentation.RamadanPrepViewModel
import tools.mo3ta.salo.ramadanprep.RamadanPrepSection
import tools.mo3ta.salo.ramadanprep.RamadanPrepVideo
import tools.mo3ta.salo.ramadanprep.formatDurationSec
import tools.mo3ta.salo.ramadanprep.watchUrl

@Composable
fun RamadanPrepScreen(
    onBack: () -> Unit,
    viewModel: RamadanPrepViewModel = koinViewModel(),
) {
    val analyticsManager: AnalyticsManager = koinInject()
  val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        analyticsManager.logView("RamadanPrepScreen")
    }

    RamadanPrepScreenContent(
        state = state,
        onBack = onBack,
        onRetry = viewModel::refresh,
        onVideoClick = { video ->
            viewModel.markWatched(video)
        },
    )
}

@Composable
fun RamadanPrepScreenContent(
    state: RamadanPrepUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onVideoClick: (RamadanPrepVideo) -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RamadanPrepPalette.PageBackground)
            .testTag("ramadan_prep_screen"),
    ) {
        RamadanPrepHeader(onBack = onBack)
        when {
            state.loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = RamadanPrepPalette.HeaderGreen)
                }
            }
            state.loadFailed -> {
                RamadanPrepMessageCard(
                    title = stringResource(Res.string.ramadan_prep_error_title),
                    body = stringResource(Res.string.ramadan_prep_error_body),
                    actionLabel = stringResource(Res.string.ramadan_prep_error_retry),
                    onAction = onRetry,
                    modifier = Modifier.testTag("ramadan_prep_error"),
                )
            }
            state.empty -> {
                RamadanPrepMessageCard(
                    title = stringResource(Res.string.ramadan_prep_empty_title),
                    body = stringResource(Res.string.ramadan_prep_empty_body),
                    modifier = Modifier.testTag("ramadan_prep_empty"),
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (state.offlineNotice) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RamadanPrepPalette.CreamTag,
                                border = BorderStroke(1.dp, RamadanPrepPalette.GoldStart.copy(alpha = 0.35f)),
                            ) {
                                Text(
                                    text = stringResource(Res.string.ramadan_prep_offline_notice),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    color = RamadanPrepPalette.TitleGreen,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                )
                            }
                        }
                    }
                    state.manifest?.sections.orEmpty().forEach { section ->
                        item(key = section.id) {
                            RamadanPrepSectionCard(
                                section = section,
                                watchedIds = state.watchedIds,
                                onVideoClick = { video ->
                                    onVideoClick(video)
                                    video.watchUrl()?.let { url ->
                                        runCatching { uriHandler.openUri(url) }
                                    }
                                },
                            )
                        }
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun RamadanPrepHeader(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(RamadanPrepPalette.HeaderGreenLight, RamadanPrepPalette.HeaderGreen),
                ),
            )
            .statusBarsPadding()
            .padding(bottom = 20.dp),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 4.dp),
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = Color.White,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.ramadan_prep_title),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(Res.string.ramadan_prep_subtitle),
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun RamadanPrepSectionCard(
    section: RamadanPrepSection,
    watchedIds: Set<String>,
    onVideoClick: (RamadanPrepVideo) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = RamadanPrepPalette.CardWhite,
        border = BorderStroke(1.dp, RamadanPrepPalette.CardStroke),
        tonalElevation = 0.dp,
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = section.title,
                color = RamadanPrepPalette.TitleGreen,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            section.videos.forEach { video ->
                RamadanPrepVideoRow(
                    video = video,
                    watched = video.id in watchedIds,
                    onClick = { onVideoClick(video) },
                )
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun RamadanPrepVideoRow(
    video: RamadanPrepVideo,
    watched: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = RamadanPrepPalette.PageBackground,
        border = BorderStroke(1.dp, RamadanPrepPalette.CardStroke),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                RamadanPrepPalette.AccentMintSoft.copy(alpha = 0.45f),
                                RamadanPrepPalette.HeaderGreenLight.copy(alpha = 0.35f),
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Default.PlayCircle,
                    contentDescription = null,
                    tint = RamadanPrepPalette.HeaderGreen,
                    modifier = Modifier.size(36.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    color = RamadanPrepPalette.TitleGreen,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${video.speaker} · ${formatDurationSec(video.durationSec)}",
                    color = RamadanPrepPalette.BodyMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (watched) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = RamadanPrepPalette.DoneGreen,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(Res.string.ramadan_prep_done),
                        color = RamadanPrepPalette.DoneGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun RamadanPrepMessageCard(
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(RamadanPrepPalette.AccentMintSoft.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (actionLabel != null) Icons.Default.Refresh else Icons.Default.VideocamOff,
                contentDescription = null,
                tint = RamadanPrepPalette.HeaderGreen,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            color = RamadanPrepPalette.TitleGreen,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            color = RamadanPrepPalette.BodyMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onAction) {
                Text(actionLabel, color = RamadanPrepPalette.HeaderGreenLight)
            }
        }
    }
}
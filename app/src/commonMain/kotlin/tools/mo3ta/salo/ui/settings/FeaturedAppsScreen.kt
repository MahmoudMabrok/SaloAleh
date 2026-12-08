package tools.mo3ta.salo.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import tools.mo3ta.salo.analytics.AnalyticsManager
import tools.mo3ta.salo.featuredapps.FeaturedApp
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.mohamed_lovers_back_cd
import tools.mo3ta.salo.generated.resources.settings_featured_apps_download
import tools.mo3ta.salo.generated.resources.settings_featured_apps_empty
import tools.mo3ta.salo.generated.resources.settings_featured_apps_offline
import tools.mo3ta.salo.generated.resources.settings_featured_apps_title
import tools.mo3ta.salo.presentation.FeaturedAppsViewModel
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.openPlayStoreListing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeaturedAppsScreen(
    onBack: () -> Unit,
    selectedAppId: String?,
    onSelectedAppIdChange: (String?) -> Unit,
    viewModel: FeaturedAppsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val analyticsManager: AnalyticsManager = koinInject()
    val selectedApp = selectedAppId?.let { id -> state.apps.firstOrNull { it.id == id } }

    LaunchedEffect(Unit) {
        analyticsManager.logView("FeaturedAppsScreen")
    }
    LaunchedEffect(selectedAppId, state.apps) {
        if (selectedAppId != null && state.apps.none { it.id == selectedAppId }) {
            onSelectedAppIdChange(null)
        }
    }

    val topBarTitle = selectedApp?.name ?: stringResource(Res.string.settings_featured_apps_title)
    val screenTag = if (selectedApp != null) "featured_app_detail_screen" else "featured_apps_screen"

    Scaffold(
        modifier = Modifier.testTag(screenTag),
        containerColor = Color(0xFF0f0f1a),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = topBarTitle,
                        color = MohamedLoversPalette.GoldGlow,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("featured_apps_back")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.mohamed_lovers_back_cd),
                            tint = MohamedLoversPalette.GoldGlow,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF16213e),
                ),
            )
        },
    ) { padding ->
        if (selectedApp != null) {
            FeaturedAppDetailContent(
                app = selectedApp,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        } else {
            FeaturedAppsListContent(
                offlineNotice = state.offlineNotice,
                apps = state.apps,
                onOpenDetail = { onSelectedAppIdChange(it.id) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("featured_apps_list"),
            )
        }
    }
}

@Composable
private fun FeaturedAppsListContent(
    offlineNotice: Boolean,
    apps: List<FeaturedApp>,
    onOpenDetail: (FeaturedApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        if (offlineNotice) {
            Text(
                text = stringResource(Res.string.settings_featured_apps_offline),
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
        if (apps.isEmpty()) {
            Text(
                text = stringResource(Res.string.settings_featured_apps_empty),
                color = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.padding(16.dp),
            )
        } else {
            apps.forEachIndexed { index, app ->
                FeaturedAppCard(
                    app = app,
                    onOpenDetail = { onOpenDetail(app) },
                    modifier = Modifier.testTag("featured_app_card_$index"),
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun FeaturedAppDetailContent(
    app: FeaturedApp,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SettingsAppIcon(
                iconUrl = app.iconUrl,
                contentDescription = app.name,
                modifier = Modifier.size(72.dp),
            )
            Text(
                text = app.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            )
        }
        if (app.description.isNotEmpty()) {
            Text(
                text = app.description,
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 15.sp,
                lineHeight = 24.sp,
            )
        }
        FeaturedAppDownloadButton(
            onOpenPlay = { openPlayStoreListing(app.id, app.playUrl) },
        )
    }
}

@Composable
internal fun FeaturedAppCard(
    app: FeaturedApp,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenDetail),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SettingsAppIcon(
                iconUrl = app.iconUrl,
                contentDescription = app.name,
                modifier = Modifier.size(56.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (app.description.isNotEmpty()) {
                    Text(
                        text = app.description,
                        color = Color.White.copy(alpha = 0.58f),
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
        FeaturedAppDownloadButton(
            onOpenPlay = { openPlayStoreListing(app.id, app.playUrl) },
        )
    }
}

@Composable
private fun FeaturedAppDownloadButton(onOpenPlay: () -> Unit) {
    OutlinedButton(
        onClick = onOpenPlay,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MohamedLoversPalette.GoldGlow,
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MohamedLoversPalette.GoldBase.copy(alpha = 0.65f),
        ),
    ) {
        Text(
            text = stringResource(Res.string.settings_featured_apps_download),
            fontWeight = FontWeight.SemiBold,
        )
    }
}
package tools.mo3ta.salo.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun SettingsAppIcon(
    iconUrl: String?,
    contentDescription: String?,
    modifier: Modifier,
)
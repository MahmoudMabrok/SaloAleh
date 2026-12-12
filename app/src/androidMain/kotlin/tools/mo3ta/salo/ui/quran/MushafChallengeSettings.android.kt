package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.mushaf_reader_settings_cd
import tools.mo3ta.salo.generated.resources.quran_mushaf_settings_entry

@Composable
private fun MushafChallengeSettingsSheetHost(
    showSheet: Boolean,
    onDismiss: () -> Unit,
    paperIsDark: Boolean,
) {
    if (showSheet) {
        MushafReaderSettingsSheet(
            onDismiss = onDismiss,
            paperIsDark = paperIsDark,
        )
    }
}

@Composable
actual fun MushafChallengeSettingsIcon(modifier: Modifier) {
    val prefs: MushafReaderPreferences = koinInject()
    var showSheet by remember { mutableStateOf(false) }
    IconButton(
        onClick = { showSheet = true },
        modifier = modifier.testTag("quran_challenge_mushaf_settings"),
    ) {
        Icon(
            imageVector = Icons.Outlined.Settings,
            contentDescription = stringResource(Res.string.mushaf_reader_settings_cd),
            tint = QuranColors.Ink,
        )
    }
    MushafChallengeSettingsSheetHost(
        showSheet = showSheet,
        onDismiss = { showSheet = false },
        paperIsDark = prefs.darkPaper,
    )
}

@Composable
actual fun MushafChallengeSettingsRow(modifier: Modifier) {
    val prefs: MushafReaderPreferences = koinInject()
    var showSheet by remember { mutableStateOf(false) }
    Surface(
        onClick = { showSheet = true },
        modifier = modifier
            .fillMaxWidth()
            .testTag("quran_challenge_mushaf_settings_row"),
        shape = RoundedCornerShape(14.dp),
        color = QuranColors.Card,
        border = BorderStroke(1.dp, QuranColors.Stroke),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = null,
                tint = QuranColors.Teal,
            )
            Text(
                text = stringResource(Res.string.quran_mushaf_settings_entry),
                color = QuranColors.Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
    MushafChallengeSettingsSheetHost(
        showSheet = showSheet,
        onDismiss = { showSheet = false },
        paperIsDark = prefs.darkPaper,
    )
}
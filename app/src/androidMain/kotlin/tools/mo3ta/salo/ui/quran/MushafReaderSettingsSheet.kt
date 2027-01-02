package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import tools.mo3ta.salo.data.quran.MushafReaderPreferences
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.settings_mushaf_header
import tools.mo3ta.salo.ui.settings.MushafSettingsSection

@Composable
internal fun mushafReaderSettingsSheetColor(paperIsDark: Boolean): Color =
    if (paperIsDark) Color(0xFF1C1F18) else Color(0xFF1A3D2E)

/** Scrollable mushaf settings body — shared by the modal sheet and Robolectric snapshots. */
@Composable
internal fun MushafReaderSettingsPanel(
    paperIsDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val prefs: MushafReaderPreferences = koinInject()
    val pageCurl by prefs.pageCurlFlow.collectAsState()
    val textSize by prefs.textSizeFlow.collectAsState()
    val lineSpacing by prefs.lineSpacingFlow.collectAsState()
    val revision by prefs.revisionFlow.collectAsState()

    var style by remember(revision) { mutableStateOf(prefs.style) }
    var darkPaper by remember(revision) { mutableStateOf(prefs.darkPaper) }
    var twoPageSpread by remember(revision) { mutableStateOf(prefs.twoPageSpread) }
    var divisionMarks by remember(revision) { mutableStateOf(prefs.divisionMarks) }
    var pageNumberSize by remember(revision) { mutableStateOf(prefs.pageNumberSize) }
    var frameSpacing by remember(revision) { mutableStateOf(prefs.frameSpacing) }
    var showPageLetters by remember(revision) { mutableStateOf(prefs.showPageLettersAfterCredit) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = mushafReaderSettingsSheetColor(paperIsDark),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(Res.string.settings_mushaf_header),
                color = Color(0xFFD4A853),
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            MushafSettingsSection(
                style = style,
                onStyle = { selected ->
                    style = selected
                    prefs.style = selected
                    val marks = selected.divisionMarksByDefault
                    divisionMarks = marks
                    prefs.divisionMarks = marks
                },
                darkPaper = darkPaper,
                onDarkPaper = { checked ->
                    darkPaper = checked
                    prefs.darkPaper = checked
                },
                pageCurl = pageCurl,
                onPageCurl = { checked -> prefs.pageCurl = checked },
                twoPageSpread = twoPageSpread,
                onTwoPageSpread = { checked ->
                    twoPageSpread = checked
                    prefs.twoPageSpread = checked
                },
                divisionMarks = divisionMarks,
                onDivisionMarks = { checked ->
                    divisionMarks = checked
                    prefs.divisionMarks = checked
                },
                showPageLettersAfterCredit = showPageLetters,
                onShowPageLettersAfterCredit = { checked ->
                    showPageLetters = checked
                    prefs.showPageLettersAfterCredit = checked
                },
                textSize = textSize,
                onTextSize = { size -> prefs.textSize = size },
                lineSpacing = lineSpacing,
                onLineSpacing = { spacing -> prefs.lineSpacing = spacing },
                pageNumberSize = pageNumberSize,
                onPageNumberSize = { size ->
                    pageNumberSize = size
                    prefs.pageNumberSize = size
                },
                frameSpacing = frameSpacing,
                onFrameSpacing = { spacing ->
                    frameSpacing = spacing
                    prefs.frameSpacing = spacing
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MushafReaderSettingsSheet(
    onDismiss: () -> Unit,
    paperIsDark: Boolean,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = mushafReaderSettingsSheetColor(paperIsDark),
        scrimColor = Color.Black.copy(alpha = 0.45f),
    ) {
        MushafReaderSettingsPanel(paperIsDark = paperIsDark)
    }
}
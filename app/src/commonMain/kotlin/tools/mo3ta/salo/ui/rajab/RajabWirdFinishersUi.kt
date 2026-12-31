package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.rajab.RajabFinisher
import tools.mo3ta.salo.domain.rajab.RajabFinisherSummary
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_finishers_others_few
import tools.mo3ta.salo.generated.resources.rajab_finishers_others_many
import tools.mo3ta.salo.generated.resources.rajab_finishers_others_two
import tools.mo3ta.salo.generated.resources.rajab_finishers_show_all
import tools.mo3ta.salo.generated.resources.rajab_finishers_sheet_title_adhkar_evening
import tools.mo3ta.salo.generated.resources.rajab_finishers_sheet_title_adhkar_morning
import tools.mo3ta.salo.generated.resources.rajab_finishers_sheet_title_albaqara
import tools.mo3ta.salo.generated.resources.rajab_finishers_sheet_title_khatma
import tools.mo3ta.salo.generated.resources.rajab_finishers_sheet_title_salawat
import tools.mo3ta.salo.generated.resources.rajab_finishers_sheet_title_sadaqah
import tools.mo3ta.salo.generated.resources.rajab_finishers_sheet_title_silat_rahim
import tools.mo3ta.salo.generated.resources.rajab_finishers_sheet_title_qiyam
import androidx.compose.material3.Surface
import tools.mo3ta.salo.generated.resources.rajab_finishers_adhkar_evening_inline
import tools.mo3ta.salo.generated.resources.rajab_finishers_adhkar_morning_inline
import tools.mo3ta.salo.generated.resources.rajab_finishers_today_prefix
import tools.mo3ta.salo.ui.components.LeaderboardFlagAvatar
import tools.mo3ta.salo.ui.countryCodeToFlag

@Composable
fun RajabWirdFinishersInline(
    wirdId: RajabWirdId,
    finishers: List<RajabFinisher>,
    modifier: Modifier = Modifier,
    /** When set, replaces [rajab_finishers_today_prefix] (adhkar morning/evening rows). */
    inlineLabelRes: org.jetbrains.compose.resources.StringResource? = null,
) {
    if (finishers.isEmpty()) return
    var sheetOpen by remember { mutableStateOf(false) }
    val others = RajabFinisherSummary.othersCount(finishers)
    val suffix = when (others) {
        0 -> ""
        1 -> stringResource(Res.string.rajab_finishers_others_few)
        2 -> stringResource(Res.string.rajab_finishers_others_two)
        else -> stringResource(Res.string.rajab_finishers_others_many, others.toArabicDigits())
    }
    val namesPart = remember(finishers) {
        RajabFinisherSummary.compactNames(finishers) { countryCodeToFlag(it) }
    }
    val namesBody = if (suffix.isEmpty()) namesPart else "$namesPart $suffix"
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag(RajabFinishersTags.inlineRow(wirdId)),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val lineText = if (inlineLabelRes != null) {
                stringResource(inlineLabelRes, namesBody)
            } else {
                stringResource(Res.string.rajab_finishers_today_prefix, namesBody)
            }
            Text(
                text = lineText,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = RajabUiTheme.mutedText(),
                lineHeight = 18.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            if (finishers.size > RajabFinisherSummary.COMPACT_NAME_CAP) {
                Text(
                    text = stringResource(Res.string.rajab_finishers_show_all),
                    modifier = Modifier.clickable { sheetOpen = true },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = RajabUiTheme.accent(),
                )
            }
        }
    }
    if (sheetOpen) {
        RajabFinishersSheet(
            wirdId = wirdId,
            finishers = finishers,
            onDismiss = { sheetOpen = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RajabFinishersSheet(
    wirdId: RajabWirdId,
    finishers: List<RajabFinisher>,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = RajabUiTheme.sectionSurface(),
    ) {
        RajabFinishersSheetContent(
            titleRes = rajabFinishersSheetTitleRes(wirdId),
            finishers = finishers,
        )
    }
}

@Composable
fun rajabFinishersSheetTitleRes(wirdId: RajabWirdId): org.jetbrains.compose.resources.StringResource =
    when (wirdId) {
        RajabWirdId.KhatmaWird -> Res.string.rajab_finishers_sheet_title_khatma
        RajabWirdId.AlBaqara -> Res.string.rajab_finishers_sheet_title_albaqara
        RajabWirdId.Salawat1000 -> Res.string.rajab_finishers_sheet_title_salawat
        RajabWirdId.AdhkarMorning -> Res.string.rajab_finishers_sheet_title_adhkar_morning
        RajabWirdId.AdhkarEvening -> Res.string.rajab_finishers_sheet_title_adhkar_evening
        RajabWirdId.Sadaqah -> Res.string.rajab_finishers_sheet_title_sadaqah
        RajabWirdId.SilatRahim -> Res.string.rajab_finishers_sheet_title_silat_rahim
        RajabWirdId.QiyamLayl -> Res.string.rajab_finishers_sheet_title_qiyam
    }

/** Static pane for Robolectric captures (ModalBottomSheet often paints blank). */
@Composable
fun RajabFinishersSheetPreviewPane(
    wirdId: RajabWirdId,
    finishers: List<RajabFinisher>,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = RajabUiTheme.sectionSurface(),
    ) {
        RajabFinishersSheetContent(
            titleRes = rajabFinishersSheetTitleRes(wirdId),
            finishers = finishers,
            modifier = Modifier.padding(vertical = 12.dp),
        )
    }
}

@Composable
fun RajabFinishersSheetContent(
    titleRes: org.jetbrains.compose.resources.StringResource,
    finishers: List<RajabFinisher>,
    modifier: Modifier = Modifier,
) {
    val totalLabel = finishers.size.toArabicDigits()
    Column(
        modifier
            .fillMaxWidth()
            .testTag(RajabFinishersTags.SHEET)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(titleRes, totalLabel),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = RajabUiTheme.titleText(),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start,
        )
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            finishers.forEach { finisher ->
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LeaderboardFlagAvatar(countryCode = finisher.country, size = 32.dp)
                    Text(
                        text = finisher.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = RajabUiTheme.titleText(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
fun rajabAdhkarFinisherInlineLabelRes(wirdId: RajabWirdId): org.jetbrains.compose.resources.StringResource? =
    when (wirdId) {
        RajabWirdId.AdhkarMorning -> Res.string.rajab_finishers_adhkar_morning_inline
        RajabWirdId.AdhkarEvening -> Res.string.rajab_finishers_adhkar_evening_inline
        else -> null
    }

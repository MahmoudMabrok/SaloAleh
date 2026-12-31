package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_button
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_button_highlight
import tools.mo3ta.salo.generated.resources.rajab_past_month_certificate_button

object RajabMonthCertificateEntryTags {
    const val BUTTON = "rajab_month_certificate_entry_button"
    const val PAST_RAJAB_BUTTON = "rajab_past_month_certificate_entry_button"
    /** Screenshot fixture: past-Rajab + current-month certificate rows in Shaʿbān prep. */
    const val SHABAN_ENTRIES_BLOCK = "rajab_shaban_certificate_entries"
}

@Composable
fun RajabMonthCertificateEntryButton(
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pastRajabLabel: Boolean = false,
) {
    val label = when {
        pastRajabLabel -> stringResource(Res.string.rajab_past_month_certificate_button)
        highlighted -> stringResource(Res.string.rajab_month_certificate_button_highlight)
        else -> stringResource(Res.string.rajab_month_certificate_button)
    }
    val border = if (highlighted) RajabUiTheme.accent() else RajabUiTheme.border()
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag(
                if (pastRajabLabel) RajabMonthCertificateEntryTags.PAST_RAJAB_BUTTON
                else RajabMonthCertificateEntryTags.BUTTON,
            ),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, border),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = if (highlighted) RajabUiTheme.accent() else RajabUiTheme.titleText(),
        ),
    ) {
        Text(label, fontWeight = if (highlighted) FontWeight.Bold else FontWeight.SemiBold)
    }
}
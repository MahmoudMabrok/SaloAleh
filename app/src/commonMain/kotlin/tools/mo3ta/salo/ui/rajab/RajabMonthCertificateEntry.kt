package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
    const val BUTTON_LOCKED = "rajab_month_certificate_entry_button_locked"
    const val PAST_RAJAB_BUTTON = "rajab_past_month_certificate_entry_button"
    /** Screenshot fixture: past-Rajab + current-month certificate rows in Shaʿbān prep. */
    const val SHABAN_ENTRIES_BLOCK = "rajab_shaban_certificate_entries"
}

@Composable
fun RajabMonthCertificateEntryButton(
    highlighted: Boolean,
    locked: Boolean,
    onClick: () -> Unit,
    onLockedClick: () -> Unit,
    modifier: Modifier = Modifier,
    pastRajabLabel: Boolean = false,
) {
    val label = when {
        locked -> stringResource(Res.string.rajab_month_certificate_button)
        pastRajabLabel -> stringResource(Res.string.rajab_past_month_certificate_button)
        highlighted -> stringResource(Res.string.rajab_month_certificate_button_highlight)
        else -> stringResource(Res.string.rajab_month_certificate_button)
    }
    val showHighlight = highlighted && !locked
    val border = when {
        locked -> RajabUiTheme.border()
        showHighlight -> RajabUiTheme.accent()
        else -> RajabUiTheme.border()
    }
  val contentColor = when {
        locked -> RajabUiTheme.mutedText()
        showHighlight -> RajabUiTheme.accent()
        else -> RajabUiTheme.titleText()
    }
    OutlinedButton(
        onClick = if (locked) onLockedClick else onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag(
                when {
                    locked -> RajabMonthCertificateEntryTags.BUTTON_LOCKED
                    pastRajabLabel -> RajabMonthCertificateEntryTags.PAST_RAJAB_BUTTON
                    else -> RajabMonthCertificateEntryTags.BUTTON
                },
            ),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, border),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = contentColor,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (locked) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(label, fontWeight = if (showHighlight) FontWeight.Bold else FontWeight.SemiBold)
        }
    }
}
package tools.mo3ta.salo.ui.rajab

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.rajab.RajabPrepMonthStatsSnapshot
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.daily_wird_share
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_close
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_show_sadaqa_total
import tools.mo3ta.salo.ui.PlatformBackHandler

object RajabMonthCertificateTags {
    const val SCREEN = "rajab_month_certificate_screen"
    const val SHOW_SADAQA_SWITCH = "rajab_month_certificate_show_sadaqa_switch"
}

@Composable
fun RajabMonthCertificateScreen(
    snapshot: RajabPrepMonthStatsSnapshot,
    sharerDisplayName: String?,
    showSadaqaTotal: Boolean,
    onShowSadaqaTotalChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onShare: (showSadaqaTotal: Boolean) -> Unit,
) {
    val showSadaqaToggle = snapshot.sadaqaMonthlyTotal > 0L

    PlatformBackHandler(enabled = true, onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RajabUiTheme.pageBackground())
            .testTag(RajabMonthCertificateTags.SCREEN),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RajabMonthCertificateCard(
                snapshot = snapshot,
                sharerDisplayName = sharerDisplayName,
                showSadaqaTotal = showSadaqaTotal,
            )
            if (showSadaqaToggle) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(RajabMonthCertificateTags.SHOW_SADAQA_SWITCH),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(Res.string.rajab_month_certificate_show_sadaqa_total),
                        modifier = Modifier.weight(1f).padding(end = 12.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                        color = RajabUiTheme.titleText(),
                        fontWeight = FontWeight.Medium,
                    )
                    Switch(
                        checked = showSadaqaTotal,
                        onCheckedChange = onShowSadaqaTotalChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = RajabUiTheme.accent(),
                        ),
                    )
                }
            }
            Button(
                onClick = { onShare(showSadaqaTotal) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RajabUiTheme.accent(),
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(stringResource(Res.string.daily_wird_share), fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.Share, contentDescription = null)
            }
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(Res.string.rajab_month_certificate_close),
                    color = RajabUiTheme.bodyText(),
                )
            }
        }
    }
}
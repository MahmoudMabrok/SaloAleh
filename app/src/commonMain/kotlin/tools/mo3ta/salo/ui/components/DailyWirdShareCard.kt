package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.daily_wird_attested_body
import tools.mo3ta.salo.generated.resources.rajab_share_app_label
import tools.mo3ta.salo.generated.resources.daily_wird_share_app_footer
import tools.mo3ta.salo.generated.resources.rajab_wird_share_card_byline
import tools.mo3ta.salo.ui.rajab.RajabUiTheme
import tools.mo3ta.salo.ui.rajab.embedDisplayNameForShare

object DailyWirdShareCardTags {
    const val CARD = "daily_wird_share_card"
    const val SHARER_LINE = "daily_wird_share_sharer_line"
}

@Composable
fun DailyWirdShareCard(
    badgeLabel: String,
    title: String,
    dateLine: String,
    hexBandLabel: String,
    attested: Boolean,
    sharerDisplayName: String?,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .width(400.dp)
            .testTag(DailyWirdShareCardTags.CARD),
        shape = RoundedCornerShape(20.dp),
        color = RajabUiTheme.cardSurface(),
        border = BorderStroke(1.dp, RajabUiTheme.border()),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            WirdMedallionBadge(label = badgeLabel, bandLabel = hexBandLabel)

            sharerDisplayName?.let { rawName ->
                val embedded = embedDisplayNameForShare(rawName)
                Text(
                    text = stringResource(Res.string.rajab_wird_share_card_byline, embedded),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(DailyWirdShareCardTags.SHARER_LINE),
                    style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Rtl),
                    fontWeight = FontWeight.Bold,
                    color = RajabUiTheme.accent(),
                    lineHeight = 26.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Clip,
                )
            }

            Text(
                text = title,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineSmall.copy(textDirection = TextDirection.Rtl),
                fontWeight = FontWeight.Bold,
                color = RajabUiTheme.titleText(),
                lineHeight = 32.sp,
                textAlign = TextAlign.Center,
            )

            ShareInfoRow(
                icon = {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = RajabUiTheme.mutedText(),
                        modifier = Modifier.size(20.dp),
                    )
                },
                text = dateLine,
            )

            if (attested) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = RajabUiTheme.doneFill(),
                    border = BorderStroke(1.dp, RajabUiTheme.border()),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = RajabUiTheme.accent(),
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = stringResource(Res.string.daily_wird_attested_body),
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            color = RajabUiTheme.doneText(),
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Start,
                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = stringResource(
                    Res.string.daily_wird_share_app_footer,
                    stringResource(Res.string.rajab_share_app_label),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = RajabUiTheme.mutedText(),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ShareInfoRow(icon: @Composable () -> Unit, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        icon()
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            color = RajabUiTheme.bodyText(),
            lineHeight = 22.sp,
            textAlign = TextAlign.Start,
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
        )
    }
}
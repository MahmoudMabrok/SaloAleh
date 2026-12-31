package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.rajab.RajabPrepMonthStatsSnapshot
import tools.mo3ta.salo.domain.rajab.formatRajabDaysActiveInMonthLabel
import tools.mo3ta.salo.domain.rajab.formatRajabMonthCertificateTitle
import tools.mo3ta.salo.domain.rajab.formatRajabMonthLongestStreakLabel
import tools.mo3ta.salo.domain.rajab.formatRajabWirdCompletionDaysLabel
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.daily_wird_share_app_footer
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_button
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_closing
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_days_active
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_longest_streak
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_sadaqa_total
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_wird_line
import tools.mo3ta.salo.generated.resources.rajab_share_app_label
import tools.mo3ta.salo.generated.resources.rajab_wird_share_card_byline
import tools.mo3ta.salo.ui.components.WirdMedallionBadge

object RajabMonthCertificateCardTags {
    const val CARD = "rajab_month_certificate_card"
    const val SADAQA_LINE = "rajab_month_certificate_sadaqa_line"
}

@Composable
fun RajabMonthCertificateCard(
    snapshot: RajabPrepMonthStatsSnapshot,
    sharerDisplayName: String?,
    modifier: Modifier = Modifier,
) {
    val title = formatRajabMonthCertificateTitle(snapshot.hijriYear, snapshot.hijriMonth)
    val daysActiveLine = formatRajabDaysActiveInMonthLabel(snapshot.daysActive, snapshot.monthDays)
    val streakLine = formatRajabMonthLongestStreakLabel(snapshot.longestStreakOverall)

    Surface(
        modifier = modifier
            .width(400.dp)
            .testTag(RajabMonthCertificateCardTags.CARD),
        shape = RoundedCornerShape(20.dp),
        color = RajabUiTheme.cardSurface(),
        border = BorderStroke(1.dp, RajabUiTheme.border()),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WirdMedallionBadge(
                label = stringResource(Res.string.rajab_month_certificate_button),
                bandLabel = snapshot.hijriYear.toArabicDigits(),
            )

            sharerDisplayName?.let { rawName ->
                Text(
                    text = stringResource(
                        Res.string.rajab_wird_share_card_byline,
                        embedDisplayNameForShare(rawName),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Rtl),
                    fontWeight = FontWeight.Bold,
                    color = RajabUiTheme.accent(),
                    lineHeight = 26.sp,
                    textAlign = TextAlign.Center,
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

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (line in snapshot.perWird) {
                    if (line.completionDays <= 0) continue
                    val badge = rajabWirdBadgeLabel(line.wirdId)
                    val countLabel = formatRajabWirdCompletionDaysLabel(line.completionDays)
                    Text(
                        text = stringResource(
                            Res.string.rajab_month_certificate_wird_line,
                            badge,
                            countLabel,
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                        color = RajabUiTheme.bodyText(),
                        lineHeight = 22.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start,
                    )
                }
            }

            Text(
                text = stringResource(Res.string.rajab_month_certificate_days_active, daysActiveLine),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                color = RajabUiTheme.bodyText(),
                lineHeight = 22.sp,
                textAlign = TextAlign.Start,
            )

            Text(
                text = stringResource(Res.string.rajab_month_certificate_longest_streak, streakLine),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                color = RajabUiTheme.bodyText(),
                lineHeight = 22.sp,
                textAlign = TextAlign.Start,
            )

            if (snapshot.sadaqaMonthlyTotal > 0L) {
                Text(
                    text = stringResource(
                        Res.string.rajab_month_certificate_sadaqa_total,
                        snapshot.sadaqaMonthlyTotal.toString().toArabicDigits(),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(RajabMonthCertificateCardTags.SADAQA_LINE),
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                    color = RajabUiTheme.bodyText(),
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Start,
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = stringResource(Res.string.rajab_month_certificate_closing),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                fontWeight = FontWeight.SemiBold,
                color = RajabUiTheme.accent(),
                textAlign = TextAlign.Center,
            )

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
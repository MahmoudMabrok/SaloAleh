package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.rajab.RajabPrepMonthStatsSnapshot
import tools.mo3ta.salo.domain.rajab.formatLongArabicIndicGrouped
import tools.mo3ta.salo.domain.rajab.formatRajabDaysActiveInMonthLabel
import tools.mo3ta.salo.domain.rajab.formatRajabMonthCertificateMonthName
import tools.mo3ta.salo.domain.rajab.formatRajabMonthCertificateTitle
import tools.mo3ta.salo.domain.rajab.formatRajabMonthGregorianRangeLine
import tools.mo3ta.salo.domain.rajab.formatRajabMonthLongestStreakLabel
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.formatRajabKhatmaCertificateDistinctPagesValue
import tools.mo3ta.salo.domain.rajab.formatRajabWirdCompletionDaysLabel
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.daily_wird_share_app_footer
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_button
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_closing
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_days_active
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_longest_streak
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_sadaqa_total
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_witness_intro
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_witness_month
import tools.mo3ta.salo.generated.resources.rajab_share_app_label
import tools.mo3ta.salo.ui.components.WirdMedallionBadge
import tools.mo3ta.salo.ui.rajab.embedDisplayNameForShare

object RajabMonthCertificateCardTags {
    const val CARD = "rajab_month_certificate_card"
    const val SADAQA_LINE = "rajab_month_certificate_sadaqa_line"
    const val WITNESS_BLOCK = "rajab_month_certificate_witness_block"
    const val CLOSING_LINE = "rajab_month_certificate_closing_line"
    const val FOOTER_LINE = "rajab_month_certificate_footer_line"
    /** Robolectric: same sizing as the off-screen share capture layer. */
    const val SHARE_CAPTURE_ROOT = "rajab_month_certificate_share_capture_root"
}

@Composable
fun RajabMonthCertificateCard(
    snapshot: RajabPrepMonthStatsSnapshot,
    sharerDisplayName: String?,
    showSadaqaTotal: Boolean,
    modifier: Modifier = Modifier,
    /** Share bitmap uses exact margins; drop elevation so shadow is not clipped. */
    forShareBitmap: Boolean = false,
) {
    val title = formatRajabMonthCertificateTitle(snapshot.hijriYear, snapshot.hijriMonth)
    val gregRange = formatRajabMonthGregorianRangeLine(snapshot.hijriYear, snapshot.hijriMonth)
    val monthWitness = formatRajabMonthCertificateMonthName(snapshot.hijriYear, snapshot.hijriMonth)
    val daysActiveValue = formatRajabDaysActiveInMonthLabel(snapshot.daysActive, snapshot.monthDays)
    val streakValue = formatRajabMonthLongestStreakLabel(snapshot.longestStreakOverall)

    Surface(
        modifier = modifier
            .width(400.dp)
            .testTag(RajabMonthCertificateCardTags.CARD),
        shape = RoundedCornerShape(20.dp),
        color = RajabUiTheme.cardSurface(),
        border = BorderStroke(1.dp, RajabUiTheme.border()),
        shadowElevation = if (forShareBitmap) 0.dp else 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            WirdMedallionBadge(
                label = stringResource(Res.string.rajab_month_certificate_button),
                bandLabel = monthWitness.take(8),
            )

            Text(
                text = title,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineSmall.copy(textDirection = TextDirection.Rtl),
                fontWeight = FontWeight.Bold,
                color = RajabUiTheme.titleText(),
                lineHeight = 32.sp,
                textAlign = TextAlign.Center,
            )

            Text(
                text = gregRange,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                color = RajabUiTheme.mutedText(),
                textAlign = TextAlign.Center,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(RajabMonthCertificateCardTags.WITNESS_BLOCK),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(Res.string.rajab_month_certificate_witness_intro),
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                    color = RajabUiTheme.bodyText(),
                    textAlign = TextAlign.Center,
                )
                sharerDisplayName?.let { rawName ->
                    Text(
                        text = embedDisplayNameForShare(rawName),
                        style = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Rtl),
                        fontWeight = FontWeight.Bold,
                        color = RajabUiTheme.accent(),
                        textAlign = TextAlign.Center,
                        lineHeight = 28.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Clip,
                    )
                }
                Text(
                    text = stringResource(Res.string.rajab_month_certificate_witness_month, monthWitness),
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                    color = RajabUiTheme.bodyText(),
                    textAlign = TextAlign.Center,
                )
            }

            HorizontalDivider(color = RajabUiTheme.border())

            val wirdLines = snapshot.perWird.filter { it.completionDays > 0 }
            if (wirdLines.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    wirdLines.forEachIndexed { index, line ->
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = RajabUiTheme.border().copy(alpha = 0.55f),
                            )
                        }
                        CertificateWirdRow(
                            name = rajabWirdCertificateLabel(line.wirdId),
                            value = if (line.wirdId == RajabWirdId.KhatmaWird) {
                                formatRajabKhatmaCertificateDistinctPagesValue(
                                    line.completionDays,
                                    line.distinctMushafPages,
                                )
                            } else {
                                formatRajabWirdCompletionDaysLabel(line.completionDays)
                            },
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = RajabUiTheme.doneFill(),
                border = BorderStroke(1.dp, RajabUiTheme.border()),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CertificateSummaryRow(
                        label = stringResource(Res.string.rajab_month_certificate_days_active),
                        value = daysActiveValue,
                    )
                    CertificateSummaryRow(
                        label = stringResource(Res.string.rajab_month_certificate_longest_streak),
                        value = streakValue,
                    )
                    if (showSadaqaTotal && snapshot.sadaqaMonthlyTotal > 0L) {
                        CertificateSummaryRow(
                            label = stringResource(Res.string.rajab_month_certificate_sadaqa_total),
                            value = formatLongArabicIndicGrouped(snapshot.sadaqaMonthlyTotal),
                            modifier = Modifier.testTag(RajabMonthCertificateCardTags.SADAQA_LINE),
                            emphasized = true,
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            Text(
                text = stringResource(Res.string.rajab_month_certificate_closing),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(RajabMonthCertificateCardTags.CLOSING_LINE),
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
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(RajabMonthCertificateCardTags.FOOTER_LINE),
            )
        }
    }
}

@Composable
private fun CertificateWirdRow(name: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
            color = RajabUiTheme.titleText(),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Start,
            lineHeight = 22.sp,
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = RajabUiTheme.trackColor(),
            border = BorderStroke(1.dp, RajabUiTheme.border()),
        ) {
            Text(
                text = value,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelLarge.copy(textDirection = TextDirection.Rtl),
                fontWeight = FontWeight.SemiBold,
                color = RajabUiTheme.accent(),
            )
        }
    }
}

@Composable
private fun CertificateSummaryRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
            color = RajabUiTheme.bodyText(),
            textAlign = TextAlign.Start,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold,
            color = if (emphasized) RajabUiTheme.accent() else RajabUiTheme.titleText(),
            textAlign = TextAlign.End,
        )
    }
}
package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_sadaqa_row_today
import tools.mo3ta.salo.generated.resources.rajab_sadaqa_totals_section_community
import tools.mo3ta.salo.generated.resources.rajab_sadaqa_totals_section_yours

@Composable
fun RajabSadaqaTotalsPanel(
    communityToday: Long,
    communityMonth: Long,
    yoursToday: Long,
    yoursMonth: Long,
    hijriMonthLabel: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = RajabUiTheme.cardSurface(),
        border = BorderStroke(1.dp, RajabUiTheme.border()),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RajabSadaqaTotalsSection(
                heading = stringResource(Res.string.rajab_sadaqa_totals_section_community),
                today = communityToday,
                month = communityMonth,
                hijriMonthLabel = hijriMonthLabel,
            )
            HorizontalDivider(color = RajabUiTheme.border())
            RajabSadaqaTotalsSection(
                heading = stringResource(Res.string.rajab_sadaqa_totals_section_yours),
                today = yoursToday,
                month = yoursMonth,
                hijriMonthLabel = hijriMonthLabel,
            )
        }
    }
}

@Composable
private fun RajabSadaqaTotalsSection(
    heading: String,
    today: Long,
    month: Long,
    hijriMonthLabel: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = heading,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = RajabUiTheme.titleText(),
        )
        RajabSadaqaAmountRow(
            label = stringResource(Res.string.rajab_sadaqa_row_today),
            amount = today,
        )
        RajabSadaqaAmountRow(
            label = hijriMonthLabel,
            amount = month,
        )
    }
}

@Composable
private fun RajabSadaqaAmountRow(label: String, amount: Long) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = RajabUiTheme.mutedText(),
        )
        Text(
            text = formatRajabAmountLabel(amount),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = RajabUiTheme.bodyText(),
        )
    }
}
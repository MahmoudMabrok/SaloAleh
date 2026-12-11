package tools.mo3ta.salo.ui

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.data.time.priorCompetitionRoundKey
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.calendar_month_01
import tools.mo3ta.salo.generated.resources.calendar_month_02
import tools.mo3ta.salo.generated.resources.calendar_month_03
import tools.mo3ta.salo.generated.resources.calendar_month_04
import tools.mo3ta.salo.generated.resources.calendar_month_05
import tools.mo3ta.salo.generated.resources.calendar_month_06
import tools.mo3ta.salo.generated.resources.calendar_month_07
import tools.mo3ta.salo.generated.resources.calendar_month_08
import tools.mo3ta.salo.generated.resources.calendar_month_09
import tools.mo3ta.salo.generated.resources.calendar_month_10
import tools.mo3ta.salo.generated.resources.calendar_month_11
import tools.mo3ta.salo.generated.resources.calendar_month_12
import tools.mo3ta.salo.generated.resources.recap_round_date_range

@Composable
internal fun formatCompetitionRoundRangeLabel(roundKey: String): String {
    val end = LocalDate.parse(roundKey)
    val start = LocalDate.parse(priorCompetitionRoundKey(roundKey))
    return stringResource(
        Res.string.recap_round_date_range,
        start.dayOfMonth.toArabicIndicDigits(),
        calendarMonthName(start.monthNumber),
        end.dayOfMonth.toArabicIndicDigits(),
        calendarMonthName(end.monthNumber),
        end.year.toArabicIndicDigits(),
    )
}

@Composable
private fun calendarMonthName(monthNumber: Int): String = when (monthNumber) {
    1 -> stringResource(Res.string.calendar_month_01)
    2 -> stringResource(Res.string.calendar_month_02)
    3 -> stringResource(Res.string.calendar_month_03)
    4 -> stringResource(Res.string.calendar_month_04)
    5 -> stringResource(Res.string.calendar_month_05)
    6 -> stringResource(Res.string.calendar_month_06)
    7 -> stringResource(Res.string.calendar_month_07)
    8 -> stringResource(Res.string.calendar_month_08)
    9 -> stringResource(Res.string.calendar_month_09)
    10 -> stringResource(Res.string.calendar_month_10)
    11 -> stringResource(Res.string.calendar_month_11)
    12 -> stringResource(Res.string.calendar_month_12)
    else -> ""
}
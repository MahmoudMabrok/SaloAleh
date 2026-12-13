package tools.mo3ta.salo.ui.rajab

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.hijriWeekdayLabelArabic
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.play_store_link
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_adhkar_evening
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_adhkar_morning
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_albaqara
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_khatma
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_salawat
import tools.mo3ta.salo.generated.resources.rajab_wird_share_text
import tools.mo3ta.salo.generated.resources.rajab_wird_title_adhkar_evening
import tools.mo3ta.salo.generated.resources.rajab_wird_title_adhkar_morning
import tools.mo3ta.salo.generated.resources.rajab_wird_title_albaqara
import tools.mo3ta.salo.generated.resources.rajab_wird_title_khatma
import tools.mo3ta.salo.generated.resources.rajab_wird_title_salawat
import tools.mo3ta.salo.generated.resources.rajab_wird_hexband_khatma
import tools.mo3ta.salo.generated.resources.rajab_wird_hexband_today
import tools.mo3ta.salo.ui.shareText

@Composable
fun rajabWirdBadgeLabel(wirdId: RajabWirdId): String = when (wirdId) {
    RajabWirdId.KhatmaWird -> stringResource(Res.string.rajab_wird_badge_khatma)
    RajabWirdId.AlBaqara -> stringResource(Res.string.rajab_wird_badge_albaqara)
    RajabWirdId.Salawat1000 -> stringResource(Res.string.rajab_wird_badge_salawat)
    RajabWirdId.AdhkarMorning -> stringResource(Res.string.rajab_wird_badge_adhkar_morning)
    RajabWirdId.AdhkarEvening -> stringResource(Res.string.rajab_wird_badge_adhkar_evening)
}

@Composable
fun rajabWirdHexBandLabel(wirdId: RajabWirdId): String = when (wirdId) {
    RajabWirdId.KhatmaWird -> stringResource(Res.string.rajab_wird_hexband_khatma)
    RajabWirdId.AlBaqara,
    RajabWirdId.Salawat1000,
    RajabWirdId.AdhkarMorning,
    RajabWirdId.AdhkarEvening,
    -> stringResource(Res.string.rajab_wird_hexband_today)
}

@Composable
fun rajabWirdTitle(wirdId: RajabWirdId, today: LocalDate): String {
    val weekdayDate = hijriWeekdayLabelArabic(today)
    return when (wirdId) {
        RajabWirdId.KhatmaWird -> stringResource(Res.string.rajab_wird_title_khatma, weekdayDate)
        RajabWirdId.AlBaqara -> stringResource(Res.string.rajab_wird_title_albaqara, weekdayDate)
        RajabWirdId.Salawat1000 -> stringResource(Res.string.rajab_wird_title_salawat, weekdayDate)
        RajabWirdId.AdhkarMorning -> stringResource(Res.string.rajab_wird_title_adhkar_morning, weekdayDate)
        RajabWirdId.AdhkarEvening -> stringResource(Res.string.rajab_wird_title_adhkar_evening, weekdayDate)
    }
}

@Composable
fun rememberRajabWirdShareAction(wirdId: RajabWirdId): () -> Unit {
    val badge = rajabWirdBadgeLabel(wirdId)
    val store = stringResource(Res.string.play_store_link)
    val body = stringResource(Res.string.rajab_wird_share_text, badge, store)
    return { shareText(body) }
}
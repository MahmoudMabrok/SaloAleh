package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.formatRajabWirdDateLine
import tools.mo3ta.salo.domain.rajab.hijriWeekdayLabelArabic
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_share_app_label
import tools.mo3ta.salo.generated.resources.play_store_link
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_adhkar_evening
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_adhkar_morning
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_albaqara
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_khatma
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_salawat
import tools.mo3ta.salo.generated.resources.rajab_wird_hexband_khatma
import tools.mo3ta.salo.generated.resources.rajab_wird_hexband_today
import tools.mo3ta.salo.generated.resources.rajab_wird_share_text
import tools.mo3ta.salo.generated.resources.rajab_wird_share_text_named
import tools.mo3ta.salo.generated.resources.rajab_wird_title_adhkar_evening
import tools.mo3ta.salo.generated.resources.rajab_wird_title_adhkar_morning
import tools.mo3ta.salo.generated.resources.rajab_wird_title_albaqara
import tools.mo3ta.salo.generated.resources.rajab_wird_title_khatma
import tools.mo3ta.salo.generated.resources.rajab_wird_title_salawat
import tools.mo3ta.salo.ui.components.DailyWirdShareCard
import tools.mo3ta.salo.ui.shareBitmap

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
fun rajabWirdShareMessage(badge: String, storeUrl: String, sharerName: String?): String {
    val appLabel = stringResource(Res.string.rajab_share_app_label)
    if (sharerName.isNullOrBlank()) {
        return stringResource(Res.string.rajab_wird_share_text, badge, appLabel, storeUrl)
    }
    val embedded = embedDisplayNameForShare(sharerName)
    return stringResource(Res.string.rajab_wird_share_text_named, embedded, badge, appLabel, storeUrl)
}

@Composable
fun rememberRajabWirdShareAction(
    wirdId: RajabWirdId,
    today: LocalDate,
    attested: Boolean,
): () -> Unit {
    val sessionStore: MohamedLoversSessionStore = koinInject()
    val sharerName = sessionStore.shareableDisplayName()

    val badge = rajabWirdBadgeLabel(wirdId)
    val title = rajabWirdTitle(wirdId, today)
    val dateLine = formatRajabWirdDateLine(today)
    val hexBand = rajabWirdHexBandLabel(wirdId)
    val storeUrl = stringResource(Res.string.play_store_link)
    val shareMessage = rajabWirdShareMessage(badge, storeUrl, sharerName)

    var capturing by remember { mutableStateOf(false) }
    val graphicsLayer = rememberGraphicsLayer()

    if (capturing) {
        Box(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val w = 400.dp.roundToPx()
                    val placeable = measurable.measure(Constraints.fixedWidth(w))
                    layout(0, 0) { placeable.place(0, 0) }
                }
                .graphicsLayer { alpha = 0.002f }
                .drawWithContent {
                    graphicsLayer.record { this@drawWithContent.drawContent() }
                    drawContent()
                },
        ) {
            DailyWirdShareCard(
                badgeLabel = badge,
                title = title,
                dateLine = dateLine,
                hexBandLabel = hexBand,
                attested = attested,
                sharerDisplayName = sharerName,
            )
        }
        LaunchedEffect(Unit) {
            withFrameMillis { }
            val bitmap = graphicsLayer.toImageBitmap()
            capturing = false
            shareBitmap(bitmap, shareMessage)
        }
    }

    return { capturing = true }
}

@Composable
fun rememberRajabWirdSharerDisplayName(): String? {
    val sessionStore: MohamedLoversSessionStore = koinInject()
    return sessionStore.shareableDisplayName()
}
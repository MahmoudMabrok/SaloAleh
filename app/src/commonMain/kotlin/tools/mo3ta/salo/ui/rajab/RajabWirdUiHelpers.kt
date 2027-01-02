package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import tools.mo3ta.salo.data.firebase.MohamedLoversFirebaseApi
import tools.mo3ta.salo.data.referral.ReferralStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.rajab.rajabPublicParticipantCode
import tools.mo3ta.salo.domain.ReferralLink
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.formatRajabWirdDateLine
import tools.mo3ta.salo.domain.rajab.hijriWeekdayLabelArabic
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_share_app_label
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_adhkar_evening
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_adhkar_morning
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_albaqara
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_khatma
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_salawat
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_sadaqah
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_silat_rahim
import tools.mo3ta.salo.generated.resources.rajab_wird_badge_qiyam
import tools.mo3ta.salo.generated.resources.rajab_wird_hexband_khatma
import tools.mo3ta.salo.generated.resources.rajab_wird_hexband_today
import tools.mo3ta.salo.generated.resources.rajab_wird_share_text
import tools.mo3ta.salo.generated.resources.rajab_wird_share_text_named
import tools.mo3ta.salo.generated.resources.rajab_wird_title_adhkar_evening
import tools.mo3ta.salo.generated.resources.rajab_wird_title_adhkar_morning
import tools.mo3ta.salo.generated.resources.rajab_wird_title_albaqara
import tools.mo3ta.salo.generated.resources.rajab_wird_title_khatma
import tools.mo3ta.salo.generated.resources.rajab_wird_title_salawat
import tools.mo3ta.salo.generated.resources.rajab_wird_title_sadaqah
import tools.mo3ta.salo.generated.resources.rajab_wird_title_silat_rahim
import tools.mo3ta.salo.domain.rajab.RajabPrepMonthStatsSnapshot
import tools.mo3ta.salo.domain.rajab.formatRajabMonthCertificateTitle
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_share_text
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_wird_name
import tools.mo3ta.salo.generated.resources.rajab_wird_title_qiyam
import tools.mo3ta.salo.ui.components.DailyWirdShareCard
import tools.mo3ta.salo.ui.shareBitmap

/** On-screen certificate card width (matches [RajabMonthCertificateCard]). */
internal val RajabMonthCertificateCardWidth = 400.dp

/** Inset around the card so shadow/border are not clipped in share bitmaps. */
internal val RajabMonthCertificateShareBitmapPadding = 8.dp

/** Total exported share bitmap width (card + symmetric padding). */
internal val RajabMonthCertificateShareBitmapWidth =
    RajabMonthCertificateCardWidth + RajabMonthCertificateShareBitmapPadding * 2

@Composable
fun rajabWirdCertificateLabel(wirdId: RajabWirdId): String =
    stringResource(Res.string.rajab_month_certificate_wird_name, rajabWirdBadgeLabel(wirdId))

@Composable
fun rajabWirdBadgeLabel(wirdId: RajabWirdId): String = when (wirdId) {
    RajabWirdId.KhatmaWird -> stringResource(Res.string.rajab_wird_badge_khatma)
    RajabWirdId.AlBaqara -> stringResource(Res.string.rajab_wird_badge_albaqara)
    RajabWirdId.Salawat1000 -> stringResource(Res.string.rajab_wird_badge_salawat)
    RajabWirdId.AdhkarMorning -> stringResource(Res.string.rajab_wird_badge_adhkar_morning)
    RajabWirdId.AdhkarEvening -> stringResource(Res.string.rajab_wird_badge_adhkar_evening)
    RajabWirdId.Sadaqah -> stringResource(Res.string.rajab_wird_badge_sadaqah)
    RajabWirdId.SilatRahim -> stringResource(Res.string.rajab_wird_badge_silat_rahim)
    RajabWirdId.QiyamLayl -> stringResource(Res.string.rajab_wird_badge_qiyam)
}

@Composable
fun rajabWirdHexBandLabel(wirdId: RajabWirdId): String = when (wirdId) {
    RajabWirdId.KhatmaWird -> stringResource(Res.string.rajab_wird_hexband_khatma)
    RajabWirdId.AlBaqara,
    RajabWirdId.Salawat1000,
    RajabWirdId.AdhkarMorning,
    RajabWirdId.AdhkarEvening,
    RajabWirdId.Sadaqah,
    RajabWirdId.SilatRahim,
    RajabWirdId.QiyamLayl,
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
        RajabWirdId.Sadaqah -> stringResource(Res.string.rajab_wird_title_sadaqah, weekdayDate)
        RajabWirdId.SilatRahim -> stringResource(Res.string.rajab_wird_title_silat_rahim, weekdayDate)
        RajabWirdId.QiyamLayl -> stringResource(Res.string.rajab_wird_title_qiyam, weekdayDate)
    }
}

@Composable
fun rajabWirdShareMessage(badge: String, link: String, sharerName: String?): String {
    val appLabel = stringResource(Res.string.rajab_share_app_label)
    if (sharerName.isNullOrBlank()) {
        return stringResource(Res.string.rajab_wird_share_text, badge, appLabel, link)
    }
    val embedded = embedDisplayNameForShare(sharerName)
    return stringResource(Res.string.rajab_wird_share_text_named, embedded, badge, appLabel, link)
}

@Composable
fun rememberRajabWirdShareAction(
    wirdId: RajabWirdId,
    today: LocalDate,
    attested: Boolean,
): () -> Unit {
    val sessionStore: MohamedLoversSessionStore = koinInject()
    val referralStore: ReferralStore = koinInject()
    val firebaseApi: MohamedLoversFirebaseApi = koinInject()
    val scope = rememberCoroutineScope()
    val sharerName = rajabSharerDisplayName(sessionStore, wirdId)
    val referralCode = remember { referralStore.getOrCreateReferralCode(sessionStore.getOrCreateUid()) }
    // Register on open (like ReferralScreen) so the code resolves long before
    // any recipient installs; the tap below retries if this write failed.
    LaunchedEffect(referralCode) {
        firebaseApi.writeReferralCode(sessionStore.getOrCreateUid(), referralCode)
    }

    val badge = rajabWirdBadgeLabel(wirdId)
    val title = rajabWirdTitle(wirdId, today)
    val dateLine = formatRajabWirdDateLine(today)
    val hexBand = rajabWirdHexBandLabel(wirdId)
    val shareMessage = rajabWirdShareMessage(badge, ReferralLink.webUrl(referralCode), sharerName)

    var capturing by remember { mutableStateOf(false) }
    val graphicsLayer = rememberGraphicsLayer()

    if (capturing) {
        Box(
            modifier = Modifier.rajabOffscreenShareBitmapCapture(graphicsLayer),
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

    return {
        // Register the code server-side so an install from this link resolves to the sharer.
        scope.launch { firebaseApi.writeReferralCode(sessionStore.getOrCreateUid(), referralCode) }
        capturing = true
    }
}

@Composable
fun rememberRajabMonthCertificateSharerDisplayName(): String? {
    val sessionStore: MohamedLoversSessionStore = koinInject()
    return sessionStore.shareableDisplayName()
}

@Composable
fun rememberRajabWirdSharerDisplayName(wirdId: RajabWirdId): String? {
    val sessionStore: MohamedLoversSessionStore = koinInject()
    return rajabSharerDisplayName(sessionStore, wirdId)
}

private fun rajabSharerDisplayName(sessionStore: MohamedLoversSessionStore, wirdId: RajabWirdId): String? =
    when (wirdId) {
        RajabWirdId.Sadaqah -> rajabPublicParticipantCode(sessionStore.getOrCreateUid())
        else -> sessionStore.shareableDisplayName()
    }

@Composable
fun rememberRajabMonthCertificateShareAction(
    snapshot: RajabPrepMonthStatsSnapshot,
    sharerDisplayName: String?,
): (showSadaqaTotal: Boolean) -> Unit {
    val referralStore: ReferralStore = koinInject()
    val sessionStore: MohamedLoversSessionStore = koinInject()
    val firebaseApi: MohamedLoversFirebaseApi = koinInject()
    val scope = rememberCoroutineScope()
    val referralCode = remember { referralStore.getOrCreateReferralCode(sessionStore.getOrCreateUid()) }
    LaunchedEffect(referralCode) {
        firebaseApi.writeReferralCode(sessionStore.getOrCreateUid(), referralCode)
    }
    val monthTitle = formatRajabMonthCertificateTitle(snapshot.hijriYear, snapshot.hijriMonth)
    val appLabel = stringResource(Res.string.rajab_share_app_label)
    val shareMessage = stringResource(
        Res.string.rajab_month_certificate_share_text,
        monthTitle,
        appLabel,
        ReferralLink.webUrl(referralCode),
    )
    var capturing by remember { mutableStateOf(false) }
    var captureShowSadaqaTotal by remember { mutableStateOf(false) }
    val graphicsLayer = rememberGraphicsLayer()
    if (capturing) {
        Box {
            RajabMonthCertificateShareCaptureSurface(
                snapshot = snapshot,
                sharerDisplayName = sharerDisplayName,
                showSadaqaTotal = captureShowSadaqaTotal,
                graphicsLayer = graphicsLayer,
            )
        }
        LaunchedEffect(Unit) {
            withFrameMillis { }
            withFrameMillis { }
            val bitmap = graphicsLayer.toImageBitmap()
            capturing = false
            shareBitmap(bitmap, shareMessage)
        }
    }
    return { showSadaqaTotal ->
        scope.launch { firebaseApi.writeReferralCode(sessionStore.getOrCreateUid(), referralCode) }
        captureShowSadaqaTotal = showSadaqaTotal
        capturing = true
    }
}

/**
 * Sizes the graphics layer to the card’s full height so share bitmaps are not clipped when the
 * certificate lists every wird row (eight entries plus summary and footer).
 */
@Composable
fun RajabMonthCertificateShareCaptureSurface(
    snapshot: RajabPrepMonthStatsSnapshot,
    sharerDisplayName: String?,
    showSadaqaTotal: Boolean,
    graphicsLayer: GraphicsLayer,
    visibleForScreenshot: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val backdrop = RajabUiTheme.pageBackground()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val shareModifier =
            modifier
                .testTag(RajabMonthCertificateCardTags.SHARE_CAPTURE_ROOT)
                .wrapContentHeight(unbounded = true)
                .let { base ->
                    if (visibleForScreenshot) {
                        base
                    } else {
                        base.rajabShareBitmapGraphicsCapture(
                            graphicsLayer = graphicsLayer,
                            alpha = 0.002f,
                        )
                    }
                }
        Surface(
            modifier = shareModifier,
            color = backdrop,
        ) {
            Box(Modifier.padding(RajabMonthCertificateShareBitmapPadding)) {
                RajabMonthCertificateCard(
                    snapshot = snapshot,
                    sharerDisplayName = sharerDisplayName,
                    showSadaqaTotal = showSadaqaTotal,
                    forShareBitmap = true,
                    modifier = Modifier.width(RajabMonthCertificateCardWidth),
                )
            }
        }
    }
}

internal fun Modifier.rajabShareBitmapGraphicsCapture(
    graphicsLayer: GraphicsLayer,
    alpha: Float,
): Modifier = this
    .graphicsLayer {
        this.alpha = alpha
        clip = false
    }
    .drawWithContent {
        graphicsLayer.record { this@drawWithContent.drawContent() }
        drawContent()
    }

internal fun Modifier.rajabOffscreenShareBitmapCapture(
    graphicsLayer: GraphicsLayer,
    alpha: Float = 0.002f,
    widthDp: androidx.compose.ui.unit.Dp = 400.dp,
): Modifier = this
    .layout { measurable, constraints ->
        val widthPx = widthDp.roundToPx()
        val placeable = measurable.measure(
            Constraints(
                minWidth = widthPx,
                maxWidth = widthPx,
                minHeight = 0,
                maxHeight = Constraints.Infinity,
            ),
        )
        layout(widthPx, placeable.height) {
            placeable.place(0, 0)
        }
    }
    .graphicsLayer {
        this.alpha = alpha
        clip = false
    }
    .drawWithContent {
        graphicsLayer.record { this@drawWithContent.drawContent() }
        drawContent()
    }

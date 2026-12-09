package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import kotlin.math.roundToInt
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlinx.coroutines.delay
import tools.mo3ta.salo.data.billing.FeatureFlags
import tools.mo3ta.salo.data.league.LeagueSeedRepository
import tools.mo3ta.salo.ui.league.LeagueSummaryCard
import tools.mo3ta.salo.ui.formatScoreArabicIndic
import tools.mo3ta.salo.ui.shareBitmap
import tools.mo3ta.salo.ui.toArabicIndicDigits
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.mohamed_lovers_competition_title
import tools.mo3ta.salo.generated.resources.mohamed_lovers_countdown_day
import tools.mo3ta.salo.generated.resources.mohamed_lovers_countdown_hour
import tools.mo3ta.salo.generated.resources.mohamed_lovers_countdown_minute
import tools.mo3ta.salo.generated.resources.mohamed_lovers_countdown_second
import tools.mo3ta.salo.generated.resources.mohamed_lovers_dedication_line1
import tools.mo3ta.salo.generated.resources.mohamed_lovers_dedication_line2
import tools.mo3ta.salo.generated.resources.mohamed_lovers_info_sheet_title
import tools.mo3ta.salo.generated.resources.mohamed_lovers_ornament_divider
import tools.mo3ta.salo.generated.resources.mohamed_lovers_rank_number
import tools.mo3ta.salo.generated.resources.mohamed_lovers_all_time_total_label
import tools.mo3ta.salo.generated.resources.mohamed_lovers_self_all_time_label
import tools.mo3ta.salo.generated.resources.mohamed_lovers_leaderboard_daily
import tools.mo3ta.salo.generated.resources.mohamed_lovers_leaderboard_empty
import tools.mo3ta.salo.generated.resources.mohamed_lovers_round_score_hidden
import tools.mo3ta.salo.generated.resources.mohamed_lovers_round_score_mask_banner
import tools.mo3ta.salo.generated.resources.mohamed_lovers_new_round_leaderboard_empty
import tools.mo3ta.salo.generated.resources.mohamed_lovers_leaderboard_refresh_note
import tools.mo3ta.salo.generated.resources.mohamed_lovers_leaderboard_title
import tools.mo3ta.salo.generated.resources.mohamed_lovers_leaderboard_weekly
import tools.mo3ta.salo.generated.resources.mohamed_lovers_round_player_count_label
import tools.mo3ta.salo.generated.resources.mohamed_lovers_round_total_label
import tools.mo3ta.salo.generated.resources.mohamed_lovers_round_end_label
import tools.mo3ta.salo.generated.resources.mohamed_lovers_rank_pending_top
import tools.mo3ta.salo.generated.resources.mohamed_lovers_winner_placeholder
import tools.mo3ta.salo.generated.resources.mohamed_lovers_winner_title
import tools.mo3ta.salo.generated.resources.mohamed_lovers_share_rank
import tools.mo3ta.salo.generated.resources.info_sheet_notif_disabled
import tools.mo3ta.salo.generated.resources.leaderboard_join_supporters
import tools.mo3ta.salo.generated.resources.leaderboard_live_button
import tools.mo3ta.salo.generated.resources.leaderboard_score_label
import tools.mo3ta.salo.generated.resources.notif_rationale_title
import tools.mo3ta.salo.generated.resources.notif_rationale_description
import tools.mo3ta.salo.generated.resources.notif_rationale_open_settings
import tools.mo3ta.salo.generated.resources.notif_rationale_later
import tools.mo3ta.salo.presentation.MohamedLoversLeaderboardEntry
import tools.mo3ta.salo.presentation.MohamedLoversUiState
import tools.mo3ta.salo.ui.areNotificationsEnabled
import tools.mo3ta.salo.ui.openNotificationSettings
import tools.mo3ta.salo.ui.settings.PremiumPromoDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MohamedLoversInfoSheet(
    isOpen: Boolean,
    state: MohamedLoversUiState,
    onDismiss: () -> Unit,
    onCopyWinnerCode: (String) -> Unit,
    onToggleLeaderboardType: (Boolean) -> Unit,
    isPremium: Boolean = false,
    hasLiveAccess: Boolean = false,
    onFetchLiveLeaderboard: () -> Unit = {},
    onOpenPaywall: () -> Unit = {},
    onUserClick: (uid: String, displayTag: String) -> Unit = { _, _ -> },
    onBadgeClick: (String) -> Unit = {},
    onStreakClick: (Int, Boolean) -> Unit = { _, _ -> },
    onMedalClick: () -> Unit = {},
    onOpenLeague: () -> Unit = {},
    leaguesEnabled: Boolean = false,
) {
    if (!isOpen) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    var showSupporterInfo by remember { mutableStateOf(false) }
    var notificationsEnabled by remember(isOpen) { mutableStateOf(areNotificationsEnabled()) }
    var showNotifBenefits by remember { mutableStateOf(false) }

    if (showSupporterInfo) {
        PremiumPromoDialog(
            onOpen = {
                showSupporterInfo = false
                onDismiss()
                onOpenPaywall()
            },
            onDismiss = { showSupporterInfo = false },
        )
    }

    if (showNotifBenefits) {
        NotificationBenefitsDialog(
            onEnable = {
                showNotifBenefits = false
                openNotificationSettings()
                notificationsEnabled = areNotificationsEnabled()
            },
            onDismiss = { showNotifBenefits = false },
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MohamedLoversPalette.SkyTop,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MohamedLoversInfoSheetHeader()
            if (!notificationsEnabled) {
                NotificationWarningRow(onClick = { showNotifBenefits = true })
            }
            CompetitionCard(
                roundEndLabel = state.roundEndLabel,
                roundPlayerCount = state.roundPlayerCount,
                roundEndInstant = state.roundEndInstant,
            )
            if (leaguesEnabled) {
                LeagueSummaryCard(
                    standing = LeagueSeedRepository.sampleStanding(),
                    onOpenDetail = onOpenLeague,
                )
            }
            TotalsCard(
                roundTotal = state.roundTotal,
                allTimeTotal = state.allTimeTotal,
                selfAllTimeTotal = state.selfAllTimeTotal,
            )
            ShareButton(state = state)
            LeaderboardCard(
                topPlayers = state.topPlayers,
                selfEntry = state.selfEntry,
                selfInTop = state.selfInTop,
                showNewRoundEmpty = state.showNewRoundLeaderboardEmpty,
                isDaily = state.isUsingDailyLeaderboard,
                isSwitching = state.isSwitchingLeaderboardMode,
                roundScoreMaskActive = state.roundScoreMaskActive,
                onToggleLeaderboardType = onToggleLeaderboardType,
                isPremium = isPremium,
                isLoadingLive = state.isLoadingLiveLeaderboard,
                hasLiveAccess = hasLiveAccess,
                onFetchLive = onFetchLiveLeaderboard,
                onSupporterClick = { showSupporterInfo = true },
                onOpenPaywall = {
                    onDismiss()
                    onOpenPaywall()
                },
                onUserClick = onUserClick,
                onBadgeClick = onBadgeClick,
                onStreakClick = onStreakClick,
                onMedalClick = onMedalClick,
            )
            if (state.isWinner) {
                WinnerCard(winnerCode = state.winnerCode, onCopyWinnerCode = onCopyWinnerCode)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Drag handle, dedication banner, and sheet title. Shared with the banner snapshot test. */
@Composable
internal fun MohamedLoversInfoSheetHeader() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MohamedLoversPalette.GoldGlow.copy(alpha = 0.25f)),
            )
        }
        Spacer(Modifier.height(8.dp))
        DedicationBanner()
        Spacer(Modifier.height(11.dp))
        Text(
            text = stringResource(Res.string.mohamed_lovers_info_sheet_title),
            style = TextStyle(
                fontFamily = MohamedLoversFonts.display,
                fontSize = 18.sp,
                fontWeight = FontWeight.W500,
            ),
            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.95f),
        )
    }
}

@Composable
private fun DedicationBanner() {
    SheetCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            DedicationFirstLine(stringResource(Res.string.mohamed_lovers_dedication_line1))
            Text(
                text = stringResource(Res.string.mohamed_lovers_dedication_line2),
                modifier = Modifier.fillMaxWidth(),
                style = dedicationTextStyle(),
                color = dedicationTextColor,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun DedicationFirstLine(text: String) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val crescentWidth = 12.dp
        val gap = 6.dp
        val textMax = (maxWidth - (crescentWidth + gap) * 2).coerceAtLeast(0.dp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            GoldCrescent(opensTowardStart = false)
            Spacer(Modifier.width(gap))
            Text(
                text = text,
                modifier = Modifier.widthIn(max = textMax),
                style = dedicationTextStyle(),
                color = dedicationTextColor,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.width(gap))
            GoldCrescent(opensTowardStart = true)
        }
    }
}

/**
 * Small gold crescent. [opensTowardStart] points the opening at the text so the
 * pair bookends the line in both layout directions. Canvas coordinates stay
 * screen-relative, so the opening is flipped for RTL.
 */
@Composable
private fun GoldCrescent(opensTowardStart: Boolean) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val openToScreenRight = if (rtl) opensTowardStart else !opensTowardStart
    Canvas(modifier = Modifier.size(width = 12.dp, height = 16.dp)) {
        val radius = size.height * 0.40f
        val shift = radius * 0.36f
        val bodyX = if (openToScreenRight) size.width * 0.44f else size.width * 0.56f
        val cutX = if (openToScreenRight) bodyX + shift else bodyX - shift
        val centerY = size.height * 0.50f
        val body = Path().apply { addOval(circle(Offset(bodyX, centerY), radius)) }
        val cut = Path().apply { addOval(circle(Offset(cutX, centerY), radius * 0.90f)) }
        val crescent = Path().apply { op(body, cut, PathOperation.Difference) }
        drawPath(crescent, MohamedLoversPalette.GoldBase)
    }
}

private fun circle(center: Offset, radius: Float) = Rect(
    center.x - radius,
    center.y - radius,
    center.x + radius,
    center.y + radius,
)

private fun dedicationTextStyle() = TextStyle(
    fontFamily = MohamedLoversFonts.display,
    fontWeight = FontWeight.W500,
    fontSize = 14.sp,
    lineHeight = 22.sp,
    textAlign = TextAlign.Center,
)

private val dedicationTextColor
    get() = MohamedLoversPalette.GoldGlow.copy(alpha = 0.95f)

@Composable
private fun ShareButton(state: MohamedLoversUiState) {
    val selfEntry = state.selfEntry ?: state.topPlayers.firstOrNull { it.isCurrentUser }
    val graphicsLayer = rememberGraphicsLayer()
    var capturing by remember { mutableStateOf(false) }

    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    val dateLabel = "${now.dayOfMonth}/${now.monthNumber}/${now.year}"

    val shareData = ShareCardData(
        displayTag = selfEntry?.displayTag ?: "",
        rank = selfEntry?.rank ?: 0,
        userScore = selfEntry?.totalCount ?: 0,
        roundTotal = state.roundTotal,
        roundPlayerCount = state.roundPlayerCount,
        dateLabel = dateLabel,
    )

    // Render for one frame on tap, then capture.
    // layout(0,0)+place(0,0)+alpha(0.002f) ensures Compose draws (not optimized away) but stays invisible.
    if (capturing) {
        Box(
            modifier = Modifier
                .layout { measurable, _ ->
                    val w = 400.dp.roundToPx()
                    val h = 620.dp.roundToPx()
                    val placeable = measurable.measure(Constraints.fixed(w, h))
                    layout(0, 0) { placeable.place(0, 0) }
                }
                .graphicsLayer { alpha = 0.002f }
                .drawWithContent {
                    graphicsLayer.record { this@drawWithContent.drawContent() }
                    drawContent()
                }
        ) {
            ShareCard(data = shareData)
        }
        LaunchedEffect(Unit) {
            withFrameMillis { }
            val bitmap = graphicsLayer.toImageBitmap()
            capturing = false
            shareBitmap(bitmap)
        }
    }

    Button(
        onClick = { capturing = true },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = MohamedLoversPalette.GoldGlow,
            contentColor = MohamedLoversPalette.SkyTop,
        ),
    ) {
        Text(
            text = stringResource(Res.string.mohamed_lovers_share_rank),
            style = TextStyle(
                fontFamily = MohamedLoversFonts.display,
                fontSize = 15.sp,
                fontWeight = FontWeight.W500,
            ),
        )
    }
}

@Composable
private fun CompetitionCard(roundEndLabel: String, roundPlayerCount: Int, roundEndInstant: Instant?) {
    val dotAlpha by rememberInfiniteTransition().animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(animation = tween(1800), repeatMode = RepeatMode.Reverse),
    )
    SheetCard {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.mohamed_lovers_competition_title),
                style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 14.sp, fontWeight = FontWeight.W500),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.9f),
                modifier = Modifier.weight(1f),
            )
            if (roundPlayerCount > 0) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MohamedLoversPalette.GoldBase.copy(alpha = 0.1f))
                        .border(
                            width = 1.dp,
                            color = MohamedLoversPalette.GoldBase.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(20.dp),
                        )
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MohamedLoversPalette.GoldBase.copy(alpha = dotAlpha)),
                    )
                    Text(
                        text = stringResource(Res.string.mohamed_lovers_round_player_count_label, roundPlayerCount),
                        style = TextStyle(
                            fontFamily = MohamedLoversFonts.arabic,
                            fontWeight = FontWeight.W400,
                            fontSize = 12.sp,
                            letterSpacing = 0.5.sp,
                        ),
                        color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.75f),
                    )
                }
            }
        }
        if (roundEndInstant != null) {
            CountdownRow(roundEndInstant)
        }
        if (roundEndLabel.isNotBlank()) {
            Text(
                text = stringResource(Res.string.mohamed_lovers_round_end_label, roundEndLabel),
                style = bodyStyle().copy(fontSize = 12.sp),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f),
            )
        }
    }
}

@Composable
private fun CountdownRow(roundEnd: Instant) {
    var remainingSeconds by remember { mutableStateOf(0L) }

    LaunchedEffect(roundEnd) {
        while (true) {
            val diff = (roundEnd - Clock.System.now()).inWholeSeconds
            remainingSeconds = if (diff > 0) diff else 0
            delay(1000)
        }
    }

    val days = (remainingSeconds / 86400).toInt()
    val hours = ((remainingSeconds % 86400) / 3600).toInt()
    val minutes = ((remainingSeconds % 3600) / 60).toInt()
    val seconds = (remainingSeconds % 60).toInt()

    val weekSeconds = 7 * 24 * 3600L
    val elapsed = weekSeconds - remainingSeconds.coerceAtMost(weekSeconds)
    val progress = (elapsed.toFloat() / weekSeconds).coerceIn(0f, 1f)

    val animatedProgress = remember { Animatable(0f) }
    LaunchedEffect(progress) {
        animatedProgress.animateTo(progress, animationSpec = tween(600, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)))
    }

    val glowAlpha by rememberInfiniteTransition().animateFloat(
        initialValue = 0.4f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(animation = tween(2000), repeatMode = RepeatMode.Reverse),
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(MohamedLoversPalette.GoldBase.copy(alpha = 0.1f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.value)
                    .height(3.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(MohamedLoversPalette.GoldBase, MohamedLoversPalette.GoldHighlight),
                        ),
                    ),
            )
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Bottom,
            ) {
                CountdownUnit(days, stringResource(Res.string.mohamed_lovers_countdown_day))
                CountdownUnit(hours, stringResource(Res.string.mohamed_lovers_countdown_hour))
                CountdownUnit(minutes, stringResource(Res.string.mohamed_lovers_countdown_minute))
                CountdownUnit(seconds, stringResource(Res.string.mohamed_lovers_countdown_second), glowAlpha)
            }
        }
    }
}

@Composable
private fun CountdownUnit(value: Int, label: String, glowAlpha: Float = 0f) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            style = TextStyle(
                fontFamily = MohamedLoversFonts.display,
                fontSize = 26.sp,
                fontWeight = FontWeight.W700,
            ),
            color = MohamedLoversPalette.GoldHighlight,
            modifier = if (glowAlpha > 0f) {
                Modifier.graphicsLayer { alpha = 0.6f + glowAlpha * 0.4f }
            } else Modifier,
        )
        Text(
            text = label,
            style = TextStyle(
                fontFamily = MohamedLoversFonts.arabic,
                fontSize = 10.sp,
            ),
            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.45f),
        )
    }
}

@Composable
internal fun TotalsCard(roundTotal: Int, allTimeTotal: Long, selfAllTimeTotal: Long? = null) {
    val easeOutExpo = remember { CubicBezierEasing(0.16f, 1f, 0.3f, 1f) }
    val combinedTotal = allTimeTotal + roundTotal
    val animatedCombined = remember { Animatable(0f) }
    val animatedRound = remember { Animatable(0f) }
    LaunchedEffect(combinedTotal) {
        val delta = combinedTotal - animatedCombined.value.toLong()
        val duration = if (delta > 5) 2000 else 200
        animatedCombined.animateTo(combinedTotal.toFloat(), tween(duration, easing = easeOutExpo))
    }
    LaunchedEffect(roundTotal) {
        val delta = roundTotal - animatedRound.value.roundToInt()
        val duration = if (delta > 5) 2000 else 200
        animatedRound.animateTo(roundTotal.toFloat(), tween(duration, easing = easeOutExpo))
    }

    val infiniteTransition = rememberInfiniteTransition()
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(animation = tween(1600), repeatMode = RepeatMode.Reverse),
    )
    SheetCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = animatedCombined.value.toLong().formatCount(),
                style = TextStyle(
                    fontFamily = MohamedLoversFonts.display,
                    fontWeight = FontWeight.W600,
                    fontSize = 52.sp,
                    letterSpacing = (-0.5).sp,
                ),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = glowAlpha),
            )
            Text(
                text = stringResource(Res.string.mohamed_lovers_all_time_total_label),
                style = TextStyle(
                    fontFamily = MohamedLoversFonts.arabic,
                    fontWeight = FontWeight.W400,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                ),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.4f),
            )
            Spacer(Modifier.height(14.dp))
            // Ornament divider: line ◆ line
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(0.6f),
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, MohamedLoversPalette.GoldBase.copy(alpha = 0.5f))
                            )
                        )
                )
                Text(
                    text = stringResource(Res.string.mohamed_lovers_ornament_divider),
                    fontSize = 8.sp,
                    color = MohamedLoversPalette.GoldBase,
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(MohamedLoversPalette.GoldBase.copy(alpha = 0.5f), Color.Transparent)
                            )
                        )
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = animatedRound.value.roundToInt().toLong().formatCount(),
                style = TextStyle(
                    fontFamily = MohamedLoversFonts.display,
                    fontWeight = FontWeight.W400,
                    fontSize = 26.sp,
                    letterSpacing = 0.sp,
                ),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.65f),
            )
            Text(
                text = stringResource(Res.string.mohamed_lovers_round_total_label),
                style = TextStyle(
                    fontFamily = MohamedLoversFonts.arabic,
                    fontWeight = FontWeight.W400,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                ),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.35f),
            )
            if (selfAllTimeTotal != null) {
                Spacer(Modifier.height(14.dp))
                SelfAllTimeTotalRow(selfAllTimeTotal)
            }
        }
    }
}

@Composable
internal fun LeaderboardCard(
    topPlayers: List<MohamedLoversLeaderboardEntry>,
    selfEntry: MohamedLoversLeaderboardEntry?,
    selfInTop: Boolean,
    showNewRoundEmpty: Boolean = false,
    isDaily: Boolean,
    isSwitching: Boolean,
    roundScoreMaskActive: Boolean = false,
    onToggleLeaderboardType: (Boolean) -> Unit,
    isPremium: Boolean = false,
    isLoadingLive: Boolean = false,
    hasLiveAccess: Boolean = false,
    onFetchLive: () -> Unit = {},
    onSupporterClick: () -> Unit = {},
    onOpenPaywall: () -> Unit = {},
    onUserClick: (uid: String, displayTag: String) -> Unit = { _, _ -> },
    onBadgeClick: (String) -> Unit = {},
    onStreakClick: (Int, Boolean) -> Unit = { _, _ -> },
    onMedalClick: () -> Unit = {},
) {
    SheetCard {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.mohamed_lovers_leaderboard_title),
                style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 14.sp, fontWeight = FontWeight.W500),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.95f),
            )
            Spacer(Modifier.weight(1f))
            if (hasLiveAccess) {
                Text(
                    text = stringResource(Res.string.leaderboard_live_button),
                    style = bodyStyle().copy(fontSize = 11.sp, fontWeight = FontWeight.W600),
                    color = if (isLoadingLive) MohamedLoversPalette.GoldGlow.copy(alpha = 0.4f) else MohamedLoversPalette.GoldGlow,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MohamedLoversPalette.GoldGlow.copy(alpha = 0.12f))
                        .clickable(enabled = !isLoadingLive) { onFetchLive() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            } else {
                Text(
                    text = stringResource(Res.string.mohamed_lovers_leaderboard_refresh_note),
                    style = bodyStyle().copy(fontSize = 11.sp),
                    color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.45f),
                )
            }
        }
        LeaderboardTypeToggle(isDaily = isDaily, onToggle = onToggleLeaderboardType)
        if (roundScoreMaskActive) {
            RoundScoreMaskBanner()
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (isSwitching) 0.5f else 1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (topPlayers.isEmpty()) {
                    if (selfEntry == null || showNewRoundEmpty) {
                        Text(
                            text = stringResource(
                                if (showNewRoundEmpty) {
                                    Res.string.mohamed_lovers_new_round_leaderboard_empty
                                } else {
                                    Res.string.mohamed_lovers_leaderboard_empty
                                },
                            ),
                            style = bodyStyle(),
                            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.65f),
                            modifier = Modifier.testTag("leaderboard_new_round_empty"),
                        )
                    }
                    if (selfEntry != null && !selfInTop) {
                        val isFriday = remember {
                            Clock.System.now()
                                .toLocalDateTime(TimeZone.of("Africa/Cairo"))
                                .dayOfWeek == kotlinx.datetime.DayOfWeek.FRIDAY
                        }
                        LeaderboardRow(
                            entry = selfEntry,
                            isPremium = isPremium,
                            isFriday = isFriday,
                            roundScoreMaskActive = roundScoreMaskActive,
                            onSupporterClick = onSupporterClick,
                            onUserClick = onUserClick,
                            onBadgeClick = onBadgeClick,
                            onStreakClick = onStreakClick,
                            onMedalClick = onMedalClick,
                        )
                        if (!showNewRoundEmpty) {
                            Text(
                                text = stringResource(Res.string.mohamed_lovers_rank_pending_top),
                                style = bodyStyle().copy(fontSize = 11.sp),
                                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f),
                            )
                        }
                    }
                } else {
                    val isFriday = remember {
                        Clock.System.now()
                            .toLocalDateTime(TimeZone.of("Africa/Cairo"))
                            .dayOfWeek == kotlinx.datetime.DayOfWeek.FRIDAY
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        topPlayers.forEach { entry ->
                            LeaderboardRow(
                                entry = entry,
                                isPremium = isPremium,
                                isFriday = isFriday,
                                roundScoreMaskActive = roundScoreMaskActive,
                                onSupporterClick = onSupporterClick,
                                onUserClick = onUserClick,
                                onBadgeClick = onBadgeClick,
                                onStreakClick = onStreakClick,
                                onMedalClick = onMedalClick,
                            )
                        }
                    }
                    if (selfEntry != null && !selfInTop) {
                        LeaderboardRow(
                            entry = selfEntry,
                            isPremium = isPremium,
                            isFriday = isFriday,
                            roundScoreMaskActive = roundScoreMaskActive,
                            onSupporterClick = onSupporterClick,
                            onUserClick = onUserClick,
                            onBadgeClick = onBadgeClick,
                            onStreakClick = onStreakClick,
                            onMedalClick = onMedalClick,
                        )
                        Text(
                            text = stringResource(Res.string.mohamed_lovers_rank_pending_top),
                            style = bodyStyle().copy(fontSize = 11.sp),
                            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.5f),
                        )
                    }
                }
            }
            if (isSwitching) {
                // Anchored to the top of the list, not its centre: a full board is taller
                // than the sheet, which would push a centred spinner below the fold.
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                        .size(22.dp),
                    color = MohamedLoversPalette.GoldGlow,
                    strokeWidth = 2.dp,
                )
            }
        }
        if (!isPremium) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MohamedLoversPalette.GoldHighlight.copy(alpha = 0.12f))
                    .border(1.dp, MohamedLoversPalette.GoldHighlight.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .clickable { onOpenPaywall() }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.leaderboard_join_supporters),
                    style = bodyStyle().copy(fontWeight = FontWeight.W600),
                    color = MohamedLoversPalette.GoldHighlight,
                )
            }
        }
    }
}

@Composable
private fun RoundScoreMaskBanner() {
    Text(
        text = stringResource(Res.string.mohamed_lovers_round_score_mask_banner),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MohamedLoversPalette.GoldHighlight.copy(alpha = 0.1f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        style = bodyStyle().copy(fontSize = 11.sp, fontWeight = FontWeight.W600),
        color = MohamedLoversPalette.GoldHighlight,
    )
}

@Composable
private fun LeaderboardRow(
    entry: MohamedLoversLeaderboardEntry,
    isPremium: Boolean = false,
    isFriday: Boolean = false,
    roundScoreMaskActive: Boolean = false,
    onSupporterClick: () -> Unit = {},
    onUserClick: (uid: String, displayTag: String) -> Unit = { _, _ -> },
    onBadgeClick: (String) -> Unit = {},
    onStreakClick: (Int, Boolean) -> Unit = { _, _ -> },
    onMedalClick: () -> Unit = {},
) {
    val rankColor = when (entry.rank) {
        1 -> MohamedLoversPalette.GoldHighlight
        2 -> MohamedLoversPalette.RankSilver
        3 -> MohamedLoversPalette.RankBronze
        else -> MohamedLoversPalette.GoldGlow.copy(alpha = 0.45f)
    }
    val isMe = entry.isCurrentUser
    val scoreLabel = stringResource(Res.string.leaderboard_score_label)
    val tagParts = entry.displayTag.split(" • ", limit = 2)
    val countryCode = if (tagParts.size == 2) tagParts[0] else entry.displayTag.take(2)
    val shortName = if (tagParts.size == 2) tagParts[1] else entry.displayTag

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .supporterRowHighlight(
                shape = RoundedCornerShape(12.dp),
                isSupporter = entry.isSupporter,
                isCurrentUser = isMe,
                currentUserFill = MohamedLoversPalette.GoldBase.copy(alpha = 0.12f),
                currentUserBorder = MohamedLoversPalette.GoldBase.copy(alpha = 0.4f),
                surface = SupporterRowSurface.Dark,
            )
            .clickable(enabled = entry.uid.isNotBlank()) { onUserClick(entry.uid, entry.displayTag) }
            // Tight start (the right edge in RTL) so the name gets the room, not the rank gutter.
            .padding(start = 4.dp, end = 10.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Rank column: just wide enough for two digits; grows for a far-down self rank.
        Column(
            modifier = Modifier.widthIn(min = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (entry.rank > 0) {
                Text(
                    text = entry.rank.toArabicIndicDigits(),
                    style = TextStyle(
                        fontFamily = MohamedLoversFonts.display,
                        fontSize = if (entry.rank <= 3) 18.sp else 16.sp,
                        fontWeight = FontWeight.W700,
                    ),
                    color = if (isMe) MohamedLoversPalette.GoldHighlight else rankColor,
                )
            }
            RankChangeIndicator(entry.rankChange)
        }

        // Avatar + name column
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Box(contentAlignment = Alignment.TopCenter) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MohamedLoversPalette.GoldBase.copy(alpha = 0.15f))
                        .border(
                            1.5.dp,
                            if (entry.rank == 1) MohamedLoversPalette.GoldHighlight
                            else if (isMe) MohamedLoversPalette.GoldBase.copy(alpha = 0.5f)
                            else Color.Transparent,
                            RoundedCornerShape(50),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = countryCodeToFlag(countryCode),
                        fontSize = 18.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                // Top line: name + supporter tag + daily badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = shortName,
                        style = bodyStyle().copy(
                            fontWeight = if (isMe) FontWeight.W700 else FontWeight.W500,
                            fontSize = 13.sp,
                        ),
                        color = if (isMe) MohamedLoversPalette.GoldHighlight else MohamedLoversPalette.GoldGlow.copy(alpha = 0.92f),
                    )
                    if (entry.isSupporter) {
                        SupporterBadgeLabel(
                            highlightColor = MohamedLoversPalette.GoldHighlight,
                            onClick = onSupporterClick,
                        )
                    }
                    if (entry.dailyBadge != null) {
                        DailyBadgeIcon(
                            badgeKey = entry.dailyBadge,
                            size = 16.dp,
                            modifier = Modifier.clickable { onBadgeClick(entry.dailyBadge) },
                        )
                    }
                    if (entry.osmaBadgeEmoji != null) {
                        Text(text = entry.osmaBadgeEmoji, fontSize = 14.sp)
                    }
                }

                // Bottom line: round streak + hero (medal) badges
                val streak = entry.roundStreak ?: 0
                val gold = entry.goldMedals ?: 0
                val silver = entry.silverMedals ?: 0
                val bronze = entry.bronzeMedals ?: 0
                if (streak > 0 || gold > 0 || silver > 0 || bronze > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        if (streak > 0) {
                            Text(
                                text = "🔥$streak",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.W700,
                                color = MohamedLoversPalette.GoldHighlight,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MohamedLoversPalette.GoldHighlight.copy(alpha = 0.15f))
                                    .clickable { onStreakClick(streak, entry.isCurrentUser) }
                                    .padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                        if (gold > 0) MedalPill(emoji = "🥇", count = gold, color = MohamedLoversPalette.GoldHighlight, onClick = onMedalClick)
                        if (silver > 0) MedalPill(emoji = "🥈", count = silver, color = MohamedLoversPalette.RankSilver, onClick = onMedalClick)
                        if (bronze > 0) MedalPill(emoji = "🥉", count = bronze, color = MohamedLoversPalette.RankBronze, onClick = onMedalClick)
                    }
                }
            }
        }

        // Score column
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            when {
                !isMe && roundScoreMaskActive -> HiddenScoreDots()
                FeatureFlags.SCORE_MASKING_ENABLED && entry.scoreMasked && !isMe -> {
                    MaskedScore(entry.totalCount)
                }
                isMe || !FeatureFlags.SCORE_MASKING_ENABLED || !isFriday || isPremium -> {
                    Text(
                        text = formatScoreArabicIndic(entry.totalCount),
                        style = TextStyle(
                            fontFamily = MohamedLoversFonts.display,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.W700,
                        ),
                        color = if (isMe) MohamedLoversPalette.GoldHighlight else MohamedLoversPalette.GoldGlow.copy(alpha = 0.85f),
                    )
                    Text(
                        text = scoreLabel,
                        fontSize = 9.sp,
                        color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.4f),
                    )
                }
                else -> MaskedScore(entry.totalCount)
            }
        }
    }
}

@Composable
private fun MedalPill(emoji: String, count: Int, color: Color, onClick: () -> Unit) {
    Text(
        text = "$emoji$count",
        fontSize = 10.sp,
        fontWeight = FontWeight.W700,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.15f))
            .clickable { onClick() }
            .padding(horizontal = 5.dp, vertical = 2.dp),
    )
}

@Composable
private fun HiddenScoreDots() {
    Text(
        text = stringResource(Res.string.mohamed_lovers_round_score_hidden),
        style = TextStyle(
            fontFamily = MohamedLoversFonts.display,
            fontSize = 15.sp,
            fontWeight = FontWeight.W700,
            letterSpacing = 2.sp,
        ),
        color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f),
    )
}

@Composable
private fun MaskedScore(score: Int) {
    val str = score.toString()
    val keep = if (str.length >= 5) 2 else 1
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = str.take(keep),
                style = bodyStyle(),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.7f),
            )
            Text(
                text = str.drop(keep),
                modifier = Modifier.blur(6.dp),
                style = bodyStyle(),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.5f),
            )
        }
    }
}

@Composable
private fun RankChangeIndicator(rankChange: String) {
    val (symbol, color) = when (rankChange) {
        "up" -> "▲" to Color(0xFF5FA882)
        "down" -> "▼" to Color(0xFFC47A6B)
        "new" -> "★" to Color(0xFF42A5F5)
        else -> return
    }
    Text(
        text = symbol,
        fontSize = 9.sp,
        fontWeight = FontWeight.W700,
        color = color,
    )
}

@Composable
private fun LeaderboardTypeToggle(isDaily: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(MohamedLoversPalette.GoldGlow.copy(alpha = 0.06f))
            .border(1.dp, MohamedLoversPalette.GoldBase.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LeaderboardTypeOption(
            label = stringResource(Res.string.mohamed_lovers_leaderboard_weekly),
            selected = !isDaily,
            selectedColor = MohamedLoversPalette.GoldGlow,
            onClick = { if (isDaily) onToggle(false) },
            modifier = Modifier.weight(1f),
        )
        LeaderboardTypeOption(
            label = stringResource(Res.string.mohamed_lovers_leaderboard_daily),
            selected = isDaily,
            selectedColor = Color(0xFF42A5F5),
            onClick = { if (!isDaily) onToggle(true) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun LeaderboardTypeOption(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = if (selected) selectedColor.copy(alpha = 0.18f) else Color.Transparent
    val textColor = if (selected) selectedColor.copy(alpha = 0.95f) else MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = bodyStyle().copy(fontSize = 11.sp, fontWeight = if (selected) FontWeight.W700 else FontWeight.W500),
            color = textColor,
        )
    }
}

@Composable
private fun WinnerCard(winnerCode: String, onCopyWinnerCode: (String) -> Unit) {
    SheetCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null, tint = MohamedLoversPalette.GoldHighlight)
            Spacer(Modifier.size(8.dp))
            Text(
                text = stringResource(Res.string.mohamed_lovers_winner_title),
                style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 14.sp, fontWeight = FontWeight.W500),
                color = MohamedLoversPalette.GoldGlow,
            )
        }
        Text(
            text = winnerCode.ifBlank { stringResource(Res.string.mohamed_lovers_winner_placeholder) },
            style = bodyStyle(),
            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.85f),
        )
        if (winnerCode.isNotBlank()) {
            IconButton(onClick = { onCopyWinnerCode(winnerCode) }) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, tint = MohamedLoversPalette.GoldBase)
            }
        }
    }
}

/** The player's own lifetime total, shown as a third tier of [TotalsCard]. */
@Composable
private fun SelfAllTimeTotalRow(total: Long) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MohamedLoversPalette.GoldBase.copy(alpha = 0.1f))
            .border(1.dp, MohamedLoversPalette.GoldBase.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(Res.string.mohamed_lovers_self_all_time_label),
            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontWeight = FontWeight.W500, fontSize = 12.sp),
            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.75f),
        )
        Text(
            text = total.formatCount(),
            style = TextStyle(fontFamily = MohamedLoversFonts.display, fontWeight = FontWeight.W700, fontSize = 22.sp),
            color = MohamedLoversPalette.GoldHighlight,
        )
    }
}

@Composable
private fun SheetCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MohamedLoversPalette.GoldGlow.copy(alpha = 0.04f))
            .border(width = 1.dp, color = MohamedLoversPalette.GoldBase.copy(alpha = 0.25f), shape = RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = content,
    )
}

@Composable
private fun NotificationWarningRow(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x33FF6B00))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("⚠️", fontSize = 18.sp)
        Text(
            text = stringResource(Res.string.info_sheet_notif_disabled),
            color = Color(0xFFFFAB40),
            fontSize = 13.sp,
            fontWeight = FontWeight.W500,
        )
    }
}

@Composable
private fun NotificationBenefitsDialog(
    onEnable: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MohamedLoversPalette.DeepBlue, RoundedCornerShape(20.dp))
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("🔔", fontSize = 48.sp)
            Text(
                text = stringResource(Res.string.notif_rationale_title),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.notif_rationale_description),
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onEnable,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MohamedLoversPalette.Gold),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    stringResource(Res.string.notif_rationale_open_settings),
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                )
            }
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(Res.string.notif_rationale_later),
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                )
            }
        }
    }
}

private fun Long.formatCount(): String {
    val s = toString()
    val result = StringBuilder()
    s.reversed().forEachIndexed { i, c -> if (i > 0 && i % 3 == 0) result.append(','); result.append(c) }
    return result.reverse().toString()
}

private fun countryCodeToFlag(code: String): String {
    if (code.length < 2) return "🌍"
    val base = 0x1F1E6 - 'A'.code
    return buildString {
        for (char in code.uppercase().take(2)) {
            val cp = base + char.code
            val high = ((cp - 0x10000) ushr 10) + 0xD800
            val low = ((cp - 0x10000) and 0x3FF) + 0xDC00
            append(high.toChar())
            append(low.toChar())
        }
    }
}

private fun bodyStyle() = TextStyle(
    fontFamily = MohamedLoversFonts.body,
    fontWeight = FontWeight.W400,
    fontSize = 13.sp,
    lineHeight = 19.sp,
)

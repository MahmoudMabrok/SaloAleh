package tools.mo3ta.salo.ui.challenges

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.data.engagement.ChallengesLayoutMode
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.ChallengesHubOrderIds
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.challenge_albaqara_title
import tools.mo3ta.salo.generated.resources.challenge_baqiyat_title
import tools.mo3ta.salo.generated.resources.challenge_dhikr_title
import tools.mo3ta.salo.generated.resources.challenge_ghars_title
import tools.mo3ta.salo.generated.resources.challenge_hawqala_title
import tools.mo3ta.salo.generated.resources.challenge_istighfar_title
import tools.mo3ta.salo.generated.resources.challenge_kalimat_title
import tools.mo3ta.salo.generated.resources.challenge_zabad_title
import tools.mo3ta.salo.generated.resources.challenge_alf_hasana_title
import tools.mo3ta.salo.generated.resources.challenges_action_continue
import tools.mo3ta.salo.generated.resources.challenges_action_start
import tools.mo3ta.salo.generated.resources.challenges_albaqara_mushaf
import tools.mo3ta.salo.generated.resources.challenges_card_albaqara_unread
import tools.mo3ta.salo.generated.resources.challenges_card_community_lifetime
import tools.mo3ta.salo.generated.resources.challenges_card_community_today
import tools.mo3ta.salo.generated.resources.challenges_card_done_status
import tools.mo3ta.salo.generated.resources.challenges_community_placeholder
import tools.mo3ta.salo.generated.resources.challenges_grid_community_today_label
import tools.mo3ta.salo.generated.resources.challenges_grid_community_lifetime_label
import tools.mo3ta.salo.generated.resources.challenges_card_fraction
import tools.mo3ta.salo.generated.resources.challenges_card_goal_target
import tools.mo3ta.salo.generated.resources.challenges_card_goal_times
import tools.mo3ta.salo.generated.resources.challenges_card_not_started
import tools.mo3ta.salo.generated.resources.challenges_card_progress_em
import tools.mo3ta.salo.generated.resources.challenges_card_remaining_short
import tools.mo3ta.salo.generated.resources.challenges_grid_done_today
import tools.mo3ta.salo.generated.resources.challenges_grid_not_started
import tools.mo3ta.salo.generated.resources.challenges_longest_streak_compact
import tools.mo3ta.salo.generated.resources.challenges_longest_streak_heading
import tools.mo3ta.salo.generated.resources.challenges_longest_streak_sub
import tools.mo3ta.salo.generated.resources.challenges_quran_edit_wird
import tools.mo3ta.salo.generated.resources.challenges_quran_khatma_bar_detail
import tools.mo3ta.salo.generated.resources.challenges_quran_khatma_bar_label
import tools.mo3ta.salo.generated.resources.challenges_quran_khatma_percent
import tools.mo3ta.salo.generated.resources.challenges_quran_khatma_subtitle
import tools.mo3ta.salo.generated.resources.challenges_quran_last_position
import tools.mo3ta.salo.generated.resources.challenges_quran_wird_label
import tools.mo3ta.salo.generated.resources.challenges_quran_wird_page_one
import tools.mo3ta.salo.generated.resources.challenges_quran_wird_page_two
import tools.mo3ta.salo.generated.resources.challenges_quran_wird_pages
import tools.mo3ta.salo.generated.resources.challenges_quran_wird_remaining
import tools.mo3ta.salo.generated.resources.challenges_quran_wird_ring_pages
import tools.mo3ta.salo.generated.resources.challenges_section_grid_ahl
import tools.mo3ta.salo.generated.resources.challenges_section_grid_completed
import tools.mo3ta.salo.generated.resources.challenges_section_quran_pair
import tools.mo3ta.salo.generated.resources.challenges_subtitle
import tools.mo3ta.salo.generated.resources.challenges_ring_of_total
import tools.mo3ta.salo.generated.resources.challenges_today_breakdown
import tools.mo3ta.salo.generated.resources.challenges_today_title
import tools.mo3ta.salo.generated.resources.achievements_challenge_streak_days
import tools.mo3ta.salo.generated.resources.challenges_layout_hint_body
import tools.mo3ta.salo.generated.resources.challenges_layout_hint_ok
import tools.mo3ta.salo.generated.resources.challenges_layout_hint_title
import tools.mo3ta.salo.generated.resources.challenges_reorder_button
import tools.mo3ta.salo.generated.resources.challenges_quran_continue_reading
import tools.mo3ta.salo.generated.resources.challenges_quran_continue_short
import tools.mo3ta.salo.generated.resources.challenges_quran_hero_title
import tools.mo3ta.salo.generated.resources.challenges_quran_khatma_progress
import tools.mo3ta.salo.generated.resources.challenges_section_progress
import tools.mo3ta.salo.generated.resources.challenges_section_quran
import tools.mo3ta.salo.generated.resources.challenges_section_tahleel
import tools.mo3ta.salo.generated.resources.challenges_section_tasbih
import tools.mo3ta.salo.generated.resources.challenges_today_streak
import tools.mo3ta.salo.generated.resources.challenges_today_summary
import tools.mo3ta.salo.generated.resources.khatma_goal_set_cta
import tools.mo3ta.salo.generated.resources.khatma_wird_progress
import tools.mo3ta.salo.presentation.ChallengeDailySnapshot
import tools.mo3ta.salo.presentation.ChallengesDaySummary
import tools.mo3ta.salo.presentation.ChallengesQuranHeroState
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.formatScoreArabicIndic
import tools.mo3ta.salo.ui.toArabicIndicDigits

private val HubCardBg = Color(0xFF101C33)
private val HubGlow = Color(0xFFFFF6D2)
internal val HubGold = Color(0xFFF5D97A)
private val GridDoneBorderOuter = Color(0xFFC6A35A)
private val GridDoneBorderInner = Color(0xFFF5D97A)
private val HubGoldTop = Color(0xFFF6DC8F)
private val HubGoldBot = Color(0xFFD6A93F)
private val HubGreenMid = Color(0xFF1F7A5C)
private val HubGreenDeep = Color(0xFF0E3820)

private val HubGoldButtonBrush = Brush.verticalGradient(listOf(HubGoldTop, HubGoldBot))
private val HubStripBrush = Brush.linearGradient(listOf(Color(0xFF17254A), HubCardBg))
internal val HubScreenBrush = Brush.verticalGradient(
    listOf(Color(0xFF0B0D28), Color(0xFF070A20), Color(0xFF0A0420)),
)

enum class ChallengeCardKind {
    ALBAQARA,
    GHARS,
    ZABAD,
    ALF_HASANA,
    KALIMAT,
    BAQIYAT,
    DHIKR,
    HAWQALA,
    ISTIGHFAR,
}

data class ChallengeHubCard(
    val kind: ChallengeCardKind,
    val type: ChallengeType?,
    val titleRes: StringResource,
    val icon: ImageVector,
    val accent: Color,
    val snapshot: ChallengeDailySnapshot,
    val onClick: () -> Unit,
    val onStreakClick: (() -> Unit)? = null,
    /** Inner action button (e.g. Baqara "المصحف"); falls back to [onClick] when null. */
    val onMushafClick: (() -> Unit)? = null,
) {
    val hubId: String
        get() = when (kind) {
            ChallengeCardKind.ALBAQARA -> ChallengesHubOrderIds.ALBAQARA
            else -> requireNotNull(type).id
        }
}

internal enum class ChallengeListSection {
    QURAN,
    TASBIH,
    TAHLEEL,
}

@Composable
fun ChallengesHubContent(
    layoutMode: ChallengesLayoutMode,
    showLayoutHint: Boolean,
    daySummary: ChallengesDaySummary,
    quranHero: ChallengesQuranHeroState,
    albaqara: ChallengeDailySnapshot,
    snapshots: Map<ChallengeType, ChallengeDailySnapshot>,
    listState: LazyListState = rememberLazyListState(),
    onLayoutModeChange: (ChallengesLayoutMode) -> Unit,
    onDismissLayoutHint: () -> Unit,
    /** "Continue from page X" button: opens the Mushaf at the given page. */
    onQuranPrimaryAction: (Int) -> Unit,
    onQuranCardClick: () -> Unit,
    onQuranStreakClick: () -> Unit = {},
    onQuranEditAction: () -> Unit,
    quranStreak: Int,
    quranFreezeRemaining: Int,
    header: @Composable () -> Unit,
    shortcuts: @Composable () -> Unit,
    ramadanCard: @Composable () -> Unit,
    albaqaraCard: ChallengeHubCard,
    tasbihCards: List<ChallengeHubCard>,
    tahleelCards: List<ChallengeHubCard>,
    gridTiles: List<ChallengeHubCard>,
    hubOrder: List<String> = ChallengesHubOrderIds.defaultOrder,
    modifier: Modifier = Modifier,
) {
    val gridDhikr = tasbihCards + tahleelCards
    val quranSectionOrder = hubOrder.filter { it in ChallengesHubOrderIds.quranSectionIds }
    LazyColumn(
        modifier = modifier
            .background(HubScreenBrush)
            .testTagChallenges("challenges_hub_list"),
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { header() }
        if (showLayoutHint) {
            item {
                ChallengesLayoutHintCard(
                    onDismiss = onDismissLayoutHint,
                    modifier = Modifier.testTagChallenges("challenges_layout_hint"),
                )
            }
        }
        item { ramadanCard() }
        item {
            ChallengesDaySummaryStrip(
                summary = daySummary,
                compact = layoutMode == ChallengesLayoutMode.GRID,
                modifier = Modifier.testTagChallenges("challenges_day_summary"),
            )
        }
        item { shortcuts() }
        when (layoutMode) {
            ChallengesLayoutMode.LIST -> {
                val (quranDone, quranTotal) = quranSectionProgress(quranHero, albaqara)
                item {
                    ChallengesSectionHeader(
                        titleRes = Res.string.challenges_section_quran,
                        completed = quranDone,
                        total = quranTotal,
                        first = true,
                    )
                }
                quranSectionOrder.forEach { sectionId ->
                    when (sectionId) {
                        ChallengesHubOrderIds.QURAN -> item(key = "quran_hero") {
                            QuranHeroCard(
                                hero = quranHero,
                                quranStreak = quranStreak,
                                quranFreezeRemaining = quranFreezeRemaining,
                                onCardClick = onQuranCardClick,
                                onPrimaryAction = onQuranPrimaryAction,
                                onStreakClick = onQuranStreakClick,
                                onEditAction = onQuranEditAction,
                                modifier = Modifier.testTagChallenges("challenges_quran_hero"),
                            )
                        }
                        ChallengesHubOrderIds.ALBAQARA -> item(key = "quran_albaqara") {
                            ChallengeCompactCard(
                                card = albaqaraCard,
                                albaqaraMode = true,
                                modifier = Modifier.testTagChallenges("challenge_card_albaqara"),
                            )
                        }
                    }
                }
                item {
                    ChallengesSectionHeader(
                        titleRes = Res.string.challenges_section_tasbih,
                        completed = tasbihCards.count { it.snapshot.isComplete },
                        total = tasbihCards.size,
                    )
                }
                tasbihCards.forEach { card ->
                    item(key = card.kind.name) {
                        ChallengeCompactCard(
                            card = card,
                            modifier = Modifier.testTagChallenges("challenge_card_${card.kind.name.lowercase()}"),
                        )
                    }
                }
                item {
                    ChallengesSectionHeader(
                        titleRes = Res.string.challenges_section_tahleel,
                        completed = tahleelCards.count { it.snapshot.isComplete },
                        total = tahleelCards.size,
                    )
                }
                tahleelCards.forEach { card ->
                    item(key = card.kind.name) {
                        ChallengeCompactCard(
                            card = card,
                            modifier = Modifier.testTagChallenges("challenge_card_${card.kind.name.lowercase()}"),
                        )
                    }
                }
            }
            ChallengesLayoutMode.GRID -> {
                item {
                    ChallengesSectionHeader(
                        titleRes = Res.string.challenges_section_quran,
                        subtitle = stringResource(Res.string.challenges_section_quran_pair),
                    )
                }
                quranSectionOrder.forEach { sectionId ->
                    when (sectionId) {
                        ChallengesHubOrderIds.QURAN -> item(key = "quran_hero_grid") {
                            QuranHeroGridCard(
                                hero = quranHero,
                                quranStreak = quranStreak,
                                quranFreezeRemaining = quranFreezeRemaining,
                                onCardClick = onQuranCardClick,
                                onPrimaryAction = onQuranPrimaryAction,
                                onStreakClick = onQuranStreakClick,
                                modifier = Modifier.testTagChallenges("challenges_quran_hero"),
                            )
                        }
                        ChallengesHubOrderIds.ALBAQARA -> item(key = "quran_albaqara_grid") {
                            AlbaqaraGridWideCard(
                                card = albaqaraCard,
                                modifier = Modifier.testTagChallenges("challenge_card_albaqara"),
                            )
                        }
                    }
                }
                val gridDone = gridDhikr.count { it.snapshot.isComplete }
                item {
                    ChallengesSectionHeader(
                        titleRes = Res.string.challenges_section_grid_ahl,
                        subtitle = stringResource(
                            Res.string.challenges_section_grid_completed,
                            gridDone.toArabicIndicDigits(),
                            gridDhikr.size.toArabicIndicDigits(),
                        ),
                    )
                }
                gridTiles.chunked(2).forEachIndexed { index, row ->
                    item(key = "grid_row_$index") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(158.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            row.forEach { card ->
                                ChallengeGridTile(
                                    card = card,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .testTagChallenges("challenge_grid_${card.kind.name.lowercase()}"),
                                )
                            }
                            if (row.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChallengesHubHeaderRow(
    title: String,
    layoutMode: ChallengesLayoutMode,
    onLayoutModeChange: (ChallengesLayoutMode) -> Unit,
    onOpenReorder: () -> Unit,
    countdownPill: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                color = HubGold,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.weight(1f, fill = false),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onOpenReorder,
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, HubGold.copy(alpha = 0.25f)),
                    modifier = Modifier.testTagChallenges("challenges_reorder_open"),
                ) {
                    Text(
                        text = stringResource(Res.string.challenges_reorder_button),
                        color = HubGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
                ChallengesLayoutToggle(
                    selected = layoutMode,
                    onSelected = onLayoutModeChange,
                    compact = true,
                    modifier = Modifier.testTagChallenges("challenges_layout_toggle"),
                )
                countdownPill()
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.challenges_subtitle),
            color = HubGlow.copy(alpha = 0.62f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 19.sp,
        )
    }
}

@Composable
private fun ChallengesLayoutToggle(
    selected: ChallengesLayoutMode,
    onSelected: (ChallengesLayoutMode) -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val iconSize = if (compact) 30.dp else 36.dp
    val innerIcon = if (compact) 17.dp else 20.dp
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, HubGold.copy(alpha = 0.25f)),
    ) {
        Row(modifier = Modifier.padding(2.dp)) {
            LayoutToggleIcon(
                selected = selected == ChallengesLayoutMode.LIST,
                icon = Icons.Default.ViewList,
                contentDescription = "قائمة",
                boxSize = iconSize,
                iconSize = innerIcon,
                onClick = { onSelected(ChallengesLayoutMode.LIST) },
            )
            LayoutToggleIcon(
                selected = selected == ChallengesLayoutMode.GRID,
                icon = Icons.Default.GridView,
                contentDescription = "شبكة",
                boxSize = iconSize,
                iconSize = innerIcon,
                onClick = { onSelected(ChallengesLayoutMode.GRID) },
            )
        }
    }
}

@Composable
private fun LayoutToggleIcon(
    selected: Boolean,
    icon: ImageVector,
    contentDescription: String,
    boxSize: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    val bg = if (selected) HubGold.copy(alpha = 0.22f) else Color.Transparent
    val tint = if (selected) HubGold else HubGlow.copy(alpha = 0.55f)
    Box(
        modifier = Modifier
            .size(boxSize)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

@Composable
private fun ChallengesLayoutHintCard(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MohamedLoversPalette.GoldHighlight.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MohamedLoversPalette.GoldHighlight.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = stringResource(Res.string.challenges_layout_hint_title),
                color = MohamedLoversPalette.GoldHighlight,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(Res.string.challenges_layout_hint_body),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.85f),
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MohamedLoversPalette.GoldHighlight,
                    contentColor = Color(0xFF1A1408),
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(stringResource(Res.string.challenges_layout_hint_ok), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ChallengesDaySummaryStrip(
    summary: ChallengesDaySummary,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val progress = if (summary.total > 0) summary.completed.toFloat() / summary.total else 0f
    val ringSize = if (compact) 44.dp else 60.dp
    val strokeWidth = if (compact) 5.dp else 7.dp
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, HubGold.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier
                .background(HubStripBrush)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = if (compact) 9.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            HubProgressRing(
                size = ringSize,
                strokeWidth = strokeWidth,
                progress = progress,
                trackColor = Color.White.copy(alpha = 0.10f),
                progressColor = HubGold,
                center = {
                    if (compact) {
                        Text(
                            text = summary.completed.toArabicIndicDigits(),
                            color = HubGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = summary.completed.toArabicIndicDigits(),
                                color = HubGold,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 18.sp,
                            )
                            Text(
                                text = stringResource(
                                    Res.string.challenges_ring_of_total,
                                    summary.total.toArabicIndicDigits(),
                                ),
                                color = HubGlow.copy(alpha = 0.6f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                },
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.challenges_today_title),
                    color = HubGlow,
                    fontSize = if (compact) 14.sp else 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (!compact) {
                    Text(
                        text = stringResource(
                            Res.string.challenges_today_breakdown,
                            summary.completed.toArabicIndicDigits(),
                            summary.inProgress.toArabicIndicDigits(),
                            summary.notStarted.toArabicIndicDigits(),
                        ),
                        color = HubGlow.copy(alpha = 0.7f),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 17.sp,
                    )
                    ChallengeSegmentBar(
                        total = summary.total,
                        completed = summary.completed,
                        modifier = Modifier.padding(top = 7.dp),
                    )
                } else {
                    ChallengeSegmentBar(
                        total = summary.total,
                        completed = summary.completed,
                        modifier = Modifier.padding(top = 5.dp),
                    )
                }
            }
            if (summary.longestStreak > 0) {
                Box(
                    modifier = Modifier
                        .height(if (compact) 36.dp else 46.dp)
                        .width(1.dp)
                        .background(HubGlow.copy(alpha = 0.12f)),
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(start = 4.dp),
                ) {
                    Text(
                        text = "🔥 ${summary.longestStreak.toArabicIndicDigits()}",
                        color = HubGold,
                        fontSize = if (compact) 19.sp else 22.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        text = if (compact) {
                            stringResource(Res.string.challenges_longest_streak_compact)
                        } else {
                            "${stringResource(Res.string.challenges_longest_streak_heading)}\n${stringResource(Res.string.challenges_longest_streak_sub)}"
                        },
                        color = HubGlow.copy(alpha = 0.62f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 13.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChallengeSegmentBar(total: Int, completed: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(total.coerceAtLeast(0)) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (index < completed) {
                            Brush.horizontalGradient(listOf(HubGold, Color(0xFFC6A35A)))
                        } else {
                            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.12f)))
                        },
                    ),
            )
        }
    }
}

@Composable
private fun HubProgressRing(
    size: androidx.compose.ui.unit.Dp,
    strokeWidth: androidx.compose.ui.unit.Dp,
    progress: Float,
    trackColor: Color,
    progressColor: Color,
    center: @Composable () -> Unit,
) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = strokeWidth.toPx()
            val pad = stroke / 2f
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(pad, pad),
                size = androidx.compose.ui.geometry.Size(size.toPx() - stroke, size.toPx() - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(pad, pad),
                size = androidx.compose.ui.geometry.Size(size.toPx() - stroke, size.toPx() - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        center()
    }
}

internal fun quranSectionProgress(
    hero: ChallengesQuranHeroState,
    albaqara: ChallengeDailySnapshot,
): Pair<Int, Int> {
    val wirdCounts = hero.hasFinishGoal && hero.phase2.dailyWirdTarget > 0
    val total = 1 + if (wirdCounts) 1 else 0
    var completed = 0
    if (albaqara.isComplete) completed++
    if (wirdCounts && hero.phase2.wirdDone) completed++
    return completed to total
}

@Composable
private fun QuranHeroCard(
    hero: ChallengesQuranHeroState,
    quranStreak: Int,
    quranFreezeRemaining: Int,
    onCardClick: () -> Unit,
    onPrimaryAction: (Int) -> Unit,
    onStreakClick: () -> Unit,
    onEditAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val phase2 = hero.phase2
    val heroBrush = Brush.linearGradient(
        colors = listOf(HubGreenMid, Color(0xFF115238), HubGreenDeep),
        start = androidx.compose.ui.geometry.Offset(0f, 0f),
        end = androidx.compose.ui.geometry.Offset(400f, 900f),
    )
    val editWirdLabel = stringResource(Res.string.challenges_quran_edit_wird)
    val wirdPagesDone = phase2.newUniquePagesToday
    val wirdTarget = phase2.dailyWirdTarget
    val wirdProgress = if (wirdTarget > 0) wirdPagesDone.toFloat() / wirdTarget else 0f
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, HubGold.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .background(heroBrush)
                .padding(14.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onCardClick)
                    .testTagChallenges("challenges_quran_hero_body"),
            ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(HubGold.copy(alpha = 0.18f))
                        .border(1.dp, HubGold.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.MenuBook, null, tint = HubGold, modifier = Modifier.size(24.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.challenges_quran_hero_title),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                    )
                    Text(
                        text = stringResource(
                            Res.string.challenges_quran_khatma_subtitle,
                            hero.khatma.number.toArabicIndicDigits(),
                            hero.khatma.days.toArabicIndicDigits(),
                        ),
                        color = HubGlow.copy(alpha = 0.75f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                HubCardStreakFreezeRow(
                    streak = quranStreak,
                    freezeRemaining = quranFreezeRemaining,
                    onStreakClick = onStreakClick,
                    compact = false,
                    goldStreak = true,
                )
            }
            if (hero.hasFinishGoal && wirdTarget > 0) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    HubProgressRing(
                        size = 92.dp,
                        strokeWidth = 9.dp,
                        progress = wirdProgress,
                        trackColor = Color.Black.copy(alpha = 0.28f),
                        progressColor = HubGoldTop,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = wirdPagesDone.toArabicIndicDigits(),
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 28.sp,
                            )
                            Text(
                                text = stringResource(
                                    Res.string.challenges_quran_wird_ring_pages,
                                    wirdTarget.toArabicIndicDigits(),
                                ),
                                color = HubGlow.copy(alpha = 0.8f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.challenges_quran_wird_label),
                            color = HubGlow.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(
                                Res.string.challenges_quran_wird_remaining,
                                wirdPagesRemainingLabel(wirdTarget - wirdPagesDone),
                            ),
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 20.sp,
                        )
                        val lastPage = hero.khatma.lastPage
                        val surah = hero.khatma.surahName
                        if (lastPage != null && surah != null) {
                            Text(
                                text = stringResource(
                                    Res.string.challenges_quran_last_position,
                                    lastPage.toArabicIndicDigits(),
                                    surah,
                                ),
                                color = HubGlow.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 3.dp),
                            )
                        }
                    }
                }
            }
            KhatmaProgressBar(hero = hero, modifier = Modifier.padding(top = 8.dp))
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                val page = hero.continuePage.toArabicIndicDigits()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(HubGoldButtonBrush)
                        // Continue opens the Mushaf directly at the continue page.
                        // Without a finish goal the button is the set-goal CTA, which
                        // keeps opening the challenge (same destination as the card).
                        .clickable(onClick = {
                            if (hero.hasFinishGoal) onPrimaryAction(hero.continuePage) else onCardClick()
                        })
                        .testTagChallenges("challenges_quran_continue_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Icon(Icons.Default.PlayArrow, null, tint = Color(0xFF3B2A06), modifier = Modifier.size(18.dp))
                        Text(
                            text = if (hero.hasFinishGoal) {
                                stringResource(Res.string.challenges_quran_continue_reading, page)
                            } else {
                                stringResource(Res.string.khatma_goal_set_cta)
                            },
                            color = Color(0xFF3B2A06),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                        )
                    }
                }
                if (hero.hasFinishGoal) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(1.dp, HubGlow.copy(alpha = 0.3f), RoundedCornerShape(15.dp))
                            .clickable(onClick = onEditAction)
                            .semantics { contentDescription = editWirdLabel },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Edit, null, tint = HubGold, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuranHeroGridCard(
    hero: ChallengesQuranHeroState,
    quranStreak: Int,
    quranFreezeRemaining: Int,
    onCardClick: () -> Unit,
    onPrimaryAction: (Int) -> Unit,
    onStreakClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val phase2 = hero.phase2
    val wirdTarget = phase2.dailyWirdTarget
    val wirdProgress = if (wirdTarget > 0) phase2.newUniquePagesToday.toFloat() / wirdTarget else 0f
    val heroBrush = Brush.linearGradient(listOf(HubGreenMid, HubGreenDeep))
    val wirdDone = phase2.newUniquePagesToday
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, HubGold.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .background(heroBrush)
                .padding(12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onCardClick)
                    .testTagChallenges("challenges_quran_hero_body"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (hero.hasFinishGoal && wirdTarget > 0) {
                    HubProgressRing(
                        size = 70.dp,
                        strokeWidth = 8.dp,
                        progress = wirdProgress,
                        trackColor = Color.Black.copy(alpha = 0.28f),
                        progressColor = HubGoldTop,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = wirdDone.toArabicIndicDigits(),
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                            )
                            Text(
                                text = stringResource(Res.string.challenges_ring_of_total, wirdTarget.toArabicIndicDigits()),
                                color = HubGlow.copy(alpha = 0.8f),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(Res.string.challenges_quran_hero_title),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                        )
                        HubCardStreakFreezeRow(
                            streak = quranStreak,
                            freezeRemaining = quranFreezeRemaining,
                            onStreakClick = onStreakClick,
                            compact = true,
                            goldStreak = true,
                        )
                    }
                    KhatmaProgressBar(hero = hero, compact = true, modifier = Modifier.padding(top = 6.dp))
                }
            }
            val page = hero.continuePage.toArabicIndicDigits()
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .height(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(HubGoldButtonBrush)
                    .clickable(onClick = { onPrimaryAction(hero.continuePage) })
                    .testTagChallenges("challenges_quran_continue_button"),
                contentAlignment = Alignment.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PlayArrow, null, tint = Color(0xFF3B2A06), modifier = Modifier.size(15.dp))
                    Text(
                        stringResource(Res.string.challenges_quran_continue_short, page),
                        color = Color(0xFF3B2A06),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun KhatmaProgressBar(hero: ChallengesQuranHeroState, compact: Boolean = false, modifier: Modifier = Modifier) {
    val pct = hero.khatma.percent.coerceIn(0, 100)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.challenges_quran_khatma_bar_label),
                color = HubGlow.copy(alpha = 0.85f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(
                        Res.string.challenges_quran_khatma_bar_detail,
                        hero.khatma.readCount.toArabicIndicDigits(),
                        KHATMA_PAGE_COUNT.toArabicIndicDigits(),
                    ),
                    color = HubGlow.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(Res.string.challenges_quran_khatma_percent, pct.toArabicIndicDigits()),
                    color = HubGoldTop,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 6.dp else 8.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color.Black.copy(alpha = 0.28f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(pct / 100f)
                    .background(Brush.horizontalGradient(listOf(HubGoldTop, HubGoldBot))),
            )
        }
    }
}

@Composable
private fun ChallengesSectionHeader(
    titleRes: StringResource,
    completed: Int = 0,
    total: Int = 0,
    subtitle: String? = null,
    first: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (first) 6.dp else 12.dp, bottom = 2.dp, start = 2.dp, end = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(titleRes),
            color = HubGlow,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = subtitle ?: stringResource(
                Res.string.challenges_section_progress,
                completed.toArabicIndicDigits(),
                total.toArabicIndicDigits(),
            ),
            color = HubGlow.copy(alpha = 0.55f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
internal fun HubGoldStreakPill(streak: Int, onClick: (() -> Unit)? = null, compact: Boolean = false) {
    val pillModifier = Modifier
        .clip(RoundedCornerShape(20.dp))
        .background(HubGoldButtonBrush)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .testTagChallenges("challenges_quran_streak_pill")
        .padding(horizontal = 10.dp, vertical = if (compact) 2.dp else 3.dp)
    Box(
        modifier = pillModifier,
    ) {
        Text(
            text = "🔥 " + stringResource(Res.string.achievements_challenge_streak_days, streak.toArabicIndicDigits()),
            color = Color(0xFF3B2A06),
            fontSize = if (compact) 11.sp else 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
internal fun HubSoftStreakPill(streak: Int, onClick: (() -> Unit)?, compact: Boolean = false) {
    val modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, HubGold.copy(alpha = 0.3f)),
    ) {
        Text(
            text = "🔥 " + stringResource(Res.string.achievements_challenge_streak_days, streak.toArabicIndicDigits()),
            color = HubGold,
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 8.dp,
                vertical = if (compact) 1.dp else 2.dp,
            ),
        )
    }
}

@Composable
private fun wirdPagesRemainingLabel(remaining: Int): String = when (remaining.coerceAtLeast(0)) {
    1 -> stringResource(Res.string.challenges_quran_wird_page_one)
    2 -> stringResource(Res.string.challenges_quran_wird_page_two)
    else -> stringResource(Res.string.challenges_quran_wird_pages, remaining.toArabicIndicDigits())
}

@Composable
private fun ChallengeCompactCard(
    card: ChallengeHubCard,
    albaqaraMode: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val snap = card.snapshot
    val done = snap.isComplete
    val inProgress = !done && snap.saidToday
    val bg = if (done) {
        Brush.horizontalGradient(listOf(HubGold.copy(alpha = 0.07f), HubCardBg))
    } else {
        Brush.linearGradient(listOf(HubCardBg, HubCardBg))
    }
    val listBorder = if (snap.saidToday) {
        BorderStroke(
            width = 2.dp,
            brush = Brush.linearGradient(listOf(GridDoneBorderInner, GridDoneBorderOuter)),
        )
    } else {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
    }
    Surface(
        onClick = card.onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = listBorder,
    ) {
        Row(
            modifier = Modifier
                .background(bg)
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(card.accent.copy(alpha = 0.13f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(card.icon, null, tint = card.accent, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(card.titleRes),
                        color = HubGlow,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (albaqaraMode) {
                        HubFreezeRemainingPill(
                            freezeRemaining = snap.freezeRemaining,
                            onClick = card.onStreakClick,
                            compact = false,
                        )
                    } else {
                        HubCardStreakFreezeRow(
                            streak = snap.streak,
                            freezeRemaining = snap.freezeRemaining,
                            onStreakClick = card.onStreakClick,
                            compact = false,
                        )
                    }
                }
                ChallengeStatusLine(snap = snap, done = done, inProgress = inProgress, albaqaraMode = albaqaraMode)
                ChallengeThinBar(fraction = snap.progressFraction, done = done, accent = card.accent)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(
                            Res.string.challenges_card_community_today,
                            formatScoreArabicIndic(snap.communityToday),
                        ),
                        color = HubGlow.copy(alpha = 0.42f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(
                            Res.string.challenges_card_community_lifetime,
                            formatScoreArabicIndic(snap.lifetimeTotal),
                        ),
                        color = HubGlow.copy(alpha = 0.42f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            CompactChallengeAction(
                done = done,
                inProgress = inProgress,
                mushaf = albaqaraMode,
                onClick = if (albaqaraMode) (card.onMushafClick ?: card.onClick) else card.onClick,
            )
        }
    }
}

@Composable
private fun ChallengeStatusLine(
    snap: ChallengeDailySnapshot,
    done: Boolean,
    inProgress: Boolean,
    albaqaraMode: Boolean,
) {
    val statusColor = when {
        done -> HubGold
        inProgress -> HubGlow.copy(alpha = 0.66f)
        else -> HubGlow.copy(alpha = 0.55f)
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 1.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = when {
                done -> stringResource(Res.string.challenges_card_done_status)
                albaqaraMode && snap.todayCount == 0 -> stringResource(Res.string.challenges_card_albaqara_unread)
                !inProgress -> stringResource(Res.string.challenges_card_not_started)
                else -> stringResource(
                    Res.string.challenges_card_progress_em,
                    snap.todayCount.toArabicIndicDigits(),
                    snap.dailyGoal.toArabicIndicDigits(),
                )
            },
            color = statusColor,
            fontSize = 11.5.sp,
            fontWeight = if (done) FontWeight.Bold else FontWeight.SemiBold,
        )
        Text(
            text = when {
                done -> stringResource(
                    Res.string.challenges_card_fraction,
                    snap.todayCount.toArabicIndicDigits(),
                    snap.dailyGoal.toArabicIndicDigits(),
                )
                albaqaraMode && !done -> stringResource(
                    Res.string.challenges_card_goal_times,
                    snap.dailyGoal.toArabicIndicDigits(),
                )
                !inProgress -> stringResource(
                    Res.string.challenges_card_goal_target,
                    snap.dailyGoal.toArabicIndicDigits(),
                )
                else -> stringResource(Res.string.challenges_card_remaining_short, snap.remaining.toArabicIndicDigits())
            },
            color = if (done) HubGold.copy(alpha = 0.8f) else HubGlow.copy(alpha = 0.5f),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun ChallengeThinBar(fraction: Float, done: Boolean, accent: Color) {
    Box(
        modifier = Modifier
            .padding(top = 5.dp)
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.09f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .background(
                    if (done) Brush.horizontalGradient(listOf(HubGoldTop, HubGoldBot))
                    else Brush.linearGradient(listOf(accent, accent)),
                ),
        )
    }
}

@Composable
private fun CompactChallengeAction(
    done: Boolean,
    inProgress: Boolean,
    mushaf: Boolean,
    onClick: () -> Unit,
) {
    when {
        mushaf -> {
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(HubGoldButtonBrush)
                    .clickable(onClick = onClick)
                    .testTagChallenges("challenge_albaqara_mushaf_button")
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MenuBook, null, tint = Color(0xFF3B2A06), modifier = Modifier.size(14.dp))
                    Text(
                        stringResource(Res.string.challenges_albaqara_mushaf),
                        color = Color(0xFF3B2A06),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                    )
                }
            }
        }
        done -> {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(HubGoldButtonBrush)
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Check, null, tint = Color(0xFF3B2A06), modifier = Modifier.size(18.dp))
            }
        }
        inProgress -> {
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.5.dp, HubGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .background(HubGold.copy(alpha = 0.06f))
                    .clickable(onClick = onClick)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(Res.string.challenges_action_continue),
                    color = HubGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                )
            }
        }
        else -> {
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(HubGoldButtonBrush)
                    .clickable(onClick = onClick)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(Res.string.challenges_action_start),
                    color = Color(0xFF3B2A06),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                )
            }
        }
    }
}

@Composable
private fun AlbaqaraGridWideCard(card: ChallengeHubCard, modifier: Modifier = Modifier) {
    val snap = card.snapshot
    ChallengeCompactCard(card = card, albaqaraMode = true, modifier = modifier)
}

@Composable
private fun ChallengeGridTile(card: ChallengeHubCard, modifier: Modifier = Modifier) {
    val snap = card.snapshot
    val saidToday = snap.saidToday
    val bg = Brush.linearGradient(listOf(HubCardBg, HubCardBg))
    val communityHero = if (snap.communityTotalsKnown) {
        formatScoreArabicIndic(snap.communityToday)
    } else {
        stringResource(Res.string.challenges_community_placeholder)
    }
    val communityAllTime = if (snap.communityTotalsKnown) {
        formatScoreArabicIndic(snap.lifetimeTotal)
    } else {
        stringResource(Res.string.challenges_community_placeholder)
    }
    val cardBorder = if (saidToday) {
        BorderStroke(
            width = 2.dp,
            brush = Brush.linearGradient(listOf(GridDoneBorderInner, GridDoneBorderOuter)),
        )
    } else {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
    }
    Surface(
        onClick = card.onClick,
        modifier = modifier.defaultMinSize(minHeight = 152.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = cardBorder,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .background(bg)
                .padding(horizontal = 10.dp, vertical = 11.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 34.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = stringResource(card.titleRes),
                    color = HubGlow,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start,
                    lineHeight = 17.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 6.dp),
                )
                HubCardStreakFreezeRow(
                    streak = snap.streak,
                    freezeRemaining = snap.freezeRemaining,
                    onStreakClick = card.onStreakClick,
                    compact = true,
                )
            }
            Spacer(Modifier.weight(1f))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(Res.string.challenges_grid_community_today_label),
                    color = HubGlow.copy(alpha = 0.52f),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
                GridCommunityTodayNumber(
                    text = communityHero,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(
                    Res.string.challenges_card_community_lifetime,
                    communityAllTime,
                ),
                color = HubGlow.copy(alpha = 0.45f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
            )
        }
    }
}

private val GridCommunityHeroMaxSp = 27.sp
private val GridCommunityHeroMinSp = 18.sp

@Composable
private fun GridCommunityTodayNumber(text: String, modifier: Modifier = Modifier) {
    var fontSize by remember(text) { mutableStateOf(GridCommunityHeroMaxSp) }
    LaunchedEffect(text) {
        fontSize = GridCommunityHeroMaxSp
    }
    Text(
        text = text,
        color = HubGold,
        fontSize = fontSize,
        fontWeight = FontWeight.Black,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
        onTextLayout = { layout ->
            if (layout.didOverflowWidth && fontSize.value > GridCommunityHeroMinSp.value) {
                fontSize = (fontSize.value - 0.5f).coerceAtLeast(GridCommunityHeroMinSp.value).sp
            }
        },
    )
}

@Composable
fun rememberChallengeHubCards(
    snapshots: Map<ChallengeType, ChallengeDailySnapshot>,
    albaqara: ChallengeDailySnapshot,
    callbacks: ChallengeHubCallbacks,
    hubOrder: List<String> = ChallengesHubOrderIds.defaultOrder,
): ChallengeHubCardLists {
    fun snap(type: ChallengeType) = snapshots[type] ?: ChallengeDailySnapshot()

    val albaqaraCard = ChallengeHubCard(
        kind = ChallengeCardKind.ALBAQARA,
        type = null,
        titleRes = Res.string.challenge_albaqara_title,
        icon = Icons.Default.Book,
        accent = Color(0xFF6C7BE0),
        snapshot = albaqara,
        onClick = callbacks.onOpenAlBaqara,
        onMushafClick = callbacks.onOpenAlBaqaraMushaf,
        onStreakClick = if (albaqara.streak > 0) {
            { callbacks.onStreakClick(ChallengeType.QURAN) }
        } else {
            null
        },
    )
    val tasbih = listOf(
        hubCard(ChallengeCardKind.GHARS, ChallengeType.GHARS, Res.string.challenge_ghars_title, Icons.Default.Forest, Color(0xFF4FB583), snap(ChallengeType.GHARS), callbacks),
        hubCard(ChallengeCardKind.ZABAD, ChallengeType.ZABAD, Res.string.challenge_zabad_title, Icons.Default.Waves, Color(0xFF2ED3C4), snap(ChallengeType.ZABAD), callbacks),
        hubCard(ChallengeCardKind.ALF_HASANA, ChallengeType.ALF_HASANA, Res.string.challenge_alf_hasana_title, Icons.Default.Star, Color(0xFFE9C462), snap(ChallengeType.ALF_HASANA), callbacks),
        hubCard(ChallengeCardKind.KALIMAT, ChallengeType.KALIMAT, Res.string.challenge_kalimat_title, Icons.Default.Balance, Color(0xFFE07A9E), snap(ChallengeType.KALIMAT), callbacks),
        hubCard(ChallengeCardKind.BAQIYAT, ChallengeType.BAQIYAT, Res.string.challenge_baqiyat_title, Icons.Default.AutoAwesome, Color(0xFFB68CE0), snap(ChallengeType.BAQIYAT), callbacks),
    )
    val tahleel = listOf(
        hubCard(ChallengeCardKind.DHIKR, ChallengeType.DHIKR, Res.string.challenge_dhikr_title, Icons.Default.Spa, Color(0xFF7DD3A8), snap(ChallengeType.DHIKR), callbacks),
        hubCard(ChallengeCardKind.HAWQALA, ChallengeType.HAWQALA, Res.string.challenge_hawqala_title, Icons.Default.Diamond, Color(0xFFA78BFA), snap(ChallengeType.HAWQALA), callbacks),
        hubCard(ChallengeCardKind.ISTIGHFAR, ChallengeType.ISTIGHFAR, Res.string.challenge_istighfar_title, Icons.Default.AutoStories, Color(0xFFC08A3E), snap(ChallengeType.ISTIGHFAR), callbacks),
    )
    fun sortCards(cards: List<ChallengeHubCard>, sectionOrder: List<String>): List<ChallengeHubCard> {
        val index = sectionOrder.withIndex().associate { (i, id) -> id to i }
        return cards.sortedBy { index[it.hubId] ?: Int.MAX_VALUE }
    }
    val sortedTasbih = sortCards(tasbih, hubOrder.filter { it in ChallengesHubOrderIds.tasbihIds })
    val sortedTahleel = sortCards(tahleel, hubOrder.filter { it in ChallengesHubOrderIds.tahleelIds })
    val gridTiles = sortCards(tasbih + tahleel, hubOrder.filter { it in ChallengesHubOrderIds.dhikrGridIds })
    return ChallengeHubCardLists(albaqaraCard, sortedTasbih, sortedTahleel, gridTiles)
}

data class ChallengeHubCardLists(
    val albaqara: ChallengeHubCard,
    val tasbih: List<ChallengeHubCard>,
    val tahleel: List<ChallengeHubCard>,
    val gridTiles: List<ChallengeHubCard>,
)

data class ChallengeHubCallbacks(
    val onOpenGhars: () -> Unit,
    val onOpenZabad: () -> Unit,
    val onOpenAlfHasana: () -> Unit,
    val onOpenKalimat: () -> Unit,
    val onOpenBaqiyat: () -> Unit,
    val onOpenDhikr: () -> Unit,
    val onOpenHawqala: () -> Unit,
    val onOpenIstighfar: () -> Unit,
    val onOpenAlBaqara: () -> Unit,
    /** Baqara card's inner "المصحف" button: opens the Mushaf at Al-Baqara directly. */
    val onOpenAlBaqaraMushaf: () -> Unit = {},
    val onStreakClick: (ChallengeType) -> Unit,
)

private fun hubCard(
    kind: ChallengeCardKind,
    type: ChallengeType,
    titleRes: StringResource,
    icon: ImageVector,
    accent: Color,
    snapshot: ChallengeDailySnapshot,
    callbacks: ChallengeHubCallbacks,
): ChallengeHubCard {
    val onClick = when (type) {
        ChallengeType.GHARS -> callbacks.onOpenGhars
        ChallengeType.ZABAD -> callbacks.onOpenZabad
        ChallengeType.ALF_HASANA -> callbacks.onOpenAlfHasana
        ChallengeType.KALIMAT -> callbacks.onOpenKalimat
        ChallengeType.BAQIYAT -> callbacks.onOpenBaqiyat
        ChallengeType.DHIKR -> callbacks.onOpenDhikr
        ChallengeType.HAWQALA -> callbacks.onOpenHawqala
        ChallengeType.ISTIGHFAR -> callbacks.onOpenIstighfar
        else -> callbacks.onOpenDhikr
    }
    return ChallengeHubCard(
        kind = kind,
        type = type,
        titleRes = titleRes,
        icon = icon,
        accent = accent,
        snapshot = snapshot,
        onClick = onClick,
        onStreakClick = if (snapshot.streak > 0) {
            { callbacks.onStreakClick(type) }
        } else {
            null
        },
    )
}

private fun Modifier.testTagChallenges(tag: String): Modifier = testTag(tag)
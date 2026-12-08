package tools.mo3ta.salo.ui.challenges

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import tools.mo3ta.salo.generated.resources.challenges_action_done
import tools.mo3ta.salo.generated.resources.challenges_action_start
import tools.mo3ta.salo.generated.resources.challenges_card_community
import tools.mo3ta.salo.generated.resources.challenges_card_progress
import tools.mo3ta.salo.generated.resources.challenges_layout_hint_body
import tools.mo3ta.salo.generated.resources.challenges_layout_hint_ok
import tools.mo3ta.salo.generated.resources.challenges_layout_hint_title
import tools.mo3ta.salo.generated.resources.challenges_quran_continue_reading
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
import tools.mo3ta.salo.ui.components.ChallengeStreakChip
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.formatScoreArabicIndic
import tools.mo3ta.salo.ui.toArabicIndicDigits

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
)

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
    onQuranPrimaryAction: () -> Unit,
    header: @Composable () -> Unit,
    ramadanCard: @Composable () -> Unit,
    albaqaraCard: ChallengeHubCard,
    tasbihCards: List<ChallengeHubCard>,
    tahleelCards: List<ChallengeHubCard>,
    gridCards: List<ChallengeHubCard>,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.testTagChallenges("challenges_hub_list"),
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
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
                modifier = Modifier.testTagChallenges("challenges_day_summary"),
            )
        }
        when (layoutMode) {
            ChallengesLayoutMode.LIST -> {
                val (quranDone, quranTotal) = quranSectionProgress(quranHero, albaqara)
                item {
                    ChallengesSectionHeader(
                        titleRes = Res.string.challenges_section_quran,
                        completed = quranDone,
                        total = quranTotal,
                    )
                }
                item {
                    QuranHeroCard(
                        hero = quranHero,
                        onPrimaryAction = onQuranPrimaryAction,
                        modifier = Modifier.testTagChallenges("challenges_quran_hero"),
                    )
                }
                item {
                    ChallengeListCard(
                        card = albaqaraCard,
                        modifier = Modifier.testTagChallenges("challenge_card_albaqara"),
                    )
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
                        ChallengeListCard(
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
                        ChallengeListCard(
                            card = card,
                            modifier = Modifier.testTagChallenges("challenge_card_${card.kind.name.lowercase()}"),
                        )
                    }
                }
            }
            ChallengesLayoutMode.GRID -> {
                item {
                    QuranHeroCard(
                        hero = quranHero,
                        onPrimaryAction = onQuranPrimaryAction,
                        modifier = Modifier.testTagChallenges("challenges_quran_hero"),
                    )
                }
                gridCards.chunked(2).forEachIndexed { index, row ->
                    item(key = "grid_row_$index") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            row.forEach { card ->
                                ChallengeGridTile(
                                    card = card,
                                    modifier = Modifier
                                        .weight(1f)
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
    countdownLine: @Composable () -> Unit,
    shortcuts: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                color = MohamedLoversPalette.GoldHighlight,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            ChallengesLayoutToggle(
                selected = layoutMode,
                onSelected = onLayoutModeChange,
                modifier = Modifier.testTagChallenges("challenges_layout_toggle"),
            )
        }
        Spacer(Modifier.height(6.dp))
        countdownLine()
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            shortcuts()
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun ChallengesLayoutToggle(
    selected: ChallengesLayoutMode,
    onSelected: (ChallengesLayoutMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, MohamedLoversPalette.GoldHighlight.copy(alpha = 0.25f)),
    ) {
        Row(modifier = Modifier.padding(3.dp)) {
            LayoutToggleIcon(
                selected = selected == ChallengesLayoutMode.LIST,
                icon = Icons.Default.ViewList,
                contentDescription = "قائمة",
                onClick = { onSelected(ChallengesLayoutMode.LIST) },
            )
            LayoutToggleIcon(
                selected = selected == ChallengesLayoutMode.GRID,
                icon = Icons.Default.GridView,
                contentDescription = "شبكة",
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
    onClick: () -> Unit,
) {
    val bg = if (selected) MohamedLoversPalette.GoldHighlight.copy(alpha = 0.22f) else Color.Transparent
    val tint = if (selected) MohamedLoversPalette.GoldHighlight else MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f)
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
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
private fun ChallengesDaySummaryStrip(summary: ChallengesDaySummary, modifier: Modifier = Modifier) {
    val progress = if (summary.total > 0) {
        summary.completed.toFloat() / summary.total.toFloat()
    } else {
        0f
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF121A32),
        border = BorderStroke(1.dp, MohamedLoversPalette.GoldHighlight.copy(alpha = 0.2f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        Res.string.challenges_today_summary,
                        summary.completed.toArabicIndicDigits(),
                        summary.total.toArabicIndicDigits(),
                    ),
                    color = MohamedLoversPalette.GoldGlow,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (summary.longestStreak > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            Res.string.challenges_today_streak,
                            summary.longestStreak.toArabicIndicDigits(),
                        ),
                        color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                    )
                }
            }
            DaySummaryProgressRing(
                completed = summary.completed,
                total = summary.total,
                progress = progress.coerceIn(0f, 1f),
            )
        }
    }
}

@Composable
private fun DaySummaryProgressRing(completed: Int, total: Int, progress: Float) {
    val accent = MohamedLoversPalette.GoldHighlight
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
        Canvas(modifier = Modifier.size(52.dp)) {
            val stroke = 4.dp.toPx()
            drawCircle(color = Color.White.copy(alpha = 0.08f), style = Stroke(width = stroke))
            drawArc(
                color = accent,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            text = "${completed.toArabicIndicDigits()}/${total.toArabicIndicDigits()}",
            color = accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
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
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val green = Color(0xFF1F7A5C)
  val phase2 = hero.phase2
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF0E2E24),
        border = BorderStroke(1.5.dp, green.copy(alpha = 0.55f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(green.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.MenuBook, null, tint = green, modifier = Modifier.size(24.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.challenges_quran_hero_title),
                        color = MohamedLoversPalette.GoldGlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                    Text(
                        text = stringResource(
                            Res.string.challenges_quran_khatma_progress,
                            hero.khatma.readCount.toArabicIndicDigits(),
                            KHATMA_PAGE_COUNT.toArabicIndicDigits(),
                        ),
                        color = Color(0xFFB8E6D4),
                        fontSize = 12.sp,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (hero.hasFinishGoal && phase2.dailyWirdTarget > 0) {
                Text(
                    text = stringResource(
                        Res.string.khatma_wird_progress,
                        phase2.newUniquePagesToday.toArabicIndicDigits(),
                        phase2.dailyWirdTarget.toArabicIndicDigits(),
                    ),
                    color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { phase2.wirdProgress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = green,
                    trackColor = Color.White.copy(alpha = 0.08f),
                    strokeCap = StrokeCap.Round,
                )
                Spacer(Modifier.height(12.dp))
            }
            val page = hero.continuePage.toArabicIndicDigits()
            if (hero.hasFinishGoal) {
                Button(
                    onClick = onPrimaryAction,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MohamedLoversPalette.GoldHighlight,
                        contentColor = Color(0xFF1A1408),
                    ),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        stringResource(Res.string.challenges_quran_continue_reading, page),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onPrimaryAction,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MohamedLoversPalette.GoldHighlight),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        stringResource(Res.string.khatma_goal_set_cta),
                        color = MohamedLoversPalette.GoldHighlight,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChallengesSectionHeader(titleRes: StringResource, completed: Int, total: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(titleRes),
            color = MohamedLoversPalette.GoldHighlight,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(
                Res.string.challenges_section_progress,
                completed.toArabicIndicDigits(),
                total.toArabicIndicDigits(),
            ),
            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f),
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun ChallengeListCard(card: ChallengeHubCard, modifier: Modifier = Modifier) {
    val snap = card.snapshot
    val done = snap.isComplete
  val inProgress = !done && snap.todayCount > 0
    val border = when {
        done -> BorderStroke(1.5.dp, MohamedLoversPalette.GoldHighlight)
        inProgress -> BorderStroke(1.dp, card.accent.copy(alpha = 0.5f))
        else -> BorderStroke(1.dp, card.accent.copy(alpha = 0.22f))
    }
    Surface(
        onClick = card.onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF101C33),
        border = border,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(card.accent.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(card.icon, null, tint = card.accent, modifier = Modifier.size(22.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(card.titleRes),
                        color = MohamedLoversPalette.GoldGlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (snap.streak > 0 && card.onStreakClick != null) {
                        Spacer(Modifier.height(4.dp))
                        ChallengeStreakChip(
                            streak = snap.streak,
                            color = card.accent,
                            onClick = card.onStreakClick,
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(
                    Res.string.challenges_card_progress,
                    snap.todayCount.toArabicIndicDigits(),
                    snap.dailyGoal.toArabicIndicDigits(),
                    snap.remaining.toArabicIndicDigits(),
                ),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.72f),
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { snap.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = card.accent,
                trackColor = Color.White.copy(alpha = 0.08f),
                strokeCap = StrokeCap.Round,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(
                    Res.string.challenges_card_community,
                    formatScoreArabicIndic(snap.communityToday),
                    formatScoreArabicIndic(snap.lifetimeTotal),
                ),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.45f),
                fontSize = 11.sp,
            )
            Spacer(Modifier.height(10.dp))
            ChallengeActionButton(
                done = done,
                inProgress = inProgress,
                onClick = card.onClick,
            )
        }
    }
}

@Composable
private fun ChallengeGridTile(card: ChallengeHubCard, modifier: Modifier = Modifier) {
    val snap = card.snapshot
    val done = snap.isComplete
    Surface(
        onClick = card.onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF101C33),
        border = if (done) {
            BorderStroke(1.5.dp, MohamedLoversPalette.GoldHighlight)
        } else {
            BorderStroke(1.dp, card.accent.copy(alpha = 0.25f))
        },
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
                CircularChallengeRing(
                    progress = snap.progressFraction,
                    color = card.accent,
                    modifier = Modifier.fillMaxWidth(),
                )
                Icon(card.icon, null, tint = card.accent, modifier = Modifier.size(26.dp))
                if (done) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(22.dp)
                            .background(MohamedLoversPalette.GoldHighlight, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF1A1408),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(card.titleRes),
                color = MohamedLoversPalette.GoldGlow,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${snap.todayCount.toArabicIndicDigits()}/${snap.dailyGoal.toArabicIndicDigits()}",
                color = card.accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun CircularChallengeRing(progress: Float, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(72.dp)) {
        val stroke = 5.dp.toPx()
        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            style = Stroke(width = stroke),
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * progress.coerceIn(0f, 1f),
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun ChallengeActionButton(done: Boolean, inProgress: Boolean, onClick: () -> Unit) {
    when {
        done -> {
            OutlinedButton(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MohamedLoversPalette.GoldHighlight),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(Icons.Default.Check, null, tint = MohamedLoversPalette.GoldHighlight, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(Res.string.challenges_action_done),
                    color = MohamedLoversPalette.GoldHighlight,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        inProgress -> {
            OutlinedButton(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MohamedLoversPalette.GoldHighlight),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    stringResource(Res.string.challenges_action_continue),
                    color = MohamedLoversPalette.GoldHighlight,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        else -> {
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MohamedLoversPalette.GoldHighlight,
                    contentColor = Color(0xFF1A1408),
                ),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(stringResource(Res.string.challenges_action_start), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun rememberChallengeHubCards(
    snapshots: Map<ChallengeType, ChallengeDailySnapshot>,
    albaqara: ChallengeDailySnapshot,
    callbacks: ChallengeHubCallbacks,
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
    val grid = listOf(albaqaraCard) + tasbih + tahleel
    return ChallengeHubCardLists(albaqaraCard, tasbih, tahleel, grid)
}

data class ChallengeHubCardLists(
    val albaqara: ChallengeHubCard,
    val tasbih: List<ChallengeHubCard>,
    val tahleel: List<ChallengeHubCard>,
    val grid: List<ChallengeHubCard>,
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
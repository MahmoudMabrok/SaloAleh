package tools.mo3ta.salo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.Achievement
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.recap_cta
import tools.mo3ta.salo.generated.resources.recap_personal_best
import tools.mo3ta.salo.generated.resources.recap_rank_label
import tools.mo3ta.salo.generated.resources.recap_taps_down
import tools.mo3ta.salo.generated.resources.recap_taps_up
import tools.mo3ta.salo.generated.resources.recap_top10_honor
import tools.mo3ta.salo.generated.resources.winners_barakah
import tools.mo3ta.salo.generated.resources.winners_subtitle
import tools.mo3ta.salo.generated.resources.winners_subtitle_few
import tools.mo3ta.salo.generated.resources.winners_title
import tools.mo3ta.salo.presentation.MohamedLoversLeaderboardEntry
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

/** Whether the post-round overlay should show the top-10 honor line (not rank &gt; 10). */
internal fun showRoundEndTop10Honor(achievement: Achievement.RankAchievement?): Boolean =
    achievement != null && achievement.rank in 1..10

@Composable
internal fun RoundEndResultsScreen(
    roundKey: String,
    winnersTop3: List<MohamedLoversLeaderboardEntry>,
    recapRank: Int,
    recapTotalPlayers: Int,
    isPersonalBest: Boolean,
    tapsDelta: Int,
    achievement: Achievement.RankAchievement?,
    onDismiss: () -> Unit,
    animatePodium: Boolean = true,
) {
    val showPodium = winnersTop3.size >= 3
    val showWinnersBlock = winnersTop3.isNotEmpty()
    val roundRangeLabel = roundKey.takeIf { it.isNotBlank() }?.let { formatCompetitionRoundRangeLabel(it) }
    val showTop10Honor = showRoundEndTop10Honor(achievement)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0F1235), MohamedLoversPalette.DeepBlue, Color(0xFF100830))
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showWinnersBlock) {
                Text(text = "🏆", fontSize = 52.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.winners_title),
                    color = MohamedLoversPalette.GoldGlow,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(
                        if (showPodium) Res.string.winners_subtitle else Res.string.winners_subtitle_few,
                    ),
                    color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.5f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                )
                if (!roundRangeLabel.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = roundRangeLabel,
                        color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.42f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(24.dp))
                if (showPodium) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        ResultPodiumColumn(entry = winnersTop3[1], rank = 2, barHeight = 60.dp, animatePodium = animatePodium)
                        Spacer(Modifier.width(8.dp))
                        ResultPodiumColumn(entry = winnersTop3[0], rank = 1, barHeight = 80.dp, animatePodium = animatePodium)
                        Spacer(Modifier.width(8.dp))
                        ResultPodiumColumn(entry = winnersTop3[2], rank = 3, barHeight = 44.dp, animatePodium = animatePodium)
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        winnersTop3.forEach { entry ->
                            ResultWinnerRow(entry = entry)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(Res.string.winners_barakah),
                    color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.45f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                )
            }

            if (recapRank > 0) {
                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = MohamedLoversPalette.GoldHighlight.copy(alpha = 0.15f))
                Spacer(Modifier.height(20.dp))
                Text(
                    text = stringResource(
                        Res.string.recap_rank_label,
                        recapRank.toArabicIndicDigits(),
                        recapTotalPlayers.toArabicIndicDigits(),
                    ),
                    color = MohamedLoversPalette.GoldGlow,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                )
                if (isPersonalBest) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(Res.string.recap_personal_best),
                        color = MohamedLoversPalette.GoldHighlight,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                    )
                }
                if (tapsDelta != 0) {
                    Spacer(Modifier.height(4.dp))
                    val absDelta = kotlin.math.abs(tapsDelta)
                    val deltaStr = if (tapsDelta > 0) {
                        stringResource(Res.string.recap_taps_up, absDelta)
                    } else {
                        stringResource(Res.string.recap_taps_down, absDelta)
                    }
                    Text(
                        text = deltaStr,
                        color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (showTop10Honor && achievement != null) {
                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = MohamedLoversPalette.GoldHighlight.copy(alpha = 0.15f))
                Spacer(Modifier.height(20.dp))
                val rankEmoji = when (achievement.rank) {
                    1 -> "🥇"; 2 -> "🥈"; 3 -> "🥉"; else -> "🏆"
                }
                Text(text = rankEmoji, fontSize = 40.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.recap_top10_honor),
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp,
                )
            }

            Spacer(Modifier.height(32.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MohamedLoversPalette.GoldHighlight,
                    contentColor = MohamedLoversPalette.DeepBlue,
                ),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    text = stringResource(Res.string.recap_cta),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ResultWinnerRow(entry: MohamedLoversLeaderboardEntry) {
    val rankColor = when (entry.rank) {
        1 -> MohamedLoversPalette.GoldHighlight
        2 -> MohamedLoversPalette.RankSilver
        3 -> MohamedLoversPalette.RankBronze
        else -> MohamedLoversPalette.GoldGlow
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = entry.rank.toArabicIndicDigits(),
            color = rankColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = entry.displayTag,
            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.75f),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = formatScoreArabicIndic(entry.totalCount),
            color = rankColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ResultPodiumColumn(
    entry: MohamedLoversLeaderboardEntry,
    rank: Int,
    barHeight: Dp,
    animatePodium: Boolean,
) {
    val rankColor = when (rank) {
        1 -> MohamedLoversPalette.GoldHighlight
        2 -> MohamedLoversPalette.RankSilver
        else -> MohamedLoversPalette.RankBronze
    }
    val avatarSize = if (rank == 1) 52.dp else 42.dp

    val scale = remember { Animatable(if (animatePodium) 0f else 1f) }
    LaunchedEffect(animatePodium) {
        if (!animatePodium) {
            scale.snapTo(1f)
            return@LaunchedEffect
        }
        val delay = when (rank) { 1 -> 200; 2 -> 400; else -> 600 }
        kotlinx.coroutines.delay(delay.toLong())
        scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.alpha(scale.value),
    ) {
        if (rank == 1) {
            Text(text = "👑", fontSize = 20.sp)
            Spacer(Modifier.height(2.dp))
        }
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(rankColor.copy(alpha = 0.9f), rankColor))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = rank.toArabicIndicDigits(),
                color = MohamedLoversPalette.DeepBlue,
                fontSize = if (rank == 1) 22.sp else 18.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = entry.displayTag,
            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.65f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(80.dp),
            textAlign = TextAlign.Center,
        )
        Text(
            text = formatScoreArabicIndic(entry.totalCount),
            color = rankColor,
            fontSize = if (rank == 1) 16.sp else 14.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(if (rank == 1) 84.dp else 76.dp)
                .height(barHeight)
                .background(
                    Brush.verticalGradient(
                        listOf(rankColor.copy(alpha = 0.3f), rankColor.copy(alpha = 0.06f))
                    ),
                    RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
                ),
            contentAlignment = Alignment.TopCenter,
        ) {
            Text(
                text = rank.toArabicIndicDigits(),
                color = rankColor.copy(alpha = 0.25f),
                fontSize = if (rank == 1) 32.sp else 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}
package tools.mo3ta.salo.ui.league

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.data.league.LeagueMembersLayout
import tools.mo3ta.salo.data.league.LeagueSeedRepository
import tools.mo3ta.salo.domain.league.LeagueMember
import tools.mo3ta.salo.domain.league.LeagueStanding
import tools.mo3ta.salo.domain.league.LeagueZone
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.league_detail_rank
import tools.mo3ta.salo.generated.resources.league_detail_score_weekly
import tools.mo3ta.salo.generated.resources.league_detail_you
import tools.mo3ta.salo.generated.resources.league_section_count
import tools.mo3ta.salo.generated.resources.league_zone_promotion
import tools.mo3ta.salo.generated.resources.league_zone_relegation
import tools.mo3ta.salo.generated.resources.league_zone_safe
import tools.mo3ta.salo.ui.components.LeaderboardFlagAvatar
import tools.mo3ta.salo.domain.maskCurrentRoundWeekScore
import tools.mo3ta.salo.ui.components.MohamedLoversFonts
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.components.RoundWeekScoreText
import tools.mo3ta.salo.ui.formatLongArabicIndicGrouped
import tools.mo3ta.salo.ui.toArabicIndicDigits

internal fun sectionHeaderUnion(vararg rects: Rect?): Rect? {
    val valid = rects.filterNotNull()
    if (valid.isEmpty()) return null
    var left = valid.first().left
    var top = valid.first().top
    var right = valid.first().right
    var bottom = valid.first().bottom
    for (r in valid.drop(1)) {
        left = minOf(left, r.left)
        top = minOf(top, r.top)
        right = maxOf(right, r.right)
        bottom = maxOf(bottom, r.bottom)
    }
    return Rect(left, top, right, bottom)
}

internal fun leagueZoneBuckets(
    standing: LeagueStanding,
): Map<LeagueZone, List<Pair<Int, LeagueMember>>> {
    val buckets = linkedMapOf(
        LeagueZone.Promotion to mutableListOf<Pair<Int, LeagueMember>>(),
        LeagueZone.Safe to mutableListOf(),
        LeagueZone.Relegation to mutableListOf(),
    )
    standing.members.forEachIndexed { index, member ->
        val rank = index + 1
        val zone = LeagueSeedRepository.zoneForRank(
            rank = rank,
            groupSize = standing.groupSize,
            promote = standing.promoteCount,
            relegate = standing.relegateCount,
        )
        buckets.getValue(zone).add(rank to member)
    }
    return buckets
}

@Composable
internal fun LeagueMembersSection(
    standing: LeagueStanding,
    layout: LeagueMembersLayout,
    roundScoreMaskActive: Boolean = false,
    expandedZones: Set<LeagueZone>,
    onToggleZone: (LeagueZone) -> Unit,
    highlightCoachYou: Boolean,
    selfRowModifier: Modifier = Modifier,
    onPromotionHeaderPositioned: (Rect) -> Unit = {},
    onSafeHeaderPositioned: (Rect) -> Unit = {},
    onRelegationHeaderPositioned: (Rect) -> Unit = {},
    onMemberClick: (rank: Int, member: LeagueMember, zone: LeagueZone) -> Unit,
) {
    val buckets = remember(standing) { leagueZoneBuckets(standing) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(
            Triple(LeagueZone.Promotion, onPromotionHeaderPositioned, Res.string.league_zone_promotion),
            Triple(LeagueZone.Safe, onSafeHeaderPositioned, Res.string.league_zone_safe),
            Triple(LeagueZone.Relegation, onRelegationHeaderPositioned, Res.string.league_zone_relegation),
        ).forEach { (zone, onHeaderPositioned, titleRes) ->
            val entries = buckets.getValue(zone)
            val expanded = expandedZones.contains(zone)
            LeagueZoneSectionBlock(
                zone = zone,
                title = stringResource(titleRes),
                entries = entries,
                expanded = expanded,
                layout = layout,
                roundScoreMaskActive = roundScoreMaskActive,
                headerModifier = Modifier.onGloballyPositioned { coords ->
                    onHeaderPositioned(coords.boundsInRoot())
                },
                onHeaderClick = { onToggleZone(zone) },
                highlightCoachYou = highlightCoachYou,
                selfRowModifier = selfRowModifier,
                onMemberClick = onMemberClick,
            )
        }
    }
}

@Composable
private fun LeagueZoneSectionBlock(
    zone: LeagueZone,
    title: String,
    entries: List<Pair<Int, LeagueMember>>,
    expanded: Boolean,
    layout: LeagueMembersLayout,
    roundScoreMaskActive: Boolean,
    headerModifier: Modifier,
    onHeaderClick: () -> Unit,
    highlightCoachYou: Boolean,
    selfRowModifier: Modifier,
    onMemberClick: (rank: Int, member: LeagueMember, zone: LeagueZone) -> Unit,
) {
    val accent = zoneAccentColor(zone)
    val countLabel = stringResource(
        Res.string.league_section_count,
        entries.size.toArabicIndicDigits(),
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = headerModifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.14f))
                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                .clickable(onClick = onHeaderClick)
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier
                    .size(width = 4.dp, height = 22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent.copy(alpha = 0.9f)),
            )
            Text(
                text = title,
                style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                color = MohamedLoversPalette.GoldGlow,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = countLabel,
                style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 11.sp),
                color = MohamedLoversPalette.GoldBase.copy(alpha = 0.8f),
            )
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = MohamedLoversPalette.GoldBase.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp),
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                when (layout) {
                    LeagueMembersLayout.LIST -> {
                        entries.forEach { (rank, member) ->
                            LeagueMemberListRow(
                                rank = rank,
                                member = member,
                                zone = zone,
                                roundScoreMaskActive = roundScoreMaskActive,
                                highlight = highlightCoachYou && member.isCurrentUser,
                                onClick = { onMemberClick(rank, member, zone) },
                                modifier = if (member.isCurrentUser) selfRowModifier else Modifier,
                            )
                        }
                    }
                    LeagueMembersLayout.GRID -> {
                        entries.chunked(2).forEach { rowMembers ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                rowMembers.forEach { (rank, member) ->
                                    LeagueMemberGridCard(
                                        rank = rank,
                                        member = member,
                                        zone = zone,
                                        roundScoreMaskActive = roundScoreMaskActive,
                                        highlight = highlightCoachYou && member.isCurrentUser,
                                        onClick = { onMemberClick(rank, member, zone) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .then(if (member.isCurrentUser) selfRowModifier else Modifier),
                                    )
                                }
                                if (rowMembers.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun LeagueMemberListRow(
    rank: Int,
    member: LeagueMember,
    zone: LeagueZone,
    roundScoreMaskActive: Boolean = false,
    highlight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val maskScore = maskCurrentRoundWeekScore(roundScoreMaskActive, member.isCurrentUser)
    val chrome = leagueRowChrome(zone, member.isCurrentUser || highlight)
    val name = if (member.isCurrentUser) {
        stringResource(Res.string.league_detail_you)
    } else {
        member.displayName
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(chrome.background)
            .border(chrome.borderWidth, chrome.borderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.league_detail_rank, rank.toArabicIndicDigits()),
            style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 13.sp, fontWeight = FontWeight.W600),
            color = MohamedLoversPalette.GoldHighlight,
        )
        LeaderboardFlagAvatar(
            countryCode = member.countryCode,
            size = 30.dp,
            highlightBorder = if (member.isCurrentUser) {
                MohamedLoversPalette.GoldHighlight.copy(alpha = 0.5f)
            } else {
                MohamedLoversPalette.GoldBase.copy(alpha = 0f)
            },
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = name,
                style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 12.sp),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.95f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (maskScore) {
                RoundWeekScoreText(
                    scoreText = "",
                    masked = true,
                    style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 10.sp),
                )
            } else {
                Text(
                    text = stringResource(
                        Res.string.league_detail_score_weekly,
                        formatLongArabicIndicGrouped(member.weeklyScore.toLong()),
                    ),
                    style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 10.sp),
                    color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f),
                    modifier = Modifier.testTag("league_member_weekly_score"),
                )
            }
        }
    }
}

@Composable
private fun LeagueMemberGridCard(
    rank: Int,
    member: LeagueMember,
    zone: LeagueZone,
    roundScoreMaskActive: Boolean = false,
    highlight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val maskScore = maskCurrentRoundWeekScore(roundScoreMaskActive, member.isCurrentUser)
    val chrome = leagueRowChrome(zone, member.isCurrentUser || highlight)
    val name = if (member.isCurrentUser) {
        stringResource(Res.string.league_detail_you)
    } else {
        member.displayName
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(chrome.background)
            .border(chrome.borderWidth, chrome.borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(Res.string.league_detail_rank, rank.toArabicIndicDigits()),
            modifier = Modifier.fillMaxWidth(),
            style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = MohamedLoversPalette.GoldHighlight,
        )
        LeaderboardFlagAvatar(countryCode = member.countryCode, size = 36.dp)
        Text(
            text = name,
            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 11.sp),
            color = MohamedLoversPalette.GoldGlow,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        RoundWeekScoreText(
            scoreText = formatLongArabicIndicGrouped(member.weeklyScore.toLong()),
            masked = maskScore,
            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 10.sp),
            color = MohamedLoversPalette.GoldBase.copy(alpha = 0.8f),
        )
    }
}

private fun zoneAccentColor(zone: LeagueZone) = when (zone) {
    LeagueZone.Promotion -> LeaguePromotionGreen
    LeagueZone.Safe -> MohamedLoversPalette.GoldBase.copy(alpha = 0.65f)
    LeagueZone.Relegation -> LeagueRelegationRed
}
package tools.mo3ta.salo.ui.league

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import tools.mo3ta.salo.generated.resources.league_zone_relegation
import tools.mo3ta.salo.generated.resources.league_zone_safe
import tools.mo3ta.salo.ui.components.LeaderboardFlagAvatar
import tools.mo3ta.salo.ui.components.MohamedLoversFonts
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.formatLongArabicIndicGrouped
import tools.mo3ta.salo.ui.toArabicIndicDigits
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height

@Composable
internal fun LeagueMembersSection(
    standing: LeagueStanding,
    layout: LeagueMembersLayout,
    highlightCoachZones: Boolean,
    highlightCoachYou: Boolean,
    onMemberClick: (rank: Int, member: LeagueMember, zone: LeagueZone) -> Unit,
) {
    when (layout) {
        LeagueMembersLayout.LIST -> LeagueMembersList(
            standing = standing,
            highlightCoachZones = highlightCoachZones,
            highlightCoachYou = highlightCoachYou,
            onMemberClick = onMemberClick,
        )
        LeagueMembersLayout.GRID -> LeagueMembersGrid(
            standing = standing,
            highlightCoachYou = highlightCoachYou,
            onMemberClick = onMemberClick,
        )
    }
}

@Composable
private fun LeagueMembersList(
    standing: LeagueStanding,
    highlightCoachZones: Boolean,
    highlightCoachYou: Boolean,
    onMemberClick: (rank: Int, member: LeagueMember, zone: LeagueZone) -> Unit,
) {
    val promoteEnd = standing.promoteCount
    val relegateStart = standing.groupSize - standing.relegateCount + 1
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        standing.members.forEachIndexed { index, member ->
            val rank = index + 1
            val zone = LeagueSeedRepository.zoneForRank(
                rank = rank,
                groupSize = standing.groupSize,
                promote = standing.promoteCount,
                relegate = standing.relegateCount,
            )
            if (rank == relegateStart) {
                LeagueZoneSeparator(label = stringResource(Res.string.league_zone_relegation))
            }
            if (rank == promoteEnd + 1) {
                LeagueZoneSeparator(
                    label = stringResource(Res.string.league_zone_safe),
                    highlight = highlightCoachZones,
                )
            }
            LeagueMemberListRow(
                rank = rank,
                member = member,
                zone = zone,
                highlight = (highlightCoachYou && member.isCurrentUser),
                onClick = { onMemberClick(rank, member, zone) },
            )
        }
    }
}

@Composable
private fun LeagueMembersGrid(
    standing: LeagueStanding,
    highlightCoachYou: Boolean,
    onMemberClick: (rank: Int, member: LeagueMember, zone: LeagueZone) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        standing.members.chunked(2).forEachIndexed { rowIndex, rowMembers ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowMembers.forEachIndexed { colIndex, member ->
                    val rank = rowIndex * 2 + colIndex + 1
                    val zone = LeagueSeedRepository.zoneForRank(
                        rank = rank,
                        groupSize = standing.groupSize,
                        promote = standing.promoteCount,
                        relegate = standing.relegateCount,
                    )
                    LeagueMemberGridCard(
                        rank = rank,
                        member = member,
                        zone = zone,
                        highlight = highlightCoachYou && member.isCurrentUser,
                        onClick = { onMemberClick(rank, member, zone) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (rowMembers.size == 1) {
                    Spacer(Modifier.weight(1f))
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
    highlight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chrome = leagueRowChrome(zone, member.isCurrentUser || highlight)
    val name = if (member.isCurrentUser) {
        stringResource(Res.string.league_detail_you)
    } else {
        member.displayName
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(chrome.background)
            .border(chrome.borderWidth, chrome.borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(Res.string.league_detail_rank, rank.toArabicIndicDigits()),
            style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 14.sp, fontWeight = FontWeight.W600),
            color = MohamedLoversPalette.GoldHighlight,
        )
        LeaderboardFlagAvatar(
            countryCode = member.countryCode,
            size = 34.dp,
            highlightBorder = if (member.isCurrentUser) MohamedLoversPalette.GoldHighlight.copy(alpha = 0.5f) else MohamedLoversPalette.GoldBase.copy(alpha = 0f),
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = name,
                style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 13.sp),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.95f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(
                    Res.string.league_detail_score_weekly,
                    formatLongArabicIndicGrouped(member.weeklyScore.toLong()),
                ),
                style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 11.sp),
                color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f),
            )
        }
    }
}

@Composable
private fun LeagueMemberGridCard(
    rank: Int,
    member: LeagueMember,
    zone: LeagueZone,
    highlight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chrome = leagueRowChrome(zone, member.isCurrentUser || highlight)
    val name = if (member.isCurrentUser) {
        stringResource(Res.string.league_detail_you)
    } else {
        member.displayName
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(chrome.background)
            .border(chrome.borderWidth, chrome.borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(Res.string.league_detail_rank, rank.toArabicIndicDigits()),
                modifier = Modifier.align(Alignment.TopStart),
                style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 12.sp, fontWeight = FontWeight.Bold),
                color = MohamedLoversPalette.GoldHighlight,
            )
        }
        LeaderboardFlagAvatar(countryCode = member.countryCode, size = 40.dp)
        Text(
            text = name,
            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 12.sp),
            color = MohamedLoversPalette.GoldGlow,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = formatLongArabicIndicGrouped(member.weeklyScore.toLong()),
            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 11.sp),
            color = MohamedLoversPalette.GoldBase.copy(alpha = 0.8f),
        )
    }
}

@Composable
internal fun LeagueZoneSeparator(label: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (highlight) {
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .border(2.dp, MohamedLoversPalette.GoldHighlight, RoundedCornerShape(8.dp))
                        .padding(4.dp)
                } else {
                    Modifier.padding(vertical = 4.dp)
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(MohamedLoversPalette.GoldBase.copy(alpha = 0.35f)),
        )
        Text(
            text = label,
            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 10.sp),
            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.55f),
        )
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(MohamedLoversPalette.GoldBase.copy(alpha = 0.35f)),
        )
    }
}
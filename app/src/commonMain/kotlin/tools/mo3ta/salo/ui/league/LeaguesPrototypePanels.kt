package tools.mo3ta.salo.ui.league

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tools.mo3ta.salo.data.league.LeagueSeedRepository
import tools.mo3ta.salo.presentation.MohamedLoversLeaderboardEntry
import tools.mo3ta.salo.ui.components.LeaderboardCard
import tools.mo3ta.salo.ui.components.MohamedLoversInfoSheetHeader

/**
 * Robolectric snapshot body: league card coexisting with the global leaderboard block.
 */
@Composable
internal fun LeaguesInfoSheetCoexistencePanel(modifier: Modifier = Modifier) {
    val standing = LeagueSeedRepository.sampleStanding()
    val top10 = (1..5).map { rank ->
        MohamedLoversLeaderboardEntry(
            rank = rank,
            displayTag = "EG • لاعب $rank",
            totalCount = 20_000 - rank * 1_000,
            isCurrentUser = false,
            uid = "uid$rank",
        )
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MohamedLoversInfoSheetHeader()
        LeagueSummaryCard(standing = standing, onOpenDetail = {})
        LeaderboardCard(
            topPlayers = top10,
            selfEntry = MohamedLoversLeaderboardEntry(
                rank = 37,
                displayTag = "EG • أنا",
                totalCount = 1_234,
                isCurrentUser = true,
                uid = "me",
            ),
            selfInTop = false,
            isDaily = false,
            isSwitching = false,
            onToggleLeaderboardType = {},
            isPremium = true,
        )
    }
}

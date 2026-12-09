package tools.mo3ta.salo.ui.league

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.data.league.LeagueIntroStore
import tools.mo3ta.salo.data.league.LeagueLayoutStore
import tools.mo3ta.salo.data.league.LeagueMembersLayout
import tools.mo3ta.salo.domain.league.LeagueMember
import tools.mo3ta.salo.domain.league.LeagueStanding
import tools.mo3ta.salo.domain.league.LeagueZone
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.league_detail_legend_promotion
import tools.mo3ta.salo.generated.resources.league_detail_legend_relegation
import tools.mo3ta.salo.generated.resources.league_detail_legend_safe
import tools.mo3ta.salo.generated.resources.league_detail_subtitle
import tools.mo3ta.salo.generated.resources.league_detail_title
import tools.mo3ta.salo.generated.resources.league_layout_grid
import tools.mo3ta.salo.generated.resources.league_layout_list
import tools.mo3ta.salo.ui.components.MohamedLoversFonts
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.components.MohamedLoversSkyBackground
import tools.mo3ta.salo.ui.toArabicIndicDigits

/** For Robolectric only: scroll list to bottom after first layout. */
enum class LeagueDetailInitialScroll {
    Top,
    Bottom,
}

/** Robolectric overrides — null uses live stores / defaults. */
data class LeagueDetailScreenshotOptions(
    val layout: LeagueMembersLayout? = null,
    val coachMarkStep: Int? = null,
    val showInfoDialog: Boolean = false,
)

@Composable
fun LeagueDetailScreen(
    standing: LeagueStanding,
    onBack: () -> Unit,
    introStore: LeagueIntroStore? = null,
    layoutStore: LeagueLayoutStore? = null,
    forceCoachMarkReplay: Boolean = false,
    onCoachMarkReplayConsumed: () -> Unit = {},
    initialScroll: LeagueDetailInitialScroll = LeagueDetailInitialScroll.Top,
    screenshotOptions: LeagueDetailScreenshotOptions? = null,
) {
    var layout by remember(layoutStore, screenshotOptions?.layout) {
        mutableStateOf(screenshotOptions?.layout ?: layoutStore?.layout ?: LeagueMembersLayout.LIST)
    }
    var showInfo by remember { mutableStateOf(screenshotOptions?.showInfoDialog == true) }
    var coachStep by remember { mutableIntStateOf(-1) }
    var showCoach by remember { mutableStateOf(false) }
    var selectedMember by remember { mutableStateOf<Triple<Int, LeagueMember, LeagueZone>?>(null) }
    var tierBounds by remember { mutableStateOf<Rect?>(null) }
    var zonesBounds by remember { mutableStateOf<Rect?>(null) }
    var selfRowBounds by remember { mutableStateOf<Rect?>(null) }
    var infoBounds by remember { mutableStateOf<Rect?>(null) }

    LaunchedEffect(introStore, forceCoachMarkReplay, screenshotOptions?.coachMarkStep) {
        when {
            screenshotOptions?.coachMarkStep != null -> {
                showCoach = true
                coachStep = screenshotOptions.coachMarkStep
            }
            forceCoachMarkReplay -> {
                showCoach = true
                coachStep = 0
                onCoachMarkReplayConsumed()
            }
            introStore != null && !introStore.coachMarkSeen -> {
                delay(300)
                showCoach = true
                coachStep = 0
            }
        }
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(initialScroll, standing.members.size) {
        if (initialScroll == LeagueDetailInitialScroll.Bottom) {
            delay(350)
            scrollState.scrollTo(scrollState.maxValue)
        }
    }

    LaunchedEffect(showCoach, coachStep) {
        if (showCoach && coachStep == 2) {
            val meIndex = standing.members.indexOfFirst { it.isCurrentUser }
            if (meIndex >= 0 && layout == LeagueMembersLayout.LIST) {
                delay(200)
                val approximate = (meIndex * 56).coerceAtMost(scrollState.maxValue)
                scrollState.scrollTo(approximate)
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        MohamedLoversSkyBackground(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            LeagueDetailTopBar(
                onBack = onBack,
                layout = layout,
                infoModifier = Modifier.onGloballyPositioned { infoBounds = it.boundsInRoot() },
                onToggleLayout = {
                    layout = if (layout == LeagueMembersLayout.LIST) {
                        LeagueMembersLayout.GRID
                    } else {
                        LeagueMembersLayout.LIST
                    }
                    layoutStore?.layout = layout
                },
                onInfo = { showInfo = true },
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .testTag("league_detail_scroll")
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.league_detail_title),
                            style = TextStyle(fontFamily = MohamedLoversFonts.display, fontSize = 20.sp),
                            color = MohamedLoversPalette.GoldHighlight,
                        )
                        Text(
                            text = stringResource(Res.string.league_detail_subtitle),
                            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 12.sp),
                            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.6f),
                        )
                    }
                    LeagueTierChip(
                        tier = standing.tier,
                        modifier = Modifier.onGloballyPositioned { tierBounds = it.boundsInRoot() },
                    )
                }
                LeagueZoneLegend(
                    standing = standing,
                    modifier = Modifier.onGloballyPositioned { zonesBounds = it.boundsInRoot() },
                )
                LeagueMembersSection(
                    standing = standing,
                    layout = layout,
                    highlightCoachYou = showCoach && coachStep == 2,
                    selfRowModifier = Modifier.onGloballyPositioned { selfRowBounds = it.boundsInRoot() },
                    onMemberClick = { rank, member, zone ->
                        if (!showCoach) selectedMember = Triple(rank, member, zone)
                    },
                )
                Spacer(Modifier.height(24.dp))
            }
        }

        if (showCoach && coachStep in 0..3) {
            val target = when (coachStep) {
                0 -> tierBounds
                1 -> zonesBounds
                2 -> selfRowBounds
                else -> infoBounds
            }
            LeagueCoachMarkOverlay(
                step = coachStep,
                targetBounds = target,
                onNext = { coachStep += 1 },
                onDone = {
                    showCoach = false
                    coachStep = -1
                    introStore?.coachMarkSeen = true
                },
                onSkip = {
                    showCoach = false
                    coachStep = -1
                    introStore?.coachMarkSeen = true
                },
                modifier = Modifier.testTag("league_coach_overlay"),
            )
        }
    }

    if (showInfo) {
        LeagueInfoDialog(
            promoteCount = standing.promoteCount,
            relegateCount = standing.relegateCount,
            onDismiss = { showInfo = false },
            onReplayCoachMark = if (introStore != null) {
                {
                    introStore.resetCoachMark()
                    showCoach = true
                    coachStep = 0
                }
            } else {
                null
            },
        )
    }

    selectedMember?.let { (rank, member, zone) ->
        LeagueMemberDetailDialog(
            rank = rank,
            member = member,
            zone = zone,
            onDismiss = { selectedMember = null },
        )
    }
}

@Composable
private fun LeagueDetailTopBar(
    onBack: () -> Unit,
    layout: LeagueMembersLayout,
    infoModifier: Modifier = Modifier,
    onToggleLayout: () -> Unit,
    onInfo: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = MohamedLoversPalette.GoldGlow,
            )
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onToggleLayout) {
            Icon(
                imageVector = if (layout == LeagueMembersLayout.LIST) Icons.Default.GridView else Icons.Default.ViewList,
                contentDescription = if (layout == LeagueMembersLayout.LIST) {
                    stringResource(Res.string.league_layout_grid)
                } else {
                    stringResource(Res.string.league_layout_list)
                },
                tint = MohamedLoversPalette.GoldBase,
            )
        }
        IconButton(
            onClick = onInfo,
            modifier = infoModifier,
        ) {
            Text(
                text = "ⓘ",
                style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                color = MohamedLoversPalette.GoldHighlight,
            )
        }
    }
}

@Composable
private fun LeagueZoneLegend(standing: LeagueStanding, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MohamedLoversPalette.GoldGlow.copy(alpha = 0.04f))
            .border(1.dp, MohamedLoversPalette.GoldBase.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        LegendLine(
            color = LeaguePromotionGreen,
            text = stringResource(
                Res.string.league_detail_legend_promotion,
                standing.promoteCount.toArabicIndicDigits(),
            ),
        )
        LegendLine(
            color = MohamedLoversPalette.GoldBase.copy(alpha = 0.5f),
            text = stringResource(Res.string.league_detail_legend_safe),
        )
        LegendLine(
            color = LeagueRelegationRed,
            text = stringResource(
                Res.string.league_detail_legend_relegation,
                standing.relegateCount.toArabicIndicDigits(),
            ),
        )
    }
}

@Composable
private fun LegendLine(color: androidx.compose.ui.graphics.Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier
                .size(width = 24.dp, height = 8.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color.copy(alpha = 0.85f)),
        )
        Text(
            text = text,
            style = TextStyle(fontFamily = MohamedLoversFonts.arabic, fontSize = 11.sp),
            color = MohamedLoversPalette.GoldGlow.copy(alpha = 0.85f),
        )
    }
}
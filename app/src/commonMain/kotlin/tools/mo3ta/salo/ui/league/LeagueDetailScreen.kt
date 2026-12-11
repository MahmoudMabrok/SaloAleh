package tools.mo3ta.salo.ui.league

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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import tools.mo3ta.salo.generated.resources.league_detail_title
import tools.mo3ta.salo.generated.resources.league_layout_grid
import tools.mo3ta.salo.generated.resources.league_layout_list
import tools.mo3ta.salo.ui.components.MohamedLoversFonts
import tools.mo3ta.salo.ui.components.MohamedLoversPalette
import tools.mo3ta.salo.ui.components.RoundScoreMaskBanner
import tools.mo3ta.salo.ui.components.MohamedLoversSkyBackground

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
    /** When set, overrides default auto-expand of the user's zone only. */
    val pinnedExpandedZones: Set<LeagueZone>? = null,
)

@Composable
fun LeagueDetailScreen(
    standing: LeagueStanding,
    onBack: () -> Unit,
    roundScoreMaskActive: Boolean = false,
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
    var promoHeaderBounds by remember { mutableStateOf<Rect?>(null) }
    var safeHeaderBounds by remember { mutableStateOf<Rect?>(null) }
    var relegateHeaderBounds by remember { mutableStateOf<Rect?>(null) }
    var selfRowBounds by remember { mutableStateOf<Rect?>(null) }
    var infoBounds by remember { mutableStateOf<Rect?>(null) }

    val sectionHeadersBounds by remember {
        derivedStateOf {
            sectionHeaderUnion(promoHeaderBounds, safeHeaderBounds, relegateHeaderBounds)
        }
    }

    val userZone = standing.zone
    var expandedZones by remember(standing, screenshotOptions?.pinnedExpandedZones) {
        val initial = screenshotOptions?.pinnedExpandedZones ?: setOf(userZone)
        mutableStateOf(initial)
    }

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
    LaunchedEffect(initialScroll, standing.members.size, expandedZones) {
        delay(450)
        when (initialScroll) {
            LeagueDetailInitialScroll.Bottom -> scrollState.scrollTo(scrollState.maxValue)
            LeagueDetailInitialScroll.Top -> {
                val meIndex = standing.members.indexOfFirst { it.isCurrentUser }
                if (meIndex < 0 || !expandedZones.contains(userZone)) return@LaunchedEffect
                val sectionHeaderPx = 40
                val rowPx = 46
                val promoHeader = sectionHeaderPx
                val promoBody = if (expandedZones.contains(LeagueZone.Promotion)) {
                    standing.promoteCount * rowPx
                } else {
                    0
                }
                val safeHeader = sectionHeaderPx
                val rankInSafe = (standing.myRank - standing.promoteCount).coerceAtLeast(0)
                val safeOffset = promoHeader + promoBody + safeHeader + rankInSafe * rowPx - rowPx * 2
                scrollState.scrollTo(safeOffset.coerceIn(0, scrollState.maxValue))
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = MohamedLoversPalette.GoldGlow,
                    )
                }
                Text(
                    text = stringResource(Res.string.league_detail_title),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    style = TextStyle(
                        fontFamily = MohamedLoversFonts.display,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MohamedLoversPalette.GoldHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                LeagueTierChip(
                    tier = standing.tier,
                    modifier = Modifier.onGloballyPositioned { tierBounds = it.boundsInRoot() },
                )
                IconButton(onClick = {
                    layout = if (layout == LeagueMembersLayout.LIST) {
                        LeagueMembersLayout.GRID
                    } else {
                        LeagueMembersLayout.LIST
                    }
                    layoutStore?.layout = layout
                }) {
                    Icon(
                        imageVector = if (layout == LeagueMembersLayout.LIST) {
                            Icons.Default.GridView
                        } else {
                            Icons.Default.ViewList
                        },
                        contentDescription = if (layout == LeagueMembersLayout.LIST) {
                            stringResource(Res.string.league_layout_grid)
                        } else {
                            stringResource(Res.string.league_layout_list)
                        },
                        tint = MohamedLoversPalette.GoldBase,
                    )
                }
                IconButton(
                    onClick = { showInfo = true },
                    modifier = Modifier.onGloballyPositioned { infoBounds = it.boundsInRoot() },
                ) {
                    Text(
                        text = "ⓘ",
                        style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                        color = MohamedLoversPalette.GoldHighlight,
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .testTag("league_detail_scroll")
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (roundScoreMaskActive) {
                    RoundScoreMaskBanner()
                }
                LeagueMembersSection(
                    standing = standing,
                    layout = layout,
                    roundScoreMaskActive = roundScoreMaskActive,
                    expandedZones = expandedZones,
                    onToggleZone = { zone ->
                        expandedZones = if (expandedZones.contains(zone)) {
                            expandedZones - zone
                        } else {
                            expandedZones + zone
                        }
                    },
                    highlightCoachYou = showCoach && coachStep == 2,
                    selfRowModifier = Modifier.onGloballyPositioned { selfRowBounds = it.boundsInRoot() },
                    onPromotionHeaderPositioned = { promoHeaderBounds = it },
                    onSafeHeaderPositioned = { safeHeaderBounds = it },
                    onRelegationHeaderPositioned = { relegateHeaderBounds = it },
                    onMemberClick = { rank, member, zone ->
                        if (!showCoach) selectedMember = Triple(rank, member, zone)
                    },
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        if (showCoach && coachStep in 0..3) {
            val target = when (coachStep) {
                0 -> tierBounds
                1 -> sectionHeadersBounds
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
            standing = standing,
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
            roundScoreMaskActive = roundScoreMaskActive,
            onDismiss = { selectedMember = null },
        )
    }
}
package tools.mo3ta.salo.presentation

import com.russhwolf.settings.MapSettings
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore
import tools.mo3ta.salo.data.engagement.ChallengeBadgeStore
import tools.mo3ta.salo.data.engagement.EngagementStore
import tools.mo3ta.salo.data.engagement.OsmaBadgeCoordinator
import tools.mo3ta.salo.data.engagement.OsmaBadgeStore
import tools.mo3ta.salo.data.engagement.RoundStreakStore
import tools.mo3ta.salo.data.quran.KhatmaStore

fun testOsmaBadgeCoordinator(
    engagementStore: EngagementStore = EngagementStore(MapSettings()),
    roundStreakStore: RoundStreakStore = RoundStreakStore(MapSettings()),
    challengeBadgeStore: ChallengeBadgeStore = ChallengeBadgeStore(MapSettings()),
): OsmaBadgeCoordinator = OsmaBadgeCoordinator(
    osmaBadgeStore = OsmaBadgeStore(MapSettings()),
    roundStreakStore = roundStreakStore,
    challengeBadgeStore = challengeBadgeStore,
    engagementStore = engagementStore,
    khatmaStore = KhatmaStore(MapSettings()),
    alBaqaraChallengeStore = AlBaqaraChallengeStore(MapSettings()),
)
package tools.mo3ta.salo.presentation

import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.datetime.Instant
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import tools.mo3ta.salo.data.billing.PremiumStore
import tools.mo3ta.salo.data.country.CountryCodeProvider
import tools.mo3ta.salo.data.engagement.DailyGoalHapticFeedback
import tools.mo3ta.salo.data.engagement.DailyGoalStore
import tools.mo3ta.salo.data.engagement.EngagementStore
import tools.mo3ta.salo.data.engagement.RoundStreakStore
import tools.mo3ta.salo.data.hadith.DailyHadithStore
import tools.mo3ta.salo.data.heart.HeartStore
import tools.mo3ta.salo.data.notification.NotificationSettingsStore
import tools.mo3ta.salo.data.roundresults.RoundResultsRemote
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.data.time.NetworkTimeProvider
import tools.mo3ta.salo.domain.FakeMohamedLoversFirebaseApi
import tools.mo3ta.salo.domain.MohamedLoversCompetitionWindow
import tools.mo3ta.salo.domain.RoundScoreMaskGate
import tools.mo3ta.salo.domain.MohamedLoversRepository
import tools.mo3ta.salo.domain.RoundResultsSnapshot
import tools.mo3ta.salo.domain.RoundResultsTopEntry
import tools.mo3ta.salo.domain.UserAchievement

@OptIn(ExperimentalCoroutinesApi::class)
class MohamedLoversViewModelRoundResultsTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

  private class MutableClockProvider(
        var window: MohamedLoversCompetitionWindow,
    ) : NetworkTimeProvider {
        override fun prime() {}
        override fun getCompetitionWindow() = window
    }

    private class FakeRoundResultsRemote : RoundResultsRemote {
        var snapshot: RoundResultsSnapshot? = null
        var fetchCount = 0
        override suspend fun fetchLatest(): RoundResultsSnapshot {
            fetchCount++
            return snapshot ?: throw IllegalStateException("no snapshot")
        }
    }

    private fun buildViewModel(
        provider: MutableClockProvider,
        remote: FakeRoundResultsRemote,
        fakeApi: FakeMohamedLoversFirebaseApi = FakeMohamedLoversFirebaseApi(),
    ): MohamedLoversViewModel {
        val sessionStore = MohamedLoversSessionStore(MapSettings())
        val dailyGoalStore = DailyGoalStore(MapSettings())
        val settingsStore = NotificationSettingsStore(MapSettings())
        return buildViewModel(provider, remote, fakeApi, sessionStore, dailyGoalStore, settingsStore)
    }

    private fun buildViewModel(
        provider: MutableClockProvider,
        remote: FakeRoundResultsRemote,
        fakeApi: FakeMohamedLoversFirebaseApi,
        sessionStore: MohamedLoversSessionStore,
        dailyGoalStore: DailyGoalStore,
        settingsStore: NotificationSettingsStore,
    ): MohamedLoversViewModel {
        val repo = MohamedLoversRepository(
            fakeApi,
            provider,
            sessionStore,
            object : CountryCodeProvider { override fun get() = "EG" },
            PremiumStore(MapSettings()),
            remote,
        )
        return MohamedLoversViewModel(
            repository = repo,
            engagementStore = EngagementStore(MapSettings()),
            hadithStore = DailyHadithStore(MapSettings()),
            dailyGoalStore = dailyGoalStore,
            dailyGoalHaptic = DailyGoalHapticFeedback(settingsStore, dailyGoalStore),
            roundStreakStore = RoundStreakStore(MapSettings()),
            settingsStore = settingsStore,
            sessionStore = sessionStore,
            premiumStore = PremiumStore(MapSettings()),
            heartStore = HeartStore(MapSettings()),
            osmaBadgeCoordinator = testOsmaBadgeCoordinator(),
            leaguesFeatureGate = testLeaguesFeatureGate(),
            leagueRepository = testLeagueRepository(),
            roundScoreMaskGate = RoundScoreMaskGate(provider),
            startTimers = false,
        )
    }

    @Test
    fun dec_11_2026_friday_1701_empty_new_round_with_stale_latest_json() = runTest {
        val provider = MutableClockProvider(
            MohamedLoversCompetitionWindow(
                networkNow = Instant.parse("2026-12-11T15:01:00Z"),
                roundKey = "2026-12-18",
                roundEnd = Instant.parse("2026-12-18T15:00:00Z"),
            ),
        )
        val remote = FakeRoundResultsRemote()
        remote.snapshot = RoundResultsSnapshot(round = "2026-11-27")
        val vm = buildViewModel(provider, remote)
        advanceTimeBy(1)
        assertEquals("2026-12-18", vm.state.value.roundKey)
        assertEquals(0, vm.state.value.roundTotal)
        assertEquals(0, vm.state.value.roundPlayerCount)
        assertEquals(0, vm.state.value.roundCompetitionScore)
        assertFalse(vm.state.value.isLoading)
        assertFalse(vm.state.value.showRoundEndResults)
        assertTrue(vm.state.value.showNewRoundLeaderboardEmpty)
        assertFalse(vm.state.value.roundScoreMaskActive)
    }

    @Test
    fun at_friday_1701_active_round_does_not_wait_for_results() = runTest {
        val provider = MutableClockProvider(
            MohamedLoversCompetitionWindow(
                networkNow = Instant.parse("2026-11-06T15:01:00Z"),
                roundKey = "2026-11-13",
                roundEnd = Instant.parse("2026-11-13T15:00:00Z"),
            ),
        )
        val remote = FakeRoundResultsRemote()
        remote.snapshot = RoundResultsSnapshot(round = "2026-10-30")
        val vm = buildViewModel(provider, remote)
        advanceTimeBy(1)
        assertEquals("2026-11-13", vm.state.value.roundKey)
        assertFalse(vm.state.value.showRoundEndResults)
        assertTrue(vm.state.value.canCount)
        assertFalse(vm.state.value.isLoading)
        assertEquals(0, vm.state.value.roundCompetitionScore)
        assertTrue(vm.state.value.showNewRoundLeaderboardEmpty)
        assertEquals(0, vm.state.value.selfEntry?.totalCount)
        repeat(5) { vm.onCountClick() }
        assertEquals(5, vm.state.value.roundCompetitionScore)
        assertEquals(5, vm.state.value.selfEntry?.totalCount)
    }

    @Test
    fun round_boundary_refresh_does_not_block_on_loading_spinner() = runTest {
        val provider = MutableClockProvider(
            MohamedLoversCompetitionWindow(
                networkNow = Instant.parse("2026-11-06T14:58:00Z"),
                roundKey = "2026-11-06",
                roundEnd = Instant.parse("2026-11-06T15:00:00Z"),
            ),
        )
        val remote = FakeRoundResultsRemote()
        remote.snapshot = RoundResultsSnapshot(round = "2026-10-30")
        val vm = buildViewModel(provider, remote)
        advanceTimeBy(1)
        assertFalse(vm.state.value.isLoading)
        provider.window = MohamedLoversCompetitionWindow(
            networkNow = Instant.parse("2026-11-06T15:01:00Z"),
            roundKey = "2026-11-13",
            roundEnd = Instant.parse("2026-11-13T15:00:00Z"),
        )
        vm.refresh()
        advanceTimeBy(1)
        assertFalse(vm.state.value.isLoading)
        assertEquals("2026-11-13", vm.state.value.roundKey)
        assertTrue(vm.state.value.showNewRoundLeaderboardEmpty)
    }

    @Test
    fun shows_overlay_once_when_results_publish_after_close() = runTest {
        val provider = MutableClockProvider(
            MohamedLoversCompetitionWindow(
                networkNow = Instant.parse("2026-11-06T16:30:00Z"),
                roundKey = "2026-11-13",
                roundEnd = Instant.parse("2026-11-13T15:00:00Z"),
            ),
        )
        val remote = FakeRoundResultsRemote()
        remote.snapshot = RoundResultsSnapshot(
            round = "2026-11-06",
            playerCount = 120,
            top10 = listOf(
                RoundResultsTopEntry(rank = 1, name = "أ", total = 10),
                RoundResultsTopEntry(rank = 2, name = "ب", total = 9),
                RoundResultsTopEntry(rank = 3, name = "ج", total = 8),
            ),
        )
        val fakeApi = FakeMohamedLoversFirebaseApi()
        val sessionStore = MohamedLoversSessionStore(MapSettings())
        val dailyGoalStore = DailyGoalStore(MapSettings())
        val settingsStore = NotificationSettingsStore(MapSettings())
        val vm = buildViewModel(provider, remote, fakeApi, sessionStore, dailyGoalStore, settingsStore)
        advanceTimeBy(1)
        assertTrue(vm.state.value.showRoundEndResults)
        assertEquals("2026-11-06", vm.state.value.roundResultsOverlayRound)
        assertEquals("2026-11-06", sessionStore.getRoundResultsSeenRound())
        vm.dismissRoundEndResults()
        assertFalse(vm.state.value.showRoundEndResults)
        remote.fetchCount = 0
        vm.onAppResumed()
        advanceTimeBy(1)
        assertFalse(vm.state.value.showRoundEndResults)
    }

    @Test
    fun recap_rank_comes_from_achievement_for_closed_round() = runTest {
        val provider = MutableClockProvider(
            MohamedLoversCompetitionWindow(
                networkNow = Instant.parse("2026-11-06T16:30:00Z"),
                roundKey = "2026-11-13",
                roundEnd = Instant.parse("2026-11-13T15:00:00Z"),
            ),
        )
        val remote = FakeRoundResultsRemote()
        remote.snapshot = RoundResultsSnapshot(round = "2026-11-06", playerCount = 50, top10 = emptyList())
        val fakeApi = FakeMohamedLoversFirebaseApi()
        fakeApi.userAchievementsByUid = mapOf(
            "fake-uid" to mapOf("2026-11-06" to UserAchievement(rank = 4, score = 500)),
        )
        val vm = buildViewModel(provider, remote, fakeApi)
        advanceTimeBy(1)
        assertEquals(4, vm.state.value.recapRank)
        assertEquals(50, vm.state.value.recapTotalPlayers)
    }
}
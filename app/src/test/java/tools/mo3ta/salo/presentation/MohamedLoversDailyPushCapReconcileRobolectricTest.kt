package tools.mo3ta.salo.presentation

import org.robolectric.RobolectricTestRunner
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import tools.mo3ta.salo.AndroidAppContext
import tools.mo3ta.salo.TestApplication
import tools.mo3ta.salo.data.billing.PremiumStore
import tools.mo3ta.salo.data.country.CountryCodeProvider
import tools.mo3ta.salo.data.engagement.DailyGoalHapticFeedback
import tools.mo3ta.salo.data.engagement.DailyGoalStore
import tools.mo3ta.salo.data.engagement.EngagementStore
import tools.mo3ta.salo.data.engagement.RoundStreakStore
import tools.mo3ta.salo.data.hadith.DailyHadithStore
import tools.mo3ta.salo.data.heart.HeartStore
import tools.mo3ta.salo.data.notification.NotificationSettingsStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.data.time.NetworkTimeProvider
import tools.mo3ta.salo.domain.FakeMohamedLoversFirebaseApi
import tools.mo3ta.salo.domain.MOHAMED_LOVERS_DAILY_PUSH_CAP
import tools.mo3ta.salo.domain.MohamedLoversCompetitionWindow
import tools.mo3ta.salo.domain.MohamedLoversPlayer
import tools.mo3ta.salo.domain.MohamedLoversRepository
import tools.mo3ta.salo.domain.RoundScoreMaskGate
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = TestApplication::class)
class MohamedLoversDailyPushCapReconcileRobolectricTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val cairo = TimeZone.of("Africa/Cairo")
    private val today get() = Clock.System.todayIn(cairo)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        AndroidAppContext.init(org.robolectric.RuntimeEnvironment.getApplication())
    }

    private fun buildVm(
        fake: FakeMohamedLoversFirebaseApi = FakeMohamedLoversFirebaseApi(),
        sessionStore: MohamedLoversSessionStore = MohamedLoversSessionStore(MapSettings()),
        dailyGoalStore: DailyGoalStore = DailyGoalStore(MapSettings()),
    ): Triple<MohamedLoversViewModel, FakeMohamedLoversFirebaseApi, DailyGoalStore> {
        val window = MohamedLoversCompetitionWindow(
            networkNow = Instant.parse("2026-05-12T00:00:00Z"),
            roundKey = "2026-05-15",
        )
        val networkTime = object : NetworkTimeProvider {
            override fun prime() {}
            override fun getCompetitionWindow() = window
        }
        val countryCode = object : CountryCodeProvider {
            override fun get() = "EG"
        }
        val premiumStore = PremiumStore(MapSettings())
        val repo = MohamedLoversRepository(fake, networkTime, sessionStore, countryCode, premiumStore)
        val vm = MohamedLoversViewModel(
            repository = repo,
            engagementStore = EngagementStore(MapSettings()),
            hadithStore = DailyHadithStore(MapSettings()),
            dailyGoalStore = dailyGoalStore,
            dailyGoalHaptic = DailyGoalHapticFeedback(NotificationSettingsStore(MapSettings()), dailyGoalStore),
            roundStreakStore = RoundStreakStore(MapSettings()),
            settingsStore = NotificationSettingsStore(MapSettings()),
            sessionStore = sessionStore,
            premiumStore = premiumStore,
            heartStore = HeartStore(MapSettings()),
            osmaBadgeCoordinator = testOsmaBadgeCoordinator(),
            leaguesFeatureGate = testLeaguesFeatureGate(),
            leagueRepository = testLeagueRepository(),
            roundScoreMaskGate = RoundScoreMaskGate(networkTime),
            startTimers = false,
        )
        return Triple(vm, fake, dailyGoalStore)
    }

    @Test
    fun staleBaselineRefreshReopensPushAllowance() = runTest {
        val selfPlayerFlow = MutableSharedFlow<Result<MohamedLoversPlayer?>>(replay = 1)
        val fake = FakeMohamedLoversFirebaseApi()
        fake.selfPlayerFlow = selfPlayerFlow
        val sessionStore = MohamedLoversSessionStore(MapSettings())
        val (vm, _, _) = buildVm(fake = fake, sessionStore = sessionStore)
        advanceUntilIdle()

        selfPlayerFlow.emit(
            Result.success(
                MohamedLoversPlayer(uid = "fake-uid", totalCount = MOHAMED_LOVERS_DAILY_PUSH_CAP, yesterdayTotalScore = 0),
            ),
        )
        advanceUntilIdle()
        assertEquals(MOHAMED_LOVERS_DAILY_PUSH_CAP, sessionStore.dailyPushUsed(today))

        selfPlayerFlow.emit(
            Result.success(
                MohamedLoversPlayer(uid = "fake-uid", totalCount = 31_999, yesterdayTotalScore = 12_000),
            ),
        )
        advanceUntilIdle()
        assertEquals(19_999, sessionStore.dailyPushUsed(today))

        vm.onCountClick()
        vm.flushPendingSession()
        advanceUntilIdle()
        assertEquals(1, fake.incrementCalls.size)
    }

    @Test
    fun discardAlignsDailyGoalWithServerDayTotalBelowCap() = runTest {
        val selfPlayerFlow = MutableSharedFlow<Result<MohamedLoversPlayer?>>(replay = 1)
        val fake = FakeMohamedLoversFirebaseApi()
        fake.selfPlayerFlow = selfPlayerFlow
        val goalStore = DailyGoalStore(MapSettings())
        val sessionStore = MohamedLoversSessionStore(MapSettings())
        val (vm, _, _) = buildVm(fake = fake, sessionStore = sessionStore, dailyGoalStore = goalStore)
        advanceUntilIdle()

        selfPlayerFlow.emit(
            Result.success(
                MohamedLoversPlayer(uid = "fake-uid", totalCount = 50_000, yesterdayTotalScore = 15_000),
            ),
        )
        advanceUntilIdle()
        goalStore.recordTap(today, 26_853)

        selfPlayerFlow.emit(
            Result.success(
                MohamedLoversPlayer(uid = "fake-uid", totalCount = 19_999, yesterdayTotalScore = 0),
            ),
        )
        advanceUntilIdle()

        vm.onCountClick()
        vm.flushPendingSession()
        advanceUntilIdle()

        assertTrue(fake.incrementCalls.isEmpty())
        assertEquals(19_999, goalStore.todayProgress(today))
        assertEquals(19_999, vm.state.value.todayCount)
        assertEquals(19_999, vm.state.value.dailyGoalProgress)
        assertEquals(1, vm.state.value.dailyCapDiscarded)
    }
}
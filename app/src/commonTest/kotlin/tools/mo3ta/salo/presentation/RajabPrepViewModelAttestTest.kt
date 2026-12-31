package tools.mo3ta.salo.presentation

import com.russhwolf.settings.MapSettings
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore
import tools.mo3ta.salo.data.engagement.DailyGoalStore
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.rajab.RajabAdhkarCatalog
import tools.mo3ta.salo.data.rajab.RajabAdhkarPeriod
import tools.mo3ta.salo.data.rajab.RajabAdhkarStore
import tools.mo3ta.salo.data.rajab.RajabLatestRepository
import tools.mo3ta.salo.data.rajab.RajabLatestStore
import tools.mo3ta.salo.data.rajab.RajabMonthlyStatsRemoteDataSource
import tools.mo3ta.salo.data.rajab.RajabWirdAttestationStore
import tools.mo3ta.salo.data.rajab.RajabWirdCompletionsWriter
import tools.mo3ta.salo.data.rajab.RajabWirdMonthlyStatsStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.rajab.EmptyRajabPrepPrivateMonthTotals
import tools.mo3ta.salo.domain.rajab.RajabPrepMonth
import io.ktor.client.HttpClient
import tools.mo3ta.salo.domain.rajab.RajabWirdId

@OptIn(ExperimentalCoroutinesApi::class)
class RajabPrepViewModelAttestTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

  @Test
  fun attestWird_updatesLocalStateImmediately_andCallsUpload() = runTest {
        val settings = MapSettings()
        val attestationStore = RajabWirdAttestationStore(settings)
        val uploads = RecordingCompletionsWriter()
        val latestRepo = RajabLatestRepository(FailingRajabLatestRemote(), RajabLatestStore(settings))
        val viewModel = prepViewModel(settings, completionsClient = uploads, latestRepository = latestRepo)

        assertTrue(RajabWirdId.Salawat1000 !in viewModel.state.value.attestedWirdIds)

        viewModel.attestWird(RajabWirdId.Salawat1000, objectiveDone = true)

        assertTrue(RajabWirdId.Salawat1000 in viewModel.state.value.attestedWirdIds)
        assertTrue(attestationStore.isAttested(viewModel.state.value.today, RajabWirdId.Salawat1000, RajabPrepMonth.Rajab))
        assertEquals(1, uploads.calls.size)
        assertEquals(RajabWirdId.Salawat1000, uploads.calls.single().second)
    }

    @Test
    fun attestDeed_attestsInRequestedMonth_andCallsUpload_withoutCelebration() = runTest {
        val settings = MapSettings()
        val attestationStore = RajabWirdAttestationStore(settings)
        val uploads = RecordingCompletionsWriter()
        val latestRepo = RajabLatestRepository(FailingRajabLatestRemote(), RajabLatestStore(settings))
        val viewModel = prepViewModel(settings, completionsClient = uploads, latestRepository = latestRepo)

        // Deeds share the UI state for both months — the detail screen passes the
        // active prep month explicitly, so attest against Shaban while Rajab is active.
        viewModel.attestDeed(RajabWirdId.Sadaqah, RajabPrepMonth.Shaban)

        assertTrue(RajabWirdId.Sadaqah in viewModel.state.value.attestedWirdIds)
        assertTrue(attestationStore.isAttested(viewModel.state.value.today, RajabWirdId.Sadaqah, RajabPrepMonth.Shaban))
        assertFalse(attestationStore.isAttested(viewModel.state.value.today, RajabWirdId.Sadaqah, RajabPrepMonth.Rajab))
        assertEquals(1, uploads.calls.size)
        assertEquals(RajabWirdId.Sadaqah, uploads.calls.single().second)
        // Deeds are excluded from the objective map — no celebration may fire for them.
        assertEquals(null, viewModel.state.value.pendingCelebration)
        // Idempotent: a second attestation must not re-upload.
        viewModel.attestDeed(RajabWirdId.Sadaqah, RajabPrepMonth.Shaban)
        assertEquals(1, uploads.calls.size)
    }

    @Test
    fun salawatGoalReached_triggersCelebrationOnce_thenAttestsOnAcknowledge() = runTest {
        val settings = MapSettings()
        val dailyGoalStore = DailyGoalStore(settings)
        val viewModel = prepViewModel(settings, dailyGoalStore = dailyGoalStore)
        if (!viewModel.state.value.visible) return@runTest

        val today = viewModel.state.value.today
        dailyGoalStore.setTodayProgress(today, 999)
        viewModel.onScreenEntered()
        viewModel.dismissCelebration()

        dailyGoalStore.setTodayProgress(today, 1000)
        viewModel.onScreenEntered()
        assertEquals(RajabWirdId.Salawat1000, viewModel.state.value.pendingCelebration)

        viewModel.acknowledgeCelebration(RajabWirdId.Salawat1000)
        viewModel.dismissCelebration()
        assertTrue(RajabWirdId.Salawat1000 in viewModel.state.value.attestedWirdIds)

        viewModel.onScreenEntered()
        assertEquals(null, viewModel.state.value.pendingCelebration)
    }

    @Test
    fun completingAdhkarWird_reachesAppLevelViewModelWithoutLeavingTheScreen() = runTest {
        val settings = MapSettings()
        // Koin stores are `single` across the app, so the app-level reward-overlay
        // ViewModel and the adhkar screen's counter write to the same adhkar store.
        val adhkarStore = RajabAdhkarStore(settings)
        val attestationStore = RajabWirdAttestationStore(settings)
        val latestRepository = RajabLatestRepository(FailingRajabLatestRemote(), RajabLatestStore(settings))

        val appViewModel = prepViewModel(settings, adhkarStore, attestationStore, latestRepository)
        val today = appViewModel.state.value.today
        if (!appViewModel.state.value.visible) return@runTest
        advanceUntilIdle()

        // The app-level VM has been alive since startup; its baseline is seeded with
        // everything incomplete (no khatma, salawat below the target, no adhkar).
        assertFalse(appViewModel.state.value.adhkarMorningDone)
        assertEquals(null, appViewModel.state.value.pendingCelebration)

        // Finish the morning adhkar through the shared store — exactly what the
        // adhkar screen's counter does. The app-level VM that owns the reward
        // overlay must hear about it via the store's progress event and celebrate
        // while the user is still on the adhkar screen, not only after leaving it.
        for (item in RajabAdhkarCatalog.forPeriod(RajabAdhkarPeriod.Morning)) {
            repeat(item.targetCount) { adhkarStore.increment(today, item.id) }
        }
        advanceUntilIdle()

        assertTrue(appViewModel.state.value.adhkarMorningDone)
        // Not attested yet, so the one-time completion celebration is pending on the
        // app-level VM that owns the reward overlay.
        assertEquals(RajabWirdId.AdhkarMorning, appViewModel.state.value.pendingCelebration)
    }

    private fun prepViewModel(
        settings: MapSettings,
        adhkarStore: RajabAdhkarStore,
        attestationStore: RajabWirdAttestationStore,
        latestRepository: RajabLatestRepository,
    ): RajabPrepViewModel = prepViewModel(settings, adhkarStore, attestationStore, latestRepository, RecordingCompletionsWriter())

    private fun prepViewModel(
        settings: MapSettings,
        adhkarStore: RajabAdhkarStore = RajabAdhkarStore(settings),
        attestationStore: RajabWirdAttestationStore = RajabWirdAttestationStore(settings),
        latestRepository: RajabLatestRepository = RajabLatestRepository(FailingRajabLatestRemote(), RajabLatestStore(settings)),
        completionsClient: RajabWirdCompletionsWriter = RecordingCompletionsWriter(),
        dailyGoalStore: DailyGoalStore = DailyGoalStore(settings),
    ): RajabPrepViewModel {
        val monthlyStore = RajabWirdMonthlyStatsStore(
            settings,
            attestationStore,
            EmptyRajabPrepPrivateMonthTotals(),
        )
        return RajabPrepViewModel(
            khatmaStore = KhatmaStore(settings),
            alBaqaraStore = AlBaqaraChallengeStore(settings),
            dailyGoalStore = dailyGoalStore,
            adhkarStore = adhkarStore,
            attestationStore = attestationStore,
            monthlyStatsStore = monthlyStore,
            monthlyStatsRemote = RajabMonthlyStatsRemoteDataSource(HttpClient()),
            sessionStore = MohamedLoversSessionStore(settings),
            completionsClient = completionsClient,
            latestRepository = latestRepository,
        )
    }

    private class RecordingCompletionsWriter : RajabWirdCompletionsWriter {
        val calls = mutableListOf<Pair<String, RajabWirdId>>()
        override suspend fun recordWirdCompletion(periodKey: String, wirdId: RajabWirdId): Boolean {
            calls += periodKey to wirdId
            return true
        }
    }

    private class FailingRajabLatestRemote : tools.mo3ta.salo.data.rajab.RajabLatestRemote {
        override suspend fun fetchLatest(): tools.mo3ta.salo.domain.rajab.RajabLatestSnapshot {
            error("offline in test")
        }
    }
}
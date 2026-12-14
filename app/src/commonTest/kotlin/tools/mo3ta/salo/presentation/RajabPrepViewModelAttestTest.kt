package tools.mo3ta.salo.presentation

import com.russhwolf.settings.MapSettings
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import tools.mo3ta.salo.data.albaqara.AlBaqaraChallengeStore
import tools.mo3ta.salo.data.engagement.DailyGoalStore
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.rajab.RajabAdhkarStore
import tools.mo3ta.salo.data.rajab.RajabLatestRepository
import tools.mo3ta.salo.data.rajab.RajabLatestStore
import tools.mo3ta.salo.data.rajab.RajabWirdAttestationStore
import tools.mo3ta.salo.data.rajab.RajabWirdCompletionsWriter
import tools.mo3ta.salo.domain.rajab.RajabPrepMonth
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
        val viewModel = RajabPrepViewModel(
            khatmaStore = KhatmaStore(settings),
            alBaqaraStore = AlBaqaraChallengeStore(settings),
            dailyGoalStore = DailyGoalStore(settings),
            adhkarStore = RajabAdhkarStore(settings),
            attestationStore = attestationStore,
            completionsClient = uploads,
            latestRepository = latestRepo,
        )

        assertTrue(RajabWirdId.Salawat1000 !in viewModel.state.value.attestedWirdIds)

        viewModel.attestWird(RajabWirdId.Salawat1000, objectiveDone = true)

        assertTrue(RajabWirdId.Salawat1000 in viewModel.state.value.attestedWirdIds)
        assertTrue(attestationStore.isAttested(viewModel.state.value.today, RajabWirdId.Salawat1000, RajabPrepMonth.Rajab))
        assertEquals(1, uploads.calls.size)
        assertEquals(RajabWirdId.Salawat1000, uploads.calls.single().second)
    }

    @Test
    fun salawatGoalReached_triggersCelebrationOnce_thenAttestsOnAcknowledge() = runTest {
        val settings = MapSettings()
        val dailyGoalStore = DailyGoalStore(settings)
        val viewModel = RajabPrepViewModel(
            khatmaStore = KhatmaStore(settings),
            alBaqaraStore = AlBaqaraChallengeStore(settings),
            dailyGoalStore = dailyGoalStore,
            adhkarStore = RajabAdhkarStore(settings),
            attestationStore = RajabWirdAttestationStore(settings),
            completionsClient = RecordingCompletionsWriter(),
            latestRepository = RajabLatestRepository(FailingRajabLatestRemote(), RajabLatestStore(settings)),
        )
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
package tools.mo3ta.salo.data.opens

import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private const val SAMPLE_JSON = """{"id":"0KbzXLkF","title":"As","views":123456,"incremented":true}"""

class OpensCounterRepositoryTest {

    @Test
    fun parsesViewsWithIgnoreUnknownKeys() {
        val dto = OPENS_COUNTER_JSON.decodeFromString<OpensCounterResponseDto>(SAMPLE_JSON)
        assertEquals(123_456L, dto.views)
    }

    @Test
    fun coldStartSuccess_updatesCacheAndFlow() = runTest {
        val settings = MapSettings()
        val store = OpensCounterStore(settings)
        val repository = OpensCounterRepository(
            remote = object : OpensCounterRemote {
                override suspend fun fetchViews(): Long = 99_001L
            },
            store = store,
            fetchEnabled = { true },
        )
        assertNull(repository.views.value)

        repository.recordColdStart()

        assertEquals(99_001L, store.cachedViews())
        assertEquals(99_001L, repository.views.value)
    }

    @Test
    fun coldStartFailure_keepsCachedValue() = runTest {
        val settings = MapSettings()
        val store = OpensCounterStore(settings)
        store.saveViews(42L)
        val repository = OpensCounterRepository(
            remote = object : OpensCounterRemote {
                override suspend fun fetchViews(): Long = error("offline")
            },
            store = store,
            fetchEnabled = { true },
        )
        repository.refreshFromStore()

        repository.recordColdStart()

        assertEquals(42L, store.cachedViews())
        assertEquals(42L, repository.views.value)
    }

    @Test
    fun fetchDisabled_skipsRemote() = runTest {
        val settings = MapSettings()
        val store = OpensCounterStore(settings)
        var called = false
        val repository = OpensCounterRepository(
            remote = object : OpensCounterRemote {
                override suspend fun fetchViews(): Long {
                    called = true
                    return 1L
                }
            },
            store = store,
            fetchEnabled = { false },
        )

        repository.recordColdStart()

        assertEquals(false, called)
        assertNull(store.cachedViews())
    }
}
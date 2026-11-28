package tools.mo3ta.salo.data.ahlalfadl

import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.test.runTest
import tools.mo3ta.salo.domain.AhlAlfadlSnapshot
import tools.mo3ta.salo.domain.AhlAlfadlSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val SAMPLE_JSON = """
{
  "generatedAt": "2026-11-28T12:00:00Z",
  "date": "2026-11-28",
  "source": "firebase-rtdb",
  "futureAddition": { "ignored": true },
  "referrers": [
    {"id": "BBB111", "name": "ب", "referralCount": 2, "salawatTotal": 100, "countryCode": "SA"},
    {"id": "AAA000", "name": "أ", "referralCount": 3, "salawatTotal": 50, "countryCode": "EG"},
    {"id": "CCC222", "name": "ج", "referralCount": 2, "salawatTotal": 200, "countryCode": ""}
  ]
}
"""

private fun parse(json: String): AhlAlfadlSnapshot =
    AHL_ALFADL_JSON.decodeFromString(AhlAlfadlSnapshotDto.serializer(), json).toDomain()

private fun repositoryWith(
    fetch: suspend () -> AhlAlfadlSnapshot,
    settings: MapSettings = MapSettings(),
): AhlAlfadlRepository = AhlAlfadlRepository(
    object : AhlAlfadlRemote {
        override suspend fun fetchSnapshot(): AhlAlfadlSnapshot = fetch()
    },
    AhlAlfadlStore(settings),
)

class AhlAlfadlRepositoryTest {

    @Test
    fun remoteSuccess_parsesSortsAndCaches() = runTest {
        val settings = MapSettings()
        val result = repositoryWith({ parse(SAMPLE_JSON) }, settings).load()
        assertEquals(AhlAlfadlSource.REMOTE, result.source)
        assertEquals("2026-11-28", result.snapshot?.date)
        val ids = result.snapshot?.referrers?.map { it.id }
        // Client re-sorts: count desc then salawat desc.
        assertEquals(listOf("AAA000", "CCC222", "BBB111"), ids)
        assertTrue(settings.getStringOrNull("ahl_alfadl_cache_json")?.contains("2026-11-28") == true)
    }

    @Test
    fun zeroReferralEntries_areDropped() = runTest {
        val json = """
        {
          "generatedAt": "2026-11-28T12:00:00Z",
          "date": "2026-11-28",
          "referrers": [
            {"id": "ZERO00", "name": "z", "referralCount": 0, "salawatTotal": 99},
            {"id": "OK0001", "name": "ok", "referralCount": 1, "salawatTotal": 1}
          ]
        }
        """.trimIndent()
        val result = repositoryWith({ parse(json) }).load()
        assertEquals(listOf("OK0001"), result.snapshot?.referrers?.map { it.id })
    }

    @Test
    fun fetchFailure_fallsBackToCache() = runTest {
        val settings = MapSettings()
        repositoryWith({ parse(SAMPLE_JSON) }, settings).load()
        val result = repositoryWith({ throw AhlAlfadlException("offline") }, settings).load()
        assertEquals(AhlAlfadlSource.CACHE, result.source)
        assertEquals(3, result.snapshot?.referrers?.size)
    }

    @Test
    fun fetchFailure_withNoCache_isEmpty() = runTest {
        val result = repositoryWith({ throw AhlAlfadlException("offline") }).load()
        assertEquals(AhlAlfadlSource.EMPTY, result.source)
        assertEquals(null, result.snapshot)
    }
}

package tools.mo3ta.salo.data.ramadan

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import tools.mo3ta.salo.domain.ramadan.ramadanPrepVideoWatchUrl

class RamadanPrepVideosParseTest {

  private val sample = """
    {
      "version": 2,
      "updatedAt": "2026-01-01",
      "sections": [{"id": "a", "title": "قسم"}],
      "videos": [
        {
          "id": "v1",
          "title": "عنوان",
          "speaker": "متحدث",
          "durationSec": 125,
          "youtubeId": "abc123",
          "sectionId": "a",
          "order": 2
        },
        {
          "id": "v2",
          "title": "رابط",
          "speaker": "متحدث",
          "durationSec": 60,
          "url": "https://example.com/watch",
          "sectionId": "a",
          "order": 1
        }
      ]
    }
  """.trimIndent()

  @Test
  fun parsesSectionsAndVideos() {
    val catalog = parseRamadanPrepCatalogJson(sample)
    assertEquals(2, catalog.version)
    assertEquals(1, catalog.sections.size)
    assertEquals(2, catalog.videos.size)
    val grouped = catalog.sectionsWithVideos()
    assertEquals(1, grouped.size)
    assertEquals(listOf("v2", "v1"), grouped.first().second.map { it.id })
  }

  @Test
  fun watchUrlPrefersExplicitUrl() {
    val catalog = parseRamadanPrepCatalogJson(sample)
    val withUrl = catalog.videos.first { it.id == "v2" }
    assertEquals("https://example.com/watch", ramadanPrepVideoWatchUrl(withUrl))
    val withId = catalog.videos.first { it.id == "v1" }
    assertTrue(ramadanPrepVideoWatchUrl(withId)!!.contains("abc123"))
  }
}
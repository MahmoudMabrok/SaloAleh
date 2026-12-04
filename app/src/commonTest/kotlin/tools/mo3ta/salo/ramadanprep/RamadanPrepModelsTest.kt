package tools.mo3ta.salo.ramadanprep

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RamadanPrepModelsTest {

    private val sampleJson = """
        {
          "version": 2,
          "updatedAt": "2026-12-04",
          "sections": [
            { "id": "b", "title": "قسم ب", "order": 2 },
            { "id": "a", "title": "قسم أ", "order": 1 }
          ],
          "videos": [
            {
              "id": "v2",
              "title": "ثاني",
              "speaker": "متحدث",
              "durationSec": 90,
              "youtubeId": "TODO_not_real",
              "url": null,
              "thumbnailUrl": null,
              "sectionId": "a",
              "order": 2
            },
            {
              "id": "v1",
              "title": "أول",
              "speaker": "متحدث",
              "durationSec": 120,
              "youtubeId": "abc123def45",
              "url": null,
              "thumbnailUrl": "https://cdn.example/thumb.jpg",
              "sectionId": "a",
              "order": 1
            }
          ]
        }
    """.trimIndent()

    @Test
    fun parse_ordersSectionsAndVideos() {
        val manifest = parseRamadanPrepManifest(sampleJson)
        assertEquals(2, manifest.version)
        assertEquals(2, manifest.sections.size)
        assertEquals("قسم أ", manifest.sections[0].title)
        assertEquals("أول", manifest.sections[0].videos[0].title)
        assertEquals("ثاني", manifest.sections[0].videos[1].title)
    }

    @Test
    fun watchUrl_prefersYouTubeWhenUsable() {
        val video = RamadanPrepVideo(
            id = "v1",
            title = "t",
            speaker = "s",
            durationSec = 1,
            youtubeId = "abc123def45",
            url = "https://example.com/fallback",
            thumbnailUrl = null,
            sectionId = "a",
            sortOrder = 1,
        )
        assertEquals("https://www.youtube.com/watch?v=abc123def45", video.watchUrl())
    }

    @Test
    fun watchUrl_rejectsTodoPlaceholderIds() {
        val video = RamadanPrepVideo(
            id = "v1",
            title = "t",
            speaker = "s",
            durationSec = 1,
            youtubeId = "TODO_FILL_ME",
            url = "https://example.com/real",
            thumbnailUrl = null,
            sectionId = "a",
            sortOrder = 1,
        )
        assertEquals("https://example.com/real", video.watchUrl())
    }

    @Test
    fun thumbnail_prefersExplicitUrl() {
        val video = RamadanPrepVideo(
            id = "v1",
            title = "t",
            speaker = "s",
            durationSec = 1,
            youtubeId = "abc123def45",
            url = null,
            thumbnailUrl = "https://cdn.example/thumb.jpg",
            sectionId = "a",
            sortOrder = 1,
        )
        assertEquals("https://cdn.example/thumb.jpg", video.displayThumbnailUrl())
    }

    @Test
    fun formatDuration() {
        assertEquals("10:05", formatDurationSec(605))
    }

    @Test
    fun watchUrl_nullWhenNothingUsable() {
        val video = RamadanPrepVideo(
            id = "v1",
            title = "t",
            speaker = "s",
            durationSec = 1,
            youtubeId = null,
            url = null,
            thumbnailUrl = null,
            sectionId = "a",
            sortOrder = 1,
        )
        assertNull(video.watchUrl())
    }
}
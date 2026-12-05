package tools.mo3ta.salo.ramadanprep

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RamadanPrepModelsTest {

    private val sampleJson = """
        {
          "version": 2,
          "updatedAt": "2026-12-04",
          "title": "الاستعداد لرمضان",
          "series": [
            {
              "id": "b",
              "title": "سلسلة ب",
              "speaker": "متحدث ب",
              "order": 2,
              "items": []
            },
            {
              "id": "a",
              "title": "سلسلة أ",
              "speaker": "متحدث أ",
              "order": 1,
              "items": [
                {
                  "id": "i2",
                  "title": "ثاني",
                  "type": "playlist",
                  "url": "https://youtube.com/playlist?list=abc",
                  "order": 2,
                  "lessonCount": 5
                },
                {
                  "id": "i1",
                  "title": "أول",
                  "type": "video",
                  "url": "https://youtu.be/abc123def45",
                  "youtubeId": "abc123def45",
                  "order": 1,
                  "durationMinutes": 10
                }
              ]
            }
          ],
          "weeklyPlan": [
            { "week": 2, "speaker": "ب", "topic": "موضوع" },
            { "week": 1, "speaker": "أ", "topic": "بداية" }
          ]
        }
    """.trimIndent()

    @Test
    fun parse_ordersSeriesItemsAndWeeklyPlan() {
        val manifest = parseRamadanPrepManifest(sampleJson)
        assertEquals(2, manifest.version)
        assertEquals(2, manifest.series.size)
        assertEquals("سلسلة أ", manifest.series[0].title)
        assertEquals("أول", manifest.series[0].items[0].title)
        assertEquals(RamadanPrepItemType.VIDEO, manifest.series[0].items[0].type)
        assertEquals("ثاني", manifest.series[0].items[1].title)
        assertEquals(RamadanPrepItemType.PLAYLIST, manifest.series[0].items[1].type)
        assertEquals(2, manifest.weeklyPlan.size)
        assertEquals(1, manifest.weeklyPlan[0].week)
    }

    @Test
    fun openUrl_usesHttpUrl() {
        val item = RamadanPrepItem(
            id = "i1",
            title = "t",
            type = RamadanPrepItemType.VIDEO,
            url = "https://youtu.be/abc123def45",
            youtubeId = "abc123def45",
            durationMinutes = null,
            lessonCount = null,
            sortOrder = 1,
        )
        assertEquals("https://youtu.be/abc123def45", item.openUrl())
    }

    @Test
    fun itemType_fromRaw() {
        assertEquals(RamadanPrepItemType.WEBPAGE, RamadanPrepItemType.fromRaw("webpage"))
        assertEquals(RamadanPrepItemType.COURSE, RamadanPrepItemType.fromRaw("course"))
    }

    @Test
    fun formatDurationMinutes() {
        assertEquals("45", formatDurationMinutes(45))
        assertEquals("1:41", formatDurationMinutes(101))
    }

    @Test
    fun openUrl_nullWhenNotHttp() {
        val item = RamadanPrepItem(
            id = "i1",
            title = "t",
            type = RamadanPrepItemType.WEBPAGE,
            url = "not-a-url",
            youtubeId = null,
            durationMinutes = null,
            lessonCount = null,
            sortOrder = 1,
        )
        assertNull(item.openUrl())
    }

    @Test
    fun parse_filtersItemsMissingUrl() {
        val json = """
            {
              "version": 2,
              "series": [{
                "id": "x",
                "title": "t",
                "speaker": "s",
                "order": 1,
                "items": [
                  { "id": "ok", "title": "a", "type": "video", "url": "https://example.com/v", "order": 1 },
                  { "id": "skip", "title": "b", "type": "video", "url": "", "order": 2 }
                ]
              }]
            }
        """.trimIndent()
        val manifest = parseRamadanPrepManifest(json)
        assertEquals(1, manifest.series.single().items.size)
        assertEquals("ok", manifest.series.single().items.single().id)
    }
}
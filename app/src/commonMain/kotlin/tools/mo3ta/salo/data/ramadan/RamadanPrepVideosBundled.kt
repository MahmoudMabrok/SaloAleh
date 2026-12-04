package tools.mo3ta.salo.data.ramadan

import org.jetbrains.compose.resources.ExperimentalResourceApi
import tools.mo3ta.salo.domain.ramadan.RamadanPrepCatalog
import tools.mo3ta.salo.generated.resources.Res

object RamadanPrepVideosBundled {

    /** Mirrors composeResources/files/ramadan_prep_videos_default.json */
    const val FALLBACK_JSON = """
{
  "version": 1,
  "updatedAt": "2026-12-04",
  "sections": [
    { "id": "soul", "title": "استعداد القلب" },
    { "id": "habits", "title": "عادات قبل رمضان" }
  ],
  "videos": [
    {
      "id": "prep_offline_1",
      "title": "فيديو افتراضي — يُحدَّث عند الاتصال",
      "speaker": "—",
      "durationSec": 0,
      "youtubeId": "TODO_REPLACE_VIDEO_ID_OFFLINE",
      "thumbnailUrl": "",
      "sectionId": "soul",
      "order": 1
    }
  ]
}
"""

    fun loadCatalog(): RamadanPrepCatalog = parseRamadanPrepCatalogJson(FALLBACK_JSON)

    @OptIn(ExperimentalResourceApi::class)
    suspend fun loadFromComposeResources(): RamadanPrepCatalog? =
        runCatching {
            val text = Res.readBytes("files/ramadan_prep_videos_default.json").decodeToString()
            parseRamadanPrepCatalogJson(text)
        }.getOrNull()
}
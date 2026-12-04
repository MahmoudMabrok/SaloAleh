package tools.mo3ta.salo.data.ramadan

import com.russhwolf.settings.Settings
import kotlinx.datetime.LocalDate

class RamadanPrepVideosStore(private val settings: Settings) {

    fun lastFetchedDate(): LocalDate? =
        settings.getStringOrNull(KEY_LAST_FETCHED)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    fun cachedJson(): String? = settings.getStringOrNull(KEY_CACHE_JSON)?.takeIf { it.isNotBlank() }

    fun saveCache(json: String, fetchedOn: LocalDate) {
        settings.putString(KEY_CACHE_JSON, json)
        settings.putString(KEY_LAST_FETCHED, fetchedOn.toString())
    }

    fun isWatched(videoId: String): Boolean = settings.getBoolean(watchedKey(videoId), false)

    fun markWatched(videoId: String) {
        settings.putBoolean(watchedKey(videoId), true)
    }

    private fun watchedKey(videoId: String) = KEY_WATCHED_PREFIX + videoId

    companion object {
        private const val KEY_CACHE_JSON = "ramadan_prep_cache_json"
        private const val KEY_LAST_FETCHED = "ramadan_prep_last_fetched"
        private const val KEY_WATCHED_PREFIX = "ramadan_prep_watched_"
    }
}
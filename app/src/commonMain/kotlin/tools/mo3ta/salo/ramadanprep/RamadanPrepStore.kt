package tools.mo3ta.salo.ramadanprep

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set

class RamadanPrepStore(
    private val settings: Settings,
) {
    var cachedJson: String?
        get() = settings.getStringOrNull(KEY_CACHE_JSON)
        set(value) {
            if (value == null) settings.remove(KEY_CACHE_JSON) else settings[KEY_CACHE_JSON] = value
        }

    var lastFetchedCairoDay: String?
        get() = settings.getStringOrNull(KEY_LAST_FETCHED_DAY)
        set(value) {
            if (value == null) settings.remove(KEY_LAST_FETCHED_DAY) else settings[KEY_LAST_FETCHED_DAY] = value
        }

    fun isForceVisible(): Boolean = settings.getBoolean(RamadanPrepConfig.SETTINGS_FORCE_VISIBLE, false)

    fun setForceVisible(enabled: Boolean) {
        settings[RamadanPrepConfig.SETTINGS_FORCE_VISIBLE] = enabled
    }

    fun isWatched(videoId: String): Boolean =
        watchedIds().contains(videoId)

    fun markWatched(videoId: String) {
        val ids = watchedIds().toMutableSet()
        if (ids.add(videoId)) {
            settings[KEY_WATCHED_IDS] = ids.joinToString(WATCHED_SEP)
        }
    }

    fun watchedIds(): Set<String> =
        settings.getStringOrNull(KEY_WATCHED_IDS)
            ?.split(WATCHED_SEP)
            ?.filter { it.isNotBlank() }
            ?.toSet()
            ?: emptySet()

    fun clearCache() {
        settings.remove(KEY_CACHE_JSON)
        settings.remove(KEY_LAST_FETCHED_DAY)
    }

    companion object {
        private const val KEY_CACHE_JSON = "ramadan_prep_cache_json"
        private const val KEY_LAST_FETCHED_DAY = "ramadan_prep_last_fetch_cairo_day"
        private const val KEY_WATCHED_IDS = "ramadan_prep_watched_ids"
        private const val WATCHED_SEP = ","
    }
}
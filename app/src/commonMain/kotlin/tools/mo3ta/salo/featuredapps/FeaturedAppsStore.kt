package tools.mo3ta.salo.featuredapps

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set

class FeaturedAppsStore(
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

    fun clearCache() {
        settings.remove(KEY_CACHE_JSON)
        settings.remove(KEY_LAST_FETCHED_DAY)
    }

    companion object {
        private const val KEY_CACHE_JSON = "featured_apps_cache_json"
        private const val KEY_LAST_FETCHED_DAY = "featured_apps_last_fetch_cairo_day"
    }
}
package tools.mo3ta.salo.data.rajab

import com.russhwolf.settings.Settings

class RajabLatestStore(private val settings: Settings) {

    var cachedJson: String?
        get() = settings.getStringOrNull(KEY_CACHE)
        set(value) {
            if (value == null) settings.remove(KEY_CACHE) else settings.putString(KEY_CACHE, value)
        }

    fun clear() {
        settings.remove(KEY_CACHE)
    }

    companion object {
        private const val KEY_CACHE = "rajab_latest_cache_json"
    }
}
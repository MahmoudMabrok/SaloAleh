package tools.mo3ta.salo.data.opens

import com.russhwolf.settings.Settings

/**
 * Last known app-open count from the visits endpoint.
 * Absent until the first successful fetch.
 */
class OpensCounterStore(private val settings: Settings) {

    fun cachedViews(): Long? {
        if (!settings.hasKey(KEY_HAS_VALUE)) return null
        return settings.getLong(KEY_VIEWS, 0L).coerceAtLeast(0L)
    }

    fun saveViews(views: Long) {
        settings.putBoolean(KEY_HAS_VALUE, true)
        settings.putLong(KEY_VIEWS, views.coerceAtLeast(0L))
    }

    private companion object {
        const val KEY_HAS_VALUE = "app_opens_counter_has_value"
        const val KEY_VIEWS = "app_opens_counter_views"
    }
}
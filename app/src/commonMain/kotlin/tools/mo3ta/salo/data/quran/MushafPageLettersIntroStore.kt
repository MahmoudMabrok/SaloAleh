package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.Settings

/** One-time intro for the per-page letter-count chip (device-local). */
class MushafPageLettersIntroStore(private val settings: Settings) {
    fun shouldShow(): Boolean = !settings.getBoolean(KEY_SEEN, false)

    fun markSeen() {
        settings.putBoolean(KEY_SEEN, true)
    }

    internal companion object {
        const val KEY_SEEN = "mushaf_page_letters_intro_seen"
    }
}
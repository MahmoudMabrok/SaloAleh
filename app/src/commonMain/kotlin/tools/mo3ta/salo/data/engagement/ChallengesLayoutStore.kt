package tools.mo3ta.salo.data.engagement

import com.russhwolf.settings.Settings

enum class ChallengesLayoutMode {
    LIST,
    GRID,
}

class ChallengesLayoutStore(private val settings: Settings) {
    var layoutMode: ChallengesLayoutMode
        get() = when (settings.getString(KEY_LAYOUT, ChallengesLayoutMode.LIST.name)) {
            ChallengesLayoutMode.GRID.name -> ChallengesLayoutMode.GRID
            else -> ChallengesLayoutMode.LIST
        }
        set(value) = settings.putString(KEY_LAYOUT, value.name)

    var layoutHintSeen: Boolean
        get() = settings.getBoolean(KEY_LAYOUT_HINT_SEEN, false)
        set(value) = settings.putBoolean(KEY_LAYOUT_HINT_SEEN, value)

    private companion object {
        const val KEY_LAYOUT = "challenges_layout_mode"
        const val KEY_LAYOUT_HINT_SEEN = "challenges_layout_hint_seen"
    }
}
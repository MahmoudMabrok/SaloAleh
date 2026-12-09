package tools.mo3ta.salo.data.league

import com.russhwolf.settings.Settings

class LeagueIntroStore(private val settings: Settings) {
    var coachMarkSeen: Boolean
        get() = settings.getBoolean(KEY_COACH_MARK_SEEN, false)
        set(value) = settings.putBoolean(KEY_COACH_MARK_SEEN, value)

    fun resetCoachMark() {
        settings.putBoolean(KEY_COACH_MARK_SEEN, false)
    }

    private companion object {
        const val KEY_COACH_MARK_SEEN = "league_coach_mark_seen"
    }
}
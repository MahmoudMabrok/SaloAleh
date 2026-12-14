package tools.mo3ta.salo.data.rajab

import com.russhwolf.settings.Settings

/** One-time Rajab works coach-mark (challenges entry → prep section). */
class RajabWorksIntroStore(private val settings: Settings) {
    var coachMarkSeen: Boolean
        get() = settings.getBoolean(KEY_COACH_MARK_SEEN, false)
        set(value) = settings.putBoolean(KEY_COACH_MARK_SEEN, value)

    private companion object {
        const val KEY_COACH_MARK_SEEN = "rajab_works_coach_mark_seen"
    }
}
package tools.mo3ta.salo.notification

data class NotificationMessage(
    val title: String,
    val body: String,
    val action: NotificationAction = NotificationAction.OPEN_LEADERBOARD,
    /** `RajabWirdId.wire` when a Rajab celebration push targets one wird. */
    val rajabWirdWire: String? = null,
)

enum class NotificationAction {
    OPEN_LEADERBOARD,
    OPEN_ACHIEVEMENTS,
    // Challenge actions open the relevant challenge screen and then surface its
    // own leaderboard sheet (used by the per-challenge daily "champion" pushes).
    OPEN_DHIKR_CHALLENGE,
    OPEN_BAQIYAT_CHALLENGE,
    OPEN_ISTIGHFAR_CHALLENGE,
    OPEN_QURAN_CHALLENGE,
    /** Daily khatma wird reminder — Quran screen with khatma card, not the challenge leaderboard. */
    OPEN_QURAN_KHATMA,
    OPEN_ZABAD_CHALLENGE,
    OPEN_GHARS_CHALLENGE,
    OPEN_ALF_HASANA_CHALLENGE,
    OPEN_KALIMAT_CHALLENGE,
    OPEN_HAWQALA_CHALLENGE,
    /** Rajab prep «أعمال رجب» / khatma (from celebration broadcast). */
    OPEN_RAMADAN_PREP_RAJAB,
    NONE;

    fun wireValue(): String = when (this) {
        OPEN_LEADERBOARD -> "open_leaderboard"
        OPEN_ACHIEVEMENTS -> "open_achievements"
        OPEN_DHIKR_CHALLENGE -> "open_dhikr_challenge"
        OPEN_BAQIYAT_CHALLENGE -> "open_baqiyat_challenge"
        OPEN_ISTIGHFAR_CHALLENGE -> "open_istighfar_challenge"
        OPEN_QURAN_CHALLENGE -> "open_quran_challenge"
        OPEN_QURAN_KHATMA -> "open_quran_khatma"
        OPEN_ZABAD_CHALLENGE -> "open_zabad_challenge"
        OPEN_GHARS_CHALLENGE -> "open_ghars_challenge"
        OPEN_ALF_HASANA_CHALLENGE -> "open_alf_hasana_challenge"
        OPEN_KALIMAT_CHALLENGE -> "open_kalimat_challenge"
        OPEN_HAWQALA_CHALLENGE -> "open_hawqala_challenge"
        OPEN_RAMADAN_PREP_RAJAB -> "open_ramadan_prep_rajab"
        NONE -> "none"
    }

    companion object {
        fun from(value: String?): NotificationAction = when (value) {
            "open_leaderboard" -> OPEN_LEADERBOARD
            "open_achievements" -> OPEN_ACHIEVEMENTS
            "open_dhikr_challenge" -> OPEN_DHIKR_CHALLENGE
            "open_baqiyat_challenge" -> OPEN_BAQIYAT_CHALLENGE
            "open_istighfar_challenge" -> OPEN_ISTIGHFAR_CHALLENGE
            "open_quran_challenge" -> OPEN_QURAN_CHALLENGE
            "open_quran_khatma" -> OPEN_QURAN_KHATMA
            "open_zabad_challenge" -> OPEN_ZABAD_CHALLENGE
            "open_ghars_challenge" -> OPEN_GHARS_CHALLENGE
            "open_alf_hasana_challenge" -> OPEN_ALF_HASANA_CHALLENGE
            "open_kalimat_challenge" -> OPEN_KALIMAT_CHALLENGE
            "open_hawqala_challenge" -> OPEN_HAWQALA_CHALLENGE
            "open_ramadan_prep_rajab" -> OPEN_RAMADAN_PREP_RAJAB
            "none" -> NONE
            else -> OPEN_LEADERBOARD
        }
    }
}

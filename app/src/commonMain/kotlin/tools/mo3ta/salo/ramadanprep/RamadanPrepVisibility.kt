package tools.mo3ta.salo.ramadanprep

/**
 * Pre-Ramadan window: Sha'ban (8) through Ramadan (9) inclusive.
 * Used by «يوميات رمضان» (#282) to dim the hub entry outside this window.
 * The prep screen itself does not gate on this — navigation is caller-controlled.
 */
fun isRamadanPrepSeasonVisible(
    hijriMonth: Int,
    forceVisible: Boolean = false,
): Boolean {
    if (forceVisible) return true
    return hijriMonth == SHA_BAN_MONTH || hijriMonth == RAMADAN_MONTH
}

fun currentRamadanPrepSeasonVisible(
    forceVisible: Boolean = false,
    hijriMonth: Int = todayHijriDate().month,
): Boolean = isRamadanPrepSeasonVisible(hijriMonth, forceVisible)

const val SHA_BAN_MONTH = 8
const val RAMADAN_MONTH = 9
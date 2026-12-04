package tools.mo3ta.salo.ramadanprep

/**
 * Pre-Ramadan window: Sha'ban (8) through Ramadan (9) inclusive.
 * Hidden outside that window unless [forceVisible] is set (debug / Compose preview).
 */
fun isRamadanPrepSeasonVisible(
    hijriMonth: Int,
    forceVisible: Boolean = false,
): Boolean {
    if (forceVisible) return true
    return hijriMonth == SHA_BAN_MONTH || hijriMonth == RAMADAN_MONTH
}

fun isRamadanPrepEntryVisible(
    forceVisible: Boolean,
    hijriMonth: Int = todayHijriDate().month,
): Boolean = isRamadanPrepSeasonVisible(hijriMonth, forceVisible)

const val SHA_BAN_MONTH = 8
const val RAMADAN_MONTH = 9
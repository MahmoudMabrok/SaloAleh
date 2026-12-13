package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.dailyWirdTarget
import tools.mo3ta.salo.domain.isWirdDone

data class RajabKhatmaWirdProgress(
    val todayNew: Int,
    val target: Int,
    val objectiveMet: Boolean,
)

/**
 * Rajab / Shaʿbān khatma wird from the shared [tools.mo3ta.salo.data.quran.KhatmaStore]
 * (same ledger as the Quran khatma challenge and Mushaf reader).
 */
fun rajabKhatmaWirdProgress(
    uniquePagesRead: Int,
    todayNew: Int,
    today: LocalDate,
    goalDate: LocalDate?,
    khatmaComplete: Boolean,
): RajabKhatmaWirdProgress {
    val target = if (goalDate != null && !khatmaComplete) {
        dailyWirdTarget(uniquePagesRead, todayNew, today, goalDate)
    } else {
        0
    }
    val safeToday = todayNew.coerceAtLeast(0)
    return RajabKhatmaWirdProgress(
        todayNew = safeToday,
        target = target,
        objectiveMet = isWirdDone(safeToday, target),
    )
}
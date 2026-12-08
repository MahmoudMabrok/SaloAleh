package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate

/** Quick duration chips when setting or editing a khatma plan. */
val KHATMA_DURATION_PRESET_DAYS: List<Int> = listOf(3, 7, 30)

const val KHATMA_DURATION_MIN_RECOMMENDED_DAYS = 3
const val KHATMA_DURATION_MAX_RECOMMENDED_DAYS = 30

data class KhatmaPlanFromDays(
    val goalDate: LocalDate,
    val inclusiveDays: Int,
    val pagesPerDay: Int,
)

/**
 * Build goal date and daily pages from an inclusive day count (today = day 1)
 * over [remainingAtDayStart] unique pages still to finish.
 */
fun khatmaPlanFromInclusiveDays(
    today: LocalDate,
    inclusiveDays: Int,
    remainingAtDayStart: Int,
): KhatmaPlanFromDays? {
    if (inclusiveDays < 1 || remainingAtDayStart <= 0) return null
    val goal = LocalDate.fromEpochDays(today.toEpochDays() + inclusiveDays - 1)
    val pages = ceilDiv(remainingAtDayStart, inclusiveDays)
    if (pages < 1) return null
    return KhatmaPlanFromDays(goal, inclusiveDays, pages)
}

/** Which preset matches [goalDate], if any. */
fun matchingDurationPreset(today: LocalDate, goalDate: LocalDate?): Int? {
    if (goalDate == null || goalDate < today) return null
    val days = daysUntilGoalInclusive(today, goalDate)
    return KHATMA_DURATION_PRESET_DAYS.firstOrNull { it == days }
}

fun isLongerThanRecommendedKhatmaPlan(inclusiveDays: Int): Boolean =
    inclusiveDays > KHATMA_DURATION_MAX_RECOMMENDED_DAYS
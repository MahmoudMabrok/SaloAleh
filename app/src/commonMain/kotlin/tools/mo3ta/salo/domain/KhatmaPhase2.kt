package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/** ceil(a / b) for positive integers. */
fun ceilDiv(numerator: Int, denominator: Int): Int {
    if (denominator <= 0 || numerator <= 0) return 0
    return (numerator + denominator - 1) / denominator
}

/**
 * Inclusive days from [today] through [goalDate]; must be today or later.
 */
fun daysUntilGoalInclusive(today: LocalDate, goalDate: LocalDate): Int {
    if (goalDate < today) return 0
    return today.daysUntil(goalDate) + 1
}

/**
 * Daily wird at the start of [today]: remaining unique pages at day start ÷ days left
 * (including today) toward [goalDate], rounded up.
 */
fun remainingPagesAtDayStart(uniquePagesRead: Int, newUniquePagesToday: Int): Int =
    (KHATMA_PAGE_COUNT - uniquePagesRead + newUniquePagesToday).coerceAtLeast(0)

fun dailyWirdTarget(
    uniquePagesRead: Int,
    newUniquePagesToday: Int,
    today: LocalDate,
    goalDate: LocalDate,
): Int {
    if (goalDate < today) return 0
    val remainingAtStart = remainingPagesAtDayStart(uniquePagesRead, newUniquePagesToday)
    val daysLeft = daysUntilGoalInclusive(today, goalDate)
    return ceilDiv(remainingAtStart, daysLeft)
}

/**
 * Finish date that yields [pagesPerDay] as today's wird (ceil remaining ÷ pages per day,
 * counting today as day 1 through goal inclusive).
 */
fun goalDateForDailyWird(
    uniquePagesRead: Int,
    newUniquePagesToday: Int,
    today: LocalDate,
    pagesPerDay: Int,
): LocalDate? {
    val remaining = remainingPagesAtDayStart(uniquePagesRead, newUniquePagesToday)
    if (remaining <= 0 || pagesPerDay < 1) return null
    val capped = pagesPerDay.coerceAtMost(remaining)
    val daysNeeded = ceilDiv(remaining, capped)
    return LocalDate.fromEpochDays(today.toEpochDays() + daysNeeded - 1)
}

/** Returns null when [pagesPerDay] is outside 1..[remainingAtDayStart]. */
fun validWirdPagesPerDay(pagesPerDay: Int, remainingAtDayStart: Int): Int? {
    if (remainingAtDayStart <= 0 || pagesPerDay < 1 || pagesPerDay > remainingAtDayStart) return null
    return pagesPerDay
}

/** Progress toward today's wird (new unique pages today ÷ target). */
fun wirdProgressFraction(newUniquePagesToday: Int, target: Int): Float {
    if (target <= 0) return 0f
    return (newUniquePagesToday.toFloat() / target).coerceIn(0f, 1f)
}

fun isWirdDone(newUniquePagesToday: Int, target: Int): Boolean =
    target > 0 && newUniquePagesToday >= target

/**
 * Rolling average of new khatma pages per day over the last [windowDays] Cairo days
 * (including today), or fewer days since [khatmaStart] when the khatma is younger.
 */
fun averageNewPagesPerDay(
    dailyNewPages: Map<LocalDate, Int>,
    today: LocalDate,
    khatmaStart: LocalDate,
    windowDays: Int = 7,
): Double? {
    val daysSinceStart = khatmaDays(khatmaStart, today)
    val span = minOf(windowDays, daysSinceStart).coerceAtLeast(1)
    var sum = 0
    var cursor = today
    repeat(span) {
        sum += dailyNewPages[cursor] ?: 0
        cursor = LocalDate.fromEpochDays(cursor.toEpochDays() - 1)
    }
    val avg = sum.toDouble() / span
    return if (avg > 0.0) avg else null
}

data class KhatmaFinishForecast(
    val averagePagesPerDay: Double,
    val projectedFinishDate: LocalDate,
    val onTrack: Boolean?,
)

/**
 * Projects a finish date from [averagePagesPerDay]. Returns null when there is no
 * positive reading pace. [goalDate] drives [KhatmaFinishForecast.onTrack].
 */
fun khatmaFinishForecast(
    remainingPages: Int,
    today: LocalDate,
    averagePagesPerDay: Double,
    goalDate: LocalDate?,
): KhatmaFinishForecast? {
    if (remainingPages <= 0 || averagePagesPerDay <= 0.0) return null
    val daysNeeded = kotlin.math.ceil(remainingPages / averagePagesPerDay).toInt().coerceAtLeast(1)
    val projected = LocalDate.fromEpochDays(today.toEpochDays() + daysNeeded)
    val onTrack = goalDate?.let { projected <= it }
    return KhatmaFinishForecast(averagePagesPerDay, projected, onTrack)
}

/** Whether a local wird reminder should fire at the chosen time. */
fun shouldSendKhatmaWirdReminder(
    reminderEnabled: Boolean,
    hasUnreadPages: Boolean,
    goalDate: LocalDate?,
    today: LocalDate,
    todayWirdTarget: Int,
    newUniquePagesToday: Int,
): Boolean {
    if (!reminderEnabled || !hasUnreadPages) return false
    if (goalDate != null && goalDate >= today && isWirdDone(newUniquePagesToday, todayWirdTarget)) {
        return false
    }
    return true
}
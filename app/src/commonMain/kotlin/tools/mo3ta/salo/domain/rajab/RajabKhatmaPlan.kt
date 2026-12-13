package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.domain.ceilDiv
import tools.mo3ta.salo.domain.dailyWirdTarget
import tools.mo3ta.salo.domain.daysUntilGoalInclusive
import tools.mo3ta.salo.domain.remainingPagesAtDayStart

data class RajabKhatmaPlan(
    val goalDate: LocalDate,
    val pagesPerDay: Int,
    val hijriYear: Int,
)

/**
 * Plan to finish the open khatma on the last day of Rajab [hijriYear], using today's Cairo date.
 * Returns null when the goal date is already in the past or there is nothing left to read.
 */
fun khatmaPlanForRajabEnd(
    today: LocalDate,
    hijriYear: Int,
    uniquePagesRead: Int,
    newUniquePagesToday: Int,
): RajabKhatmaPlan? {
    val goalDate = lastDayOfRajabGregorian(hijriYear)
    if (goalDate < today) return null
    val remainingAtStart = remainingPagesAtDayStart(uniquePagesRead, newUniquePagesToday)
    if (remainingAtStart <= 0) return null
    val pages = dailyWirdTarget(uniquePagesRead, newUniquePagesToday, today, goalDate)
    if (pages <= 0) return null
  return RajabKhatmaPlan(goalDate = goalDate, pagesPerDay = pages, hijriYear = hijriYear)
}

fun khatmaPagesRemaining(uniquePagesRead: Int, newUniquePagesToday: Int): Int =
    (KHATMA_PAGE_COUNT - uniquePagesRead + newUniquePagesToday).coerceAtLeast(0)

/** Pages still needed today if splitting evenly across days left including today. */
fun previewRajabKhatmaPagesPerDay(
    today: LocalDate,
    hijriYear: Int,
    uniquePagesRead: Int,
): Int? {
    val goalDate = lastDayOfRajabGregorian(hijriYear)
    if (goalDate < today) return null
    val remaining = (KHATMA_PAGE_COUNT - uniquePagesRead).coerceAtLeast(0)
    if (remaining <= 0) return null
    val daysLeft = daysUntilGoalInclusive(today, goalDate)
    return ceilDiv(remaining, daysLeft)
}

fun khatmaPlanForShabanEnd(
    today: LocalDate,
    hijriYear: Int,
    uniquePagesRead: Int,
    newUniquePagesToday: Int,
): RajabKhatmaPlan? {
    val goalDate = lastDayOfShabanGregorian(hijriYear)
    if (goalDate < today) return null
    val remainingAtStart = remainingPagesAtDayStart(uniquePagesRead, newUniquePagesToday)
    if (remainingAtStart <= 0) return null
    val pages = dailyWirdTarget(uniquePagesRead, newUniquePagesToday, today, goalDate)
    if (pages <= 0) return null
    return RajabKhatmaPlan(goalDate = goalDate, pagesPerDay = pages, hijriYear = hijriYear)
}

fun previewShabanKhatmaPagesPerDay(
    today: LocalDate,
    hijriYear: Int,
    uniquePagesRead: Int,
): Int? {
    val goalDate = lastDayOfShabanGregorian(hijriYear)
    if (goalDate < today) return null
    val remaining = (KHATMA_PAGE_COUNT - uniquePagesRead).coerceAtLeast(0)
    if (remaining <= 0) return null
    val daysLeft = daysUntilGoalInclusive(today, goalDate)
    return ceilDiv(remaining, daysLeft)
}
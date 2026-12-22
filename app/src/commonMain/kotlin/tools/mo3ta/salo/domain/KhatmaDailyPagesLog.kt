package tools.mo3ta.salo.domain

import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.domain.rajab.formatGregorianDateLine
import tools.mo3ta.salo.domain.rajab.toArabicDigits

/** Pulse chart span (Cairo days, inclusive of today). */
const val KHATMA_PULSE_WINDOW_DAYS = 21

/** Max rows in the daily reading log list. */
const val KHATMA_LOG_MAX_ENTRIES = 14

data class KhatmaPulseBar(
    val date: LocalDate,
    val pages: Int,
    val isToday: Boolean,
)

data class KhatmaDailyLogEntry(
    val date: LocalDate,
    val pages: Int,
    val isToday: Boolean,
    val isMissed: Boolean,
    val dateLabel: String,
    val pagesLabel: String,
)

data class KhatmaDailyPagesLogSummary(
    val activeDaysInWindow: Int,
    val activeDaysLabel: String,
    val averagePagesLabel: String,
    val bestDayPages: Int,
    val bestDayLabel: String,
    val missedDaysInWindow: Int,
    val missedDaysLabel: String,
)

/** Streak and consistency computed over the khatma span through [today]. */
data class KhatmaReadingConsistency(
    val currentStreakDays: Int,
    val currentStreakLabel: String,
    val longestStreakDays: Int,
    val longestStreakLabel: String,
    val consistencyPercent: Int,
    val consistencyLabel: String,
    /** True when today has no pages yet but yesterday ended a positive streak. */
    val streakAtRiskToday: Boolean,
)

/** Drives a short encouragement line in the log section (no shaming). */
enum class KhatmaDailyLogEncouragement {
    FreshStart,
    KeepTodayAlive,
    BuildingHabit,
    OnARoll,
    Champion,
}

data class KhatmaDailyPagesLogModel(
    val pulseBars: List<KhatmaPulseBar>,
    val entries: List<KhatmaDailyLogEntry>,
    val summary: KhatmaDailyPagesLogSummary,
    val consistency: KhatmaReadingConsistency,
    val encouragement: KhatmaDailyLogEncouragement,
    val dailyGoal: Int,
    val isEmpty: Boolean,
    val windowDays: Int,
    val pulseMaxPages: Int,
)

/**
 * Builds pulse + log presentation from the persisted per-khatma daily new-page map
 * (`KhatmaStore.dailyLog`). Days with no reading are kept in the pulse as zero-height bars.
 */
fun buildKhatmaDailyPagesLog(
    dailyNewPages: Map<LocalDate, Int>,
    today: LocalDate,
    khatmaStart: LocalDate,
    windowDays: Int = KHATMA_PULSE_WINDOW_DAYS,
    dailyGoal: Int = 0,
): KhatmaDailyPagesLogModel {
    val span = minOf(windowDays, khatmaDays(khatmaStart, today)).coerceAtLeast(1)
    val bars = ArrayList<KhatmaPulseBar>(span)
    var cursor = today
    repeat(span) {
        if (cursor >= khatmaStart) {
            bars.add(
                KhatmaPulseBar(
                    date = cursor,
                    pages = (dailyNewPages[cursor] ?: 0).coerceAtLeast(0),
                    isToday = cursor == today,
                ),
            )
        }
        cursor = LocalDate.fromEpochDays(cursor.toEpochDays() - 1)
    }

    val listSpan = minOf(KHATMA_LOG_MAX_ENTRIES, khatmaDays(khatmaStart, today)).coerceAtLeast(1)
    val entries = ArrayList<KhatmaDailyLogEntry>(listSpan)
    var listCursor = today
    repeat(listSpan) {
        if (listCursor >= khatmaStart) {
            val pages = (dailyNewPages[listCursor] ?: 0).coerceAtLeast(0)
            val missed = pages == 0
            entries.add(
                KhatmaDailyLogEntry(
                    date = listCursor,
                    pages = pages,
                    isToday = listCursor == today,
                    isMissed = missed,
                    dateLabel = formatKhatmaDailyLogDateLabel(listCursor, today),
                    pagesLabel = if (missed) {
                        formatKhatmaMissedReadingLabel(listCursor == today)
                    } else {
                        formatKhatmaNewPagesCountLabel(pages)
                    },
                ),
            )
        }
        listCursor = LocalDate.fromEpochDays(listCursor.toEpochDays() - 1)
    }

    val countsInWindow = bars.map { it.pages }
    val activeDays = countsInWindow.count { it > 0 }
    val missedDays = countsInWindow.count { it == 0 }
    val totalInWindow = countsInWindow.sum()
    val avg = if (activeDays > 0) totalInWindow.toDouble() / activeDays else 0.0
    val best = countsInWindow.maxOrNull() ?: 0
    val goal = dailyGoal.coerceAtLeast(0)
    val pulseMax = maxOf(countsInWindow.maxOrNull() ?: 0, goal, 1)

    val consistency = buildKhatmaReadingConsistency(dailyNewPages, today, khatmaStart, activeDays, span)
    val encouragement = pickKhatmaLogEncouragement(consistency, activeDays, missedDays)

    val summary = KhatmaDailyPagesLogSummary(
        activeDaysInWindow = activeDays,
        activeDaysLabel = formatKhatmaActiveDaysLabel(activeDays),
        averagePagesLabel = formatKhatmaAveragePagesLabel(avg),
        bestDayPages = best,
        bestDayLabel = formatKhatmaNewPagesCountLabel(best),
        missedDaysInWindow = missedDays,
        missedDaysLabel = formatKhatmaActiveDaysLabel(missedDays),
    )

    val isEmpty = activeDays == 0 && countsInWindow.all { it == 0 }

    return KhatmaDailyPagesLogModel(
        pulseBars = bars,
        entries = entries,
        summary = summary,
        consistency = consistency,
        encouragement = encouragement,
        dailyGoal = goal,
        isEmpty = isEmpty,
        windowDays = span,
        pulseMaxPages = pulseMax,
    )
}

private fun buildKhatmaReadingConsistency(
    dailyNewPages: Map<LocalDate, Int>,
    today: LocalDate,
    khatmaStart: LocalDate,
    activeDaysInWindow: Int,
    windowDays: Int,
): KhatmaReadingConsistency {
    val longest = longestReadingStreak(dailyNewPages, khatmaStart, today)
    val todayPages = (dailyNewPages[today] ?: 0).coerceAtLeast(0)
    val streakAtRisk = todayPages == 0 && currentReadingStreak(dailyNewPages, today, khatmaStart, includeToday = false) > 0
    val current = if (todayPages > 0) {
        currentReadingStreak(dailyNewPages, today, khatmaStart, includeToday = true)
    } else {
        currentReadingStreak(dailyNewPages, today, khatmaStart, includeToday = false)
    }
    val percent = if (windowDays > 0) {
        ((activeDaysInWindow * 100.0) / windowDays).toInt().coerceIn(0, 100)
    } else {
        0
    }
    return KhatmaReadingConsistency(
        currentStreakDays = current,
        currentStreakLabel = formatKhatmaConsecutiveDaysLabel(current),
        longestStreakDays = longest,
        longestStreakLabel = formatKhatmaConsecutiveDaysLabel(longest),
        consistencyPercent = percent,
        consistencyLabel = "${percent.toArabicDigits()}٪",
        streakAtRiskToday = streakAtRisk,
    )
}

private fun pickKhatmaLogEncouragement(
    consistency: KhatmaReadingConsistency,
    activeDays: Int,
    missedDays: Int,
): KhatmaDailyLogEncouragement = when {
    activeDays == 0 -> KhatmaDailyLogEncouragement.FreshStart
    consistency.streakAtRiskToday -> KhatmaDailyLogEncouragement.KeepTodayAlive
    consistency.currentStreakDays >= 7 -> KhatmaDailyLogEncouragement.Champion
    consistency.currentStreakDays >= 3 -> KhatmaDailyLogEncouragement.OnARoll
    missedDays > activeDays -> KhatmaDailyLogEncouragement.BuildingHabit
    else -> KhatmaDailyLogEncouragement.BuildingHabit
}

/** Consecutive days with new pages, walking back from [today] (optionally counting today). */
fun currentReadingStreak(
    dailyNewPages: Map<LocalDate, Int>,
    today: LocalDate,
    khatmaStart: LocalDate,
    includeToday: Boolean,
): Int {
    var streak = 0
    var cursor = if (includeToday) today else LocalDate.fromEpochDays(today.toEpochDays() - 1)
    while (cursor >= khatmaStart) {
        if ((dailyNewPages[cursor] ?: 0) > 0) {
            streak++
            cursor = LocalDate.fromEpochDays(cursor.toEpochDays() - 1)
        } else {
            break
        }
    }
    return streak
}

fun longestReadingStreak(
    dailyNewPages: Map<LocalDate, Int>,
    khatmaStart: LocalDate,
    through: LocalDate,
): Int {
    var best = 0
    var run = 0
    var cursor = khatmaStart
    while (cursor <= through) {
        if ((dailyNewPages[cursor] ?: 0) > 0) {
            run++
            best = maxOf(best, run)
        } else {
            run = 0
        }
        cursor = LocalDate.fromEpochDays(cursor.toEpochDays() + 1)
    }
    return best
}

/** Noun phrase for NEW khatma pages on one day (Arabic copy rules). */
fun formatKhatmaNewPagesCountLabel(count: Int): String = when (count) {
    1 -> "صفحة واحدة"
    2 -> "صفحتان"
    in 3..10 -> "${count.toArabicDigits()} صفحات"
    else -> "${count.toArabicDigits()} صفحة"
}

fun formatKhatmaActiveDaysLabel(n: Int): String {
    val mod100 = n % 100
    return when {
        mod100 in 3..10 -> "${n.toArabicDigits()} أيام"
        mod100 == 1 && n != 11 -> "يوم واحد"
        mod100 == 2 && n != 12 -> "يومان"
        n == 0 -> "٠ يومًا"
        else -> "${n.toArabicDigits()} يومًا"
    }
}

fun formatKhatmaDailyLogDateLabel(date: LocalDate, today: LocalDate): String {
    if (date == today) return "اليوم"
    val yesterday = LocalDate.fromEpochDays(today.toEpochDays() - 1)
    if (date == yesterday) return "أمس"
    return formatGregorianDateLine(date)
}

fun formatKhatmaAveragePagesLabel(avg: Double): String {
    if (avg <= 0.0) return "٠"
    val whole = kotlin.math.floor(avg).toInt()
    val tenth = kotlin.math.round((avg - whole) * 10).toInt().coerceIn(0, 9)
    return if (tenth == 0) {
        whole.toArabicDigits()
    } else {
        "${whole.toArabicDigits()}٫${tenth.toArabicDigits()}"
    }
}

/** Gentle copy for a day with no logged pages (not punitive). */
fun formatKhatmaMissedReadingLabel(isToday: Boolean): String =
    if (isToday) "اقرأ اليوم لتحافظ على الخط" else "لم يُسجَّل قراءة"

fun formatKhatmaMissedDaysLabel(n: Int): String {
    val mod100 = n % 100
    return when {
        n == 0 -> "٠ يوم"
        mod100 in 3..10 -> "${n.toArabicDigits()} أيام بلا قراءة"
        mod100 == 1 && n != 11 -> "يوم بلا قراءة"
        mod100 == 2 && n != 12 -> "يومان بلا قراءة"
        else -> "${n.toArabicDigits()} يومًا بلا قراءة"
    }
}

/** Consecutive active reading days (for streak chips). */
fun formatKhatmaConsecutiveDaysLabel(n: Int): String {
    val mod100 = n % 100
    return when {
        n == 0 -> "٠ يوم"
        mod100 in 3..10 -> "${n.toArabicDigits()} أيام متواصلة"
        mod100 == 1 && n != 11 -> "يوم متواصل"
        mod100 == 2 && n != 12 -> "يومان متواصلان"
        else -> "${n.toArabicDigits()} يومًا متواصلاً"
    }
}
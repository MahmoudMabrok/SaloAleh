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
    val dateLabel: String,
    val pagesLabel: String,
)

data class KhatmaDailyPagesLogSummary(
    val activeDaysInWindow: Int,
    val activeDaysLabel: String,
    val averagePagesLabel: String,
    val bestDayPages: Int,
    val bestDayLabel: String,
)

data class KhatmaDailyPagesLogModel(
    val pulseBars: List<KhatmaPulseBar>,
    val entries: List<KhatmaDailyLogEntry>,
    val summary: KhatmaDailyPagesLogSummary,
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

    val entries = dailyNewPages
        .filter { (date, count) -> count > 0 && date >= khatmaStart && date <= today }
        .map { (date, pages) ->
            KhatmaDailyLogEntry(
                date = date,
                pages = pages,
                isToday = date == today,
                dateLabel = formatKhatmaDailyLogDateLabel(date, today),
                pagesLabel = formatKhatmaNewPagesCountLabel(pages),
            )
        }
        .sortedByDescending { it.date }
        .take(KHATMA_LOG_MAX_ENTRIES)

    val countsInWindow = bars.map { it.pages }
    val activeDays = countsInWindow.count { it > 0 }
    val totalInWindow = countsInWindow.sum()
    val avg = if (activeDays > 0) totalInWindow.toDouble() / activeDays else 0.0
    val best = countsInWindow.maxOrNull() ?: 0
    val goal = dailyGoal.coerceAtLeast(0)
    val pulseMax = maxOf(countsInWindow.maxOrNull() ?: 0, goal, 1)

    val summary = KhatmaDailyPagesLogSummary(
        activeDaysInWindow = activeDays,
        activeDaysLabel = formatKhatmaActiveDaysLabel(activeDays),
        averagePagesLabel = formatKhatmaAveragePagesLabel(avg),
        bestDayPages = best,
        bestDayLabel = formatKhatmaNewPagesCountLabel(best),
    )

    val isEmpty = entries.isEmpty() && countsInWindow.all { it == 0 }

    return KhatmaDailyPagesLogModel(
        pulseBars = bars,
        entries = entries,
        summary = summary,
        dailyGoal = goal,
        isEmpty = isEmpty,
        windowDays = span,
        pulseMaxPages = pulseMax,
    )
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
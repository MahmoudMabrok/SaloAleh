package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.LocalDate

/** Sadaqa month lines on a prep works card (personal + community month; today lines use shared fields). */
data class RajabSadaqaCardSnapshot(
    val hijriMonthLabel: String = "",
    val personalMonthTotal: Long = 0,
    val communityMonthTotal: Long = 0,
)

/** Hijri month bucket for [prepMonth] on [today] (Rajab or Shaʿbān prep window only). */
fun rajabHijriMonthForPrepMonth(prepMonth: RajabPrepMonth, today: LocalDate): RajabHijriMonth? {
    val key = hijriMonthKeyForPrepMonth(prepMonth, today) ?: return null
    val (year, month) = parseHijriMonthKey(key) ?: return null
    return RajabHijriMonth(year = year, month = month)
}

/**
 * Community month total from `rajab/latest.json` applies only when that snapshot’s Hijri month
 * matches the card’s prep month (current Cairo Hijri month on the server).
 */
fun communitySadaqaMonthForPrepMonth(
    prepMonth: RajabPrepMonth,
    today: LocalDate,
    serverMonthAmount: Long,
): Long {
    val prepKey = hijriMonthKeyForPrepMonth(prepMonth, today) ?: return 0L
    val cairo = rajabHijriMonthForCairoDate(today)
    val todayKey = hijriMonthKey(cairo.year, cairo.month)
    return if (prepKey == todayKey) serverMonthAmount.coerceAtLeast(0) else 0L
}

fun rajabSadaqaCardSnapshot(
    prepMonth: RajabPrepMonth,
    today: LocalDate,
    personalMonthTotal: Long,
    communityMonthFromServer: Long,
): RajabSadaqaCardSnapshot {
    val hijriMonth = rajabHijriMonthForPrepMonth(prepMonth, today)
    val label = hijriMonth?.let { formatHijriMonthLabelArabic(it.month) }.orEmpty()
    val communityMonth = communitySadaqaMonthForPrepMonth(
        prepMonth = prepMonth,
        today = today,
        serverMonthAmount = communityMonthFromServer,
    )
    return RajabSadaqaCardSnapshot(
        hijriMonthLabel = label,
        personalMonthTotal = personalMonthTotal.coerceAtLeast(0),
        communityMonthTotal = communityMonth,
    )
}

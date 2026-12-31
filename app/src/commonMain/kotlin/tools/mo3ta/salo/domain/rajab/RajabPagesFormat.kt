package tools.mo3ta.salo.domain.rajab

/** Noun only: صفحة / صفحتان / صفحات (3–10 plural; 11+ and 1 use صفحة). */
fun rajabQuranPageNoun(count: Int): String = when (count) {
    2 -> "صفحتان"
    in 3..10 -> "صفحات"
    else -> "صفحة"
}

/** For goal CTAs: «٥ صفحات يوميًا» / «١٥ صفحة يوميًا». */
fun formatRajabPagesPerDay(count: Int): String {
    val digits = count.toArabicDigits()
    return when (count) {
        2 -> "$digits صفحتان يوميًا"
        in 3..10 -> "$digits صفحات يوميًا"
        else -> "$digits صفحة يوميًا"
    }
}

/** Progress line: «٦ من ١٠ صفحات اليوم». */
fun formatRajabKhatmaDailyProgress(today: Int, target: Int): String {
    val noun = rajabQuranPageNoun(target)
    return "${today.toArabicDigits()} من ${target.toArabicDigits()} $noun اليوم"
}

/** «صفحة واحدة دون تكرار» / «٤٥ صفحة دون تكرار» for the Hijri-month distinct Mushaf total. */
fun formatRajabDistinctMushafPagesPhrase(count: Int): String = when (count) {
    0 -> "${formatIntArabicIndicGrouped(0)} صفحة دون تكرار"
    1 -> "صفحة واحدة دون تكرار"
    2 -> "${count.toArabicDigits()} صفحتان دون تكرار"
    in 3..10 -> "${formatIntArabicIndicGrouped(count)} صفحات دون تكرار"
    else -> "${formatIntArabicIndicGrouped(count)} صفحة دون تكرار"
}

fun formatRajabKhatmaCertificateDistinctPagesValue(
    completionDays: Int,
    distinctMushafPages: Int,
): String {
    val days = formatRajabWirdCompletionDaysLabel(completionDays)
    if (distinctMushafPages <= 0) return days
    return "$days، ${formatRajabDistinctMushafPagesPhrase(distinctMushafPages)}"
}

fun formatRajabSalawatDailyProgress(today: Int, target: Int): String =
    "${today.toArabicDigits()} من ${target.toArabicDigits()}"
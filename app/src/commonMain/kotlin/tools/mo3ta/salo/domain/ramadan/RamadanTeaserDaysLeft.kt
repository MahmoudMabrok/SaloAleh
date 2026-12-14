package tools.mo3ta.salo.domain.ramadan

import tools.mo3ta.salo.domain.rajab.toArabicDigits

/**
 * Arabic «days left» phrase for the Ramadan prep entry card (without the prepare suffix).
 * When [daysUntil] is 1, the UI uses [ramadan_teaser_caption_tomorrow] instead.
 */
fun ramadanTeaserDaysLeftArabic(daysUntil: Int): String {
    require(daysUntil >= 2) { "daysUntil must be >= 2; use tomorrow caption for 1" }
    if (daysUntil == 2) return "باقي يومان"
    val unit = ramadanTeaserDayUnitArabic(daysUntil)
    return "باقي ${daysUntil.toArabicDigits()} $unit"
}

internal fun ramadanTeaserDayUnitArabic(n: Int): String {
    val mod100 = n % 100
    return when {
        mod100 in 3..10 -> "أيام"
        mod100 == 1 && n != 11 -> "يوم واحد"
        mod100 == 2 && n != 12 -> "يومان"
        else -> "يومًا"
    }
}
package tools.mo3ta.salo.domain.ramadan

/** Ten core deeds that drive the daily progress ring. */
enum class RamadanCoreDeed(val bit: Int) {
    Fajr(1 shl 0),
    Dhuhr(1 shl 1),
    Asr(1 shl 2),
    Maghrib(1 shl 3),
    Isha(1 shl 4),
    MorningAdhkar(1 shl 5),
    EveningAdhkar(1 shl 6),
    AfterPrayerAdhkar(1 shl 7),
    QuranWird(1 shl 8),
    Charity(1 shl 9),
    ;

    companion object {
        const val TOTAL = 10
        val entriesOrdered = entries.toList()
    }
}

/** Extra checklist rows persisted but not counted in the ring. Append only — ordinals are stored. */
enum class RamadanExtraDeed {
    Taraweeh,
    Suhoor,
    IftarGuest,
    Kinship,
    /** Last-ten nights qiyam (phase 2). */
    Qiyam,
    Itikaf,
    LaylatAlQadrDua,
    ZakatFitr,
}

const val RAMADAN_STREAK_MIN_SCORE = 7
const val RAMADAN_DAILY_GOAL_SCORE = RamadanCoreDeed.TOTAL

fun ramadanScoreFromMask(mask: Int): Int =
    RamadanCoreDeed.entriesOrdered.count { deed -> mask and deed.bit != 0 }

fun ramadanCountsForStreak(score: Int): Boolean = score >= RAMADAN_STREAK_MIN_SCORE

fun ramadanScorePercent(score: Int): Int =
    if (RAMADAN_DAILY_GOAL_SCORE <= 0) 0 else (score * 100 / RAMADAN_DAILY_GOAL_SCORE)
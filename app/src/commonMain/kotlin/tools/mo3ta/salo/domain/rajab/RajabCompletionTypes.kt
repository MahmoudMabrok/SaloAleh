package tools.mo3ta.salo.domain.rajab

/** Canonical RTDB keys under `rajab/completions/{type}/…` (also used in `latest.json`). */
object RajabCompletionTypes {
    const val KHATMA_WIRD = "khatmaWird"
    const val KHATMA_SEASON = "khatma"
    const val BAQARA = "baqara"
    const val SALAWAT_1000 = "salawat1000"
    const val ADHKAR_SABAH = "adhkarSabah"
    const val ADHKAR_MASA = "adhkarMasa"
    const val SADAQAH = "sadaqah"
    const val SILAT_RAHIM = "silatRahim"
    const val QIYAM_LAYL = "qiyamLayl"

    val dailyCountTypes: List<String> = listOf(
        KHATMA_WIRD,
        BAQARA,
        SALAWAT_1000,
        ADHKAR_SABAH,
        ADHKAR_MASA,
        SADAQAH,
        SILAT_RAHIM,
        QIYAM_LAYL,
    )

    private val legacyAliases: Map<String, String> = mapOf(
        "khatma_wird" to KHATMA_WIRD,
        "albaqara" to BAQARA,
        "salawat_1000" to SALAWAT_1000,
        "adhkar_morning" to ADHKAR_SABAH,
        "adhkar_evening" to ADHKAR_MASA,
        "qiyam_layl" to QIYAM_LAYL,
    )

    private val isoDateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun isIsoCairoDate(periodKey: String): Boolean = isoDateRegex.matches(periodKey)

    /** Whole-khatma completions use `{n}:{start}:{end}` as [periodKey], not a Cairo day. */
    fun isKhatmaSeasonPeriod(periodKey: String): Boolean =
        periodKey.contains(':') && !isIsoCairoDate(periodKey)

    /**
     * Maps raw RTDB [type] + [periodKey] to a canonical daily count type, or null when the row is
     * not a daily wird (e.g. season khatma under [KHATMA_SEASON]).
     */
    fun canonicalDailyType(type: String, periodKey: String): String? {
        val trimmed = type.trim()
        when {
            trimmed == KHATMA_SEASON && isIsoCairoDate(periodKey) -> return KHATMA_WIRD
            trimmed == KHATMA_SEASON && isKhatmaSeasonPeriod(periodKey) -> return null
            legacyAliases.containsKey(trimmed) -> return legacyAliases.getValue(trimmed)
            dailyCountTypes.contains(trimmed) -> return trimmed
            else -> return null
        }
    }

    fun canonicalTypeForAnnounce(type: String, periodKey: String): String? {
        val trimmed = type.trim()
        when {
            trimmed == KHATMA_SEASON && isKhatmaSeasonPeriod(periodKey) -> return KHATMA_SEASON
            trimmed == KHATMA_SEASON && isIsoCairoDate(periodKey) -> return null
        }
        val daily = canonicalDailyType(trimmed, periodKey) ?: return null
        return if (daily == KHATMA_WIRD) null else daily
    }
}
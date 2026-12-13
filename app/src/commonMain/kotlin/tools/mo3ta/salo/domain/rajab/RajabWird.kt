package tools.mo3ta.salo.domain.rajab

/** Stable ids for community-api `/rajab/wird/completion`. */
enum class RajabWirdId(val wire: String) {
    KhatmaWird("khatma_wird"),
    AlBaqara("albaqara"),
    Salawat1000("salawat_1000"),
    AdhkarMorning("adhkar_morning"),
    AdhkarEvening("adhkar_evening"),
    ;

    companion object {
        fun fromWire(raw: String): RajabWirdId? = entries.firstOrNull { it.wire == raw }
    }
}

const val RAJAB_SALAWAT_DAILY_TARGET = 1_000
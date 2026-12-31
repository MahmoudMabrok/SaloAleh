package tools.mo3ta.salo.domain.rajab

/** Local keys + mapping to RTDB `rajab/completions/{type}/{periodKey}/{uid}`. */
enum class RajabWirdId(val wire: String, val rtdbType: String) {
    KhatmaWird("khatma_wird", "khatmaWird"),
    AlBaqara("albaqara", "baqara"),
    Salawat1000("salawat_1000", "salawat1000"),
    AdhkarMorning("adhkar_morning", "adhkarSabah"),
    AdhkarEvening("adhkar_evening", "adhkarMasa"),
    Sadaqah("sadaqah", "sadaqah"),
    SilatRahim("silat_rahim", "silatRahim"),
    QiyamLayl("qiyam_layl", "qiyamLayl"),
    ;

    companion object {
        fun fromWire(raw: String): RajabWirdId? = entries.firstOrNull { it.wire == raw }
        fun fromRtdbType(type: String): RajabWirdId? = entries.firstOrNull { it.rtdbType == type }
    }
}

const val RAJAB_SALAWAT_DAILY_TARGET = 1_000
package tools.mo3ta.salo.domain.ramadan

/** Offline city preset (no GPS). Coordinates are for prayer-time math only. */
data class RamadanPrayerCity(
    val id: String,
    val nameAr: String,
    val latitude: Double,
    val longitude: Double,
)

val RAMADAN_DEFAULT_CITY_ID = "cairo"

val RAMADAN_PRAYER_CITIES: List<RamadanPrayerCity> = listOf(
    RamadanPrayerCity("cairo", "القاهرة", 30.0444, 31.2357),
    RamadanPrayerCity("alexandria", "الإسكندرية", 31.2001, 29.9187),
    RamadanPrayerCity("giza", "الجيزة", 30.0131, 31.2089),
    RamadanPrayerCity("mansoura", "المنصورة", 31.0409, 31.3785),
    RamadanPrayerCity("tanta", "طنطا", 30.7865, 31.0004),
    RamadanPrayerCity("aswan", "أسوان", 24.0889, 32.8998),
    RamadanPrayerCity("luxor", "الأقصر", 25.6872, 32.6396),
    RamadanPrayerCity("port_said", "بورسعيد", 31.2653, 32.3019),
    RamadanPrayerCity("suez", "السويس", 29.9668, 32.5498),
    RamadanPrayerCity("ismailia", "الإسماعيلية", 30.5965, 32.2715),
    RamadanPrayerCity("zagazig", "الزقازيق", 30.5877, 31.5020),
    RamadanPrayerCity("fayoum", "الفيوم", 29.3084, 30.8441),
    RamadanPrayerCity("asyut", "أسيوط", 27.1783, 31.1859),
    RamadanPrayerCity("minya", "المنيا", 28.1099, 30.7503),
    RamadanPrayerCity("banha", "بنها", 30.4660, 31.1837),
    RamadanPrayerCity("hurghada", "الغردقة", 27.2579, 33.8116),
    RamadanPrayerCity("sharm", "شرم الشيخ", 27.9158, 34.3300),
    RamadanPrayerCity("dammam", "الدمام", 26.3927, 49.9777),
    RamadanPrayerCity("dubai", "دبي", 25.2048, 55.2708),
    RamadanPrayerCity("riyadh", "الرياض", 24.7136, 46.6753),
    RamadanPrayerCity("amman", "عمّان", 31.9454, 35.9284),
    RamadanPrayerCity("beirut", "بيروت", 33.8938, 35.5018),
    RamadanPrayerCity("jerusalem", "القدس", 31.7683, 35.2137),
    RamadanPrayerCity("medina", "المدينة", 24.4672, 39.6111),
    RamadanPrayerCity("makkah", "مكة", 21.3891, 39.8579),
)

fun ramadanCityById(id: String?): RamadanPrayerCity =
    RAMADAN_PRAYER_CITIES.firstOrNull { it.id == id } ?: RAMADAN_PRAYER_CITIES.first()

enum class RamadanSuhoorLeadMinutes(val minutes: Int) {
    M15(15),
    M20(20),
    M30(30),
    ;

    companion object {
        fun fromStored(value: Int): RamadanSuhoorLeadMinutes =
            entries.firstOrNull { it.minutes == value } ?: M20
    }
}
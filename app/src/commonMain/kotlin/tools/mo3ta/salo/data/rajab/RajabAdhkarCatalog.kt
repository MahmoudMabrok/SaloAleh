package tools.mo3ta.salo.data.rajab

/**
 * Morning and evening adhkar from «حصن المسلم» (Saʿīd al-Qaḥṭānī).
 * Wording follows the printed book; items are omitted when wording cannot be verified.
 */
enum class RajabAdhkarPeriod { Morning, Evening }

data class RajabAdhkarItem(
    val id: String,
    val period: RajabAdhkarPeriod,
    val text: String,
    val source: String,
    val targetCount: Int,
) {
    /** Qurʾān pause glyphs (e.g. ۝) need a dedicated font; use line breaks and commas for readable UI. */
    fun textForUi(): String = text
        .replace(" ۝ ", "\n")
        .replace(" ۚ ", "، ")
        .replace(" ۗ ", "، ")
        .replace(" ۖ ", "، ")

    /** Short title when the card is collapsed after completion — never truncate full dhikr with an ellipsis. */
    fun collapsedLabel(): String = when {
        id.endsWith("_kursi") -> "آية الكرسي"
        id.endsWith("_ikhlas") -> "سورة الإخلاص"
        id.endsWith("_falaq") -> "سورة الفلق"
        id.endsWith("_nas") -> "سورة الناس"
        id.endsWith("_asbahna") -> "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ"
        id.endsWith("_amsayna") -> "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ"
        id.endsWith("_sayyid_istighfar") -> "سَيِّدُ الِاسْتِغْفَار"
        else -> textForUi().lineSequence().first()
    }
}

object RajabAdhkarCatalog {

    private const val MUAWWIDHAT_SOURCE =
        "أخرجه أبو داود ٥٠٨٢ والترمذي ٣٥٧٥، وحسّنه الترمذي"

    val items: List<RajabAdhkarItem> = listOf(
        RajabAdhkarItem(
            id = "morning_kursi",
            period = RajabAdhkarPeriod.Morning,
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            source = "سورة البقرة: ٢٥٥ — أخرجه النسائي في «الكبرى» ٩٩٢٨",
            targetCount = 1,
        ),
        RajabAdhkarItem(
            id = "morning_ikhlas",
            period = RajabAdhkarPeriod.Morning,
            text = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            source = MUAWWIDHAT_SOURCE,
            targetCount = 3,
        ),
        RajabAdhkarItem(
            id = "morning_falaq",
            period = RajabAdhkarPeriod.Morning,
            text = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
            source = MUAWWIDHAT_SOURCE,
            targetCount = 3,
        ),
        RajabAdhkarItem(
            id = "morning_nas",
            period = RajabAdhkarPeriod.Morning,
            text = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ",
            source = MUAWWIDHAT_SOURCE,
            targetCount = 3,
        ),
        RajabAdhkarItem(
            id = "morning_asbahna",
            period = RajabAdhkarPeriod.Morning,
            text = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَٰذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَٰذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ، رَبِّ أَعُوذُ بِكَ مِنَ الْكَسَلِ وَسُوءِ الْكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي الْقَبْرِ",
            source = "أخرجه مسلم ٢٧٢٣",
            targetCount = 1,
        ),
        RajabAdhkarItem(
            id = "morning_sayyid_istighfar",
            period = RajabAdhkarPeriod.Morning,
            text = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            source = "أخرجه البخاري ٦٣٠٦",
            targetCount = 1,
        ),
        RajabAdhkarItem(
            id = "evening_kursi",
            period = RajabAdhkarPeriod.Evening,
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            source = "سورة البقرة: ٢٥٥ — أخرجه النسائي في «الكبرى» ٩٩٢٨",
            targetCount = 1,
        ),
        RajabAdhkarItem(
            id = "evening_ikhlas",
            period = RajabAdhkarPeriod.Evening,
            text = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            source = MUAWWIDHAT_SOURCE,
            targetCount = 3,
        ),
        RajabAdhkarItem(
            id = "evening_falaq",
            period = RajabAdhkarPeriod.Evening,
            text = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
            source = MUAWWIDHAT_SOURCE,
            targetCount = 3,
        ),
        RajabAdhkarItem(
            id = "evening_nas",
            period = RajabAdhkarPeriod.Evening,
            text = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ",
            source = MUAWWIDHAT_SOURCE,
            targetCount = 3,
        ),
        RajabAdhkarItem(
            id = "evening_amsayna",
            period = RajabAdhkarPeriod.Evening,
            text = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَٰذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَٰذِهِ اللَّيْلَةِ وَشَرِّ مَا بَعْدَهَا، رَبِّ أَعُوذُ بِكَ مِنَ الْكَسَلِ وَسُوءِ الْكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي الْقَبْرِ",
            source = "أخرجه مسلم ٢٧٢٣",
            targetCount = 1,
        ),
        RajabAdhkarItem(
            id = "evening_sayyid_istighfar",
            period = RajabAdhkarPeriod.Evening,
            text = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            source = "أخرجه البخاري ٦٣٠٦",
            targetCount = 1,
        ),
    )

    fun forPeriod(period: RajabAdhkarPeriod): List<RajabAdhkarItem> =
        items.filter { it.period == period }
}
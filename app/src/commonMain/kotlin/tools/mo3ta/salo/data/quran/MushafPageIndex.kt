package tools.mo3ta.salo.data.quran

/**
 * Where a Madani mushaf page sits: juz, hizb, and the surah that opens the page.
 *
 * Copied from mushaf-text-customizable 1.6.0 so common code and iOS can name a
 * page without the Android reader. Surah ranges are `Quran.surahs` in
 * `SurahTable.kt`. Hizb starts are the `part == 0` rows of
 * `MushafDivisions.quarters` (kind JUZ or HIZB); juz is `(hizb + 1) / 2`,
 * which is the printed division the library documents — the `juz` column in
 * `hafs.tsv` disagrees at 9:93 (page 201 is juz 11, not 10).
 * [MushafPageIndexLibraryTest] checks this table against that library.
 */
object MushafPageIndex {
    const val PAGE_COUNT = 604
    const val JUZ_COUNT = 30
    const val HIZB_COUNT = 60

    /** Page (1..604) on which each hizb (1..60) begins. */
    private val hizbStartPages: IntArray = intArrayOf(
        1, 11, 22, 32, 42, 51, 62, 72, 82, 92,
        102, 112, 121, 132, 142, 151, 162, 173, 182, 192,
        201, 212, 222, 231, 242, 252, 262, 272, 282, 292,
        302, 312, 322, 332, 342, 352, 362, 371, 382, 392,
        402, 413, 422, 431, 442, 451, 462, 472, 482, 491,
        502, 513, 522, 531, 542, 553, 562, 572, 582, 591,
    )

    val surahs: List<MushafSurah> = listOf(
        MushafSurah(1, "الفاتحة", 1, 1),
        MushafSurah(2, "البقرة", 2, 49),
        MushafSurah(3, "آل عمران", 50, 76),
        MushafSurah(4, "النساء", 77, 106),
        MushafSurah(5, "المائدة", 106, 127),
        MushafSurah(6, "الأنعام", 128, 150),
        MushafSurah(7, "الأعراف", 151, 176),
        MushafSurah(8, "الأنفال", 177, 186),
        MushafSurah(9, "التوبة", 187, 207),
        MushafSurah(10, "يونس", 208, 221),
        MushafSurah(11, "هود", 221, 235),
        MushafSurah(12, "يوسف", 235, 248),
        MushafSurah(13, "الرعد", 249, 255),
        MushafSurah(14, "إبراهيم", 255, 261),
        MushafSurah(15, "الحجر", 262, 267),
        MushafSurah(16, "النحل", 267, 281),
        MushafSurah(17, "الإسراء", 282, 293),
        MushafSurah(18, "الكهف", 293, 304),
        MushafSurah(19, "مريم", 305, 312),
        MushafSurah(20, "طه", 312, 321),
        MushafSurah(21, "الأنبياء", 322, 331),
        MushafSurah(22, "الحج", 332, 341),
        MushafSurah(23, "المؤمنون", 342, 349),
        MushafSurah(24, "النور", 350, 359),
        MushafSurah(25, "الفرقان", 359, 366),
        MushafSurah(26, "الشعراء", 367, 376),
        MushafSurah(27, "النمل", 377, 385),
        MushafSurah(28, "القصص", 385, 396),
        MushafSurah(29, "العنكبوت", 396, 404),
        MushafSurah(30, "الروم", 404, 410),
        MushafSurah(31, "لقمان", 411, 414),
        MushafSurah(32, "السجدة", 415, 417),
        MushafSurah(33, "الأحزاب", 418, 427),
        MushafSurah(34, "سبأ", 428, 434),
        MushafSurah(35, "فاطر", 434, 440),
        MushafSurah(36, "يس", 440, 445),
        MushafSurah(37, "الصافات", 446, 452),
        MushafSurah(38, "ص", 453, 458),
        MushafSurah(39, "الزمر", 458, 467),
        MushafSurah(40, "غافر", 467, 476),
        MushafSurah(41, "فصلت", 477, 482),
        MushafSurah(42, "الشورى", 483, 489),
        MushafSurah(43, "الزخرف", 489, 495),
        MushafSurah(44, "الدخان", 496, 498),
        MushafSurah(45, "الجاثية", 499, 502),
        MushafSurah(46, "الأحقاف", 502, 506),
        MushafSurah(47, "محمد", 507, 510),
        MushafSurah(48, "الفتح", 511, 515),
        MushafSurah(49, "الحجرات", 515, 517),
        MushafSurah(50, "ق", 518, 520),
        MushafSurah(51, "الذاريات", 520, 523),
        MushafSurah(52, "الطور", 523, 525),
        MushafSurah(53, "النجم", 526, 528),
        MushafSurah(54, "القمر", 528, 531),
        MushafSurah(55, "الرحمن", 531, 534),
        MushafSurah(56, "الواقعة", 534, 537),
        MushafSurah(57, "الحديد", 537, 541),
        MushafSurah(58, "المجادلة", 542, 545),
        MushafSurah(59, "الحشر", 545, 548),
        MushafSurah(60, "الممتحنة", 549, 551),
        MushafSurah(61, "الصف", 551, 552),
        MushafSurah(62, "الجمعة", 553, 554),
        MushafSurah(63, "المنافقون", 554, 555),
        MushafSurah(64, "التغابن", 556, 557),
        MushafSurah(65, "الطلاق", 558, 559),
        MushafSurah(66, "التحريم", 560, 561),
        MushafSurah(67, "الملك", 562, 564),
        MushafSurah(68, "القلم", 564, 566),
        MushafSurah(69, "الحاقة", 566, 568),
        MushafSurah(70, "المعارج", 568, 570),
        MushafSurah(71, "نوح", 570, 571),
        MushafSurah(72, "الجن", 572, 573),
        MushafSurah(73, "المزمل", 574, 575),
        MushafSurah(74, "المدثر", 575, 577),
        MushafSurah(75, "القيامة", 577, 578),
        MushafSurah(76, "الإنسان", 578, 580),
        MushafSurah(77, "المرسلات", 580, 581),
        MushafSurah(78, "النبأ", 582, 583),
        MushafSurah(79, "النازعات", 583, 584),
        MushafSurah(80, "عبس", 585, 585),
        MushafSurah(81, "التكوير", 586, 586),
        MushafSurah(82, "الانفطار", 587, 587),
        MushafSurah(83, "المطففين", 587, 589),
        MushafSurah(84, "الانشقاق", 589, 589),
        MushafSurah(85, "البروج", 590, 590),
        MushafSurah(86, "الطارق", 591, 591),
        MushafSurah(87, "الأعلى", 591, 592),
        MushafSurah(88, "الغاشية", 592, 592),
        MushafSurah(89, "الفجر", 593, 594),
        MushafSurah(90, "البلد", 594, 594),
        MushafSurah(91, "الشمس", 595, 595),
        MushafSurah(92, "الليل", 595, 596),
        MushafSurah(93, "الضحى", 596, 596),
        MushafSurah(94, "الشرح", 596, 596),
        MushafSurah(95, "التين", 597, 597),
        MushafSurah(96, "العلق", 597, 597),
        MushafSurah(97, "القدر", 598, 598),
        MushafSurah(98, "البينة", 598, 599),
        MushafSurah(99, "الزلزلة", 599, 599),
        MushafSurah(100, "العاديات", 599, 600),
        MushafSurah(101, "القارعة", 600, 600),
        MushafSurah(102, "التكاثر", 600, 600),
        MushafSurah(103, "العصر", 601, 601),
        MushafSurah(104, "الهمزة", 601, 601),
        MushafSurah(105, "الفيل", 601, 601),
        MushafSurah(106, "قريش", 602, 602),
        MushafSurah(107, "الماعون", 602, 602),
        MushafSurah(108, "الكوثر", 602, 602),
        MushafSurah(109, "الكافرون", 603, 603),
        MushafSurah(110, "النصر", 603, 603),
        MushafSurah(111, "المسد", 603, 603),
        MushafSurah(112, "الإخلاص", 604, 604),
        MushafSurah(113, "الفلق", 604, 604),
        MushafSurah(114, "الناس", 604, 604),
    )

    fun hizbOf(page: Int): Int {
        require(page in 1..PAGE_COUNT)
        val index = hizbStartPages.indexOfLast { it <= page }
        return index + 1
    }

    fun juzOf(page: Int): Int = (hizbOf(page) + 1) / 2

    /** The surah that begins the page (the running head). Shared pages stay with the earlier surah. */
    fun surahOf(page: Int): MushafSurah {
        require(page in 1..PAGE_COUNT)
        return surahs.first { page in it.startPage..it.endPage }
    }

    fun place(page: Int): MushafPagePlace {
        val surah = surahOf(page)
        return MushafPagePlace(
            page = page,
            juz = juzOf(page),
            hizb = hizbOf(page),
            surahNumber = surah.number,
            surahName = surah.nameArabic,
        )
    }

    fun juzPages(juz: Int): IntRange {
        require(juz in 1..JUZ_COUNT)
        val start = hizbStartPages[(juz * 2) - 2]
        val end = if (juz == JUZ_COUNT) PAGE_COUNT else hizbStartPages[juz * 2] - 1
        return start..end
    }
}

data class MushafSurah(
    val number: Int,
    val nameArabic: String,
    val startPage: Int,
    val endPage: Int,
)

data class MushafPagePlace(
    val page: Int,
    val juz: Int,
    val hizb: Int,
    val surahNumber: Int,
    val surahName: String,
)

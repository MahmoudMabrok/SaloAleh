package tools.mo3ta.salo.domain.rajab

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RajabCompletionTypesTest {

    @Test
    fun canonicalDaily_mapsLegacyKhatmaOnIsoDate_toKhatmaWird() {
        assertEquals(
            RajabCompletionTypes.KHATMA_WIRD,
            RajabCompletionTypes.canonicalDailyType(RajabCompletionTypes.KHATMA_SEASON, "2026-12-14"),
        )
    }

    @Test
    fun canonicalDaily_seasonKhatma_isNotDailyCount() {
        assertNull(
            RajabCompletionTypes.canonicalDailyType(
                RajabCompletionTypes.KHATMA_SEASON,
                "1:2026-11-01:2026-12-10",
            ),
        )
    }

    @Test
    fun canonicalDaily_wireAliases_matchEnumRtdbTypes() {
        assertEquals(RajabCompletionTypes.BAQARA, RajabCompletionTypes.canonicalDailyType("albaqara", "2026-12-14"))
        assertEquals(
            RajabCompletionTypes.SALAWAT_1000,
            RajabCompletionTypes.canonicalDailyType("salawat_1000", "2026-12-14"),
        )
        assertEquals(
            RajabCompletionTypes.ADHKAR_SABAH,
            RajabCompletionTypes.canonicalDailyType("adhkar_morning", "2026-12-14"),
        )
    }

    @Test
    fun canonicalAnnounce_keepsSeasonKhatmaAndDailyBaqara() {
        assertEquals(
            RajabCompletionTypes.KHATMA_SEASON,
            RajabCompletionTypes.canonicalTypeForAnnounce(
                RajabCompletionTypes.KHATMA_SEASON,
                "2:2026-11-01:2026-12-20",
            ),
        )
        assertEquals(
            RajabCompletionTypes.BAQARA,
            RajabCompletionTypes.canonicalTypeForAnnounce("baqara", "2026-12-14"),
        )
        assertNull(
            RajabCompletionTypes.canonicalTypeForAnnounce(RajabCompletionTypes.KHATMA_SEASON, "2026-12-14"),
        )
    }

    @Test
    fun rajabWirdId_rtdbTypes_alignWithCanonicalKeys() {
        assertEquals(RajabCompletionTypes.KHATMA_WIRD, RajabWirdId.KhatmaWird.rtdbType)
        assertEquals(RajabCompletionTypes.BAQARA, RajabWirdId.AlBaqara.rtdbType)
        assertEquals(RajabCompletionTypes.SALAWAT_1000, RajabWirdId.Salawat1000.rtdbType)
        assertEquals(RajabCompletionTypes.ADHKAR_SABAH, RajabWirdId.AdhkarMorning.rtdbType)
        assertEquals(RajabCompletionTypes.ADHKAR_MASA, RajabWirdId.AdhkarEvening.rtdbType)
        assertEquals(RajabCompletionTypes.SADAQAH, RajabWirdId.Sadaqah.rtdbType)
        assertEquals(RajabCompletionTypes.SILAT_RAHIM, RajabWirdId.SilatRahim.rtdbType)
        assertEquals(RajabCompletionTypes.QIYAM_LAYL, RajabWirdId.QiyamLayl.rtdbType)
    }

    @Test
    fun canonicalDailyType_coversDeedWirds() {
        assertEquals(RajabCompletionTypes.SADAQAH, RajabCompletionTypes.canonicalDailyType("sadaqah", "2026-12-14"))
        assertEquals(RajabCompletionTypes.SILAT_RAHIM, RajabCompletionTypes.canonicalDailyType("silatRahim", "2026-12-14"))
        assertEquals(
            RajabCompletionTypes.SADAQAH,
            RajabCompletionTypes.canonicalTypeForAnnounce("sadaqah", "2026-12-14"),
        )
    }
}
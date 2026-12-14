package tools.mo3ta.salo.domain.ramadan

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RamadanTeaserDaysLeftTest {

    @Test
    fun rejectsSingleDay() {
        assertFailsWith<IllegalArgumentException> {
            ramadanTeaserDaysLeftArabic(1)
        }
    }

    @Test
    fun dualAndPluralForms() {
        assertEquals("باقي يومان", ramadanTeaserDaysLeftArabic(2))
        assertEquals("باقي ٣ أيام", ramadanTeaserDaysLeftArabic(3))
        assertEquals("باقي ٧ أيام", ramadanTeaserDaysLeftArabic(7))
        assertEquals("باقي ١٠ أيام", ramadanTeaserDaysLeftArabic(10))
    }

    @Test
    fun singularAccusativeAfterEleven() {
        assertEquals("باقي ١١ يومًا", ramadanTeaserDaysLeftArabic(11))
        assertEquals("باقي ١٢ يومًا", ramadanTeaserDaysLeftArabic(12))
        assertEquals("باقي ١٣ يومًا", ramadanTeaserDaysLeftArabic(13))
        assertEquals("باقي ٢١ يومًا", ramadanTeaserDaysLeftArabic(21))
    }

    @Test
    fun unitOneAndTwoAfterHundreds() {
        assertEquals("باقي ١٠١ يوم واحد", ramadanTeaserDaysLeftArabic(101))
        assertEquals("باقي ١٠٢ يومان", ramadanTeaserDaysLeftArabic(102))
    }
}
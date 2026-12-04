package tools.mo3ta.salo.ui.quran

import kotlin.test.Test
import kotlin.test.assertEquals

class KhatmaReminderTimeFormatTest {

    @Test
    fun formatsEveningInArabic12Hour() {
        assertEquals("٨:٠٠ م", formatKhatmaReminderTime(20, 0))
    }

    @Test
    fun formatsMorningInArabic12Hour() {
        assertEquals("٩:٣٠ ص", formatKhatmaReminderTime(9, 30))
    }
}
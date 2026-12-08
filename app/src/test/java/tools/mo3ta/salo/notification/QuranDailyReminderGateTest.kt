package tools.mo3ta.salo.notification

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class QuranDailyReminderGateTest {
    private val today = LocalDate.of(2026, 12, 8)

    @Test
    fun onlyOneQuranNotificationPostsRegardlessOfWhichWorkerArrivesFirst() {
        for (first in listOf("wird", "inactivity")) {
            var wirdDate: LocalDate? = null
            var inactivityDate: LocalDate? = null
            val posts = mutableListOf<String>()
            fun deliver(kind: String, date: LocalDate) = QuranDailyReminderGate.deliver(
                date, { wirdDate }, { inactivityDate },
            ) {
                posts += kind
                if (kind == "wird") wirdDate = date else inactivityDate = date
            }
            val second = if (first == "wird") "inactivity" else "wird"
            assertTrue(deliver(first, today))
            assertFalse(deliver(second, today))
            assertEquals(listOf(first), posts)
            assertTrue(deliver(second, today.plusDays(1)))
        }
    }
}

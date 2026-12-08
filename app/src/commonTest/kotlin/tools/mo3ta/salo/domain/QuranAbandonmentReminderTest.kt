package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QuranAbandonmentReminderTest {

    private val dayMs = 24L * 60 * 60 * 1000
    private val baseNow = 1_700_000_000_000L
    private val today = "2026-12-08"

    private fun input(
        reminderEnabled: Boolean = true,
        lastRead: Long = baseNow - 3 * dayMs,
        lastNotified: Long = 0L,
        now: Long = baseNow,
        hour: Int = 20,
        minute: Int = 30,
        wirdEnabled: Boolean = false,
        wirdHour: Int = 9,
        wirdMinute: Int = 0,
        wirdNotifiedDate: String? = null,
    ) = QuranAbandonmentReminderInput(
        reminderEnabled = reminderEnabled,
        lastQuranReadAtMs = lastRead,
        lastNotifiedAtMs = lastNotified,
        nowMs = now,
        localHour = hour,
        localMinute = minute,
        wirdReminderEnabled = wirdEnabled,
        wirdReminderHour = wirdHour,
        wirdReminderMinute = wirdMinute,
        khatmaWirdNotifiedLocalDate = wirdNotifiedDate,
        todayLocalDate = today,
    )

    @Test
    fun notifiesAfter48hIdleAtDefaultEvening() {
        assertTrue(
            shouldSendQuranAbandonmentReminder(
                input(lastRead = baseNow - QURAN_ABANDONMENT_IDLE_MS, hour = 20, minute = 0),
            ),
        )
    }

    @Test
    fun doesNotNotifyBefore48hIdle() {
        assertFalse(
            shouldSendQuranAbandonmentReminder(
                input(lastRead = baseNow - QURAN_ABANDONMENT_IDLE_MS + 60_000),
            ),
        )
    }

    @Test
    fun atMostOncePer48h() {
        assertFalse(
            shouldSendQuranAbandonmentReminder(
                input(
                    lastRead = baseNow - 5 * dayMs,
                    lastNotified = baseNow - dayMs,
                ),
            ),
        )
    }

    @Test
    fun respectsToggleOff() {
        assertFalse(
            shouldSendQuranAbandonmentReminder(
                input(reminderEnabled = false),
            ),
        )
    }

    @Test
    fun neverReadDoesNotNotify() {
        assertFalse(
            shouldSendQuranAbandonmentReminder(
                input(lastRead = 0L),
            ),
        )
    }

    @Test
    fun quietHoursBlockNight() {
        assertFalse(shouldSendQuranAbandonmentReminder(input(hour = 23, minute = 0)))
        assertFalse(shouldSendQuranAbandonmentReminder(input(hour = 3, minute = 0)))
        assertTrue(isQuranAbandonmentQuietHour(22))
        assertFalse(isQuranAbandonmentDeliveryMoment(7, 0, 20, 0))
    }

    @Test
    fun beforeDeliveryHourWaits() {
        assertFalse(shouldSendQuranAbandonmentReminder(input(hour = 15, minute = 0)))
    }

    @Test
    fun skipsWhenKhatmaWirdFiredToday() {
        assertFalse(
            shouldSendQuranAbandonmentReminder(
                input(wirdNotifiedDate = today, hour = 21, minute = 0),
            ),
        )
    }

    @Test
    fun usesWirdTimeWhenEnabled() {
        assertFalse(
            shouldSendQuranAbandonmentReminder(
                input(wirdEnabled = true, wirdHour = 21, wirdMinute = 0, hour = 20, minute = 30),
            ),
        )
        assertTrue(
            shouldSendQuranAbandonmentReminder(
                input(wirdEnabled = true, wirdHour = 21, wirdMinute = 0, hour = 21, minute = 5),
            ),
        )
    }
}
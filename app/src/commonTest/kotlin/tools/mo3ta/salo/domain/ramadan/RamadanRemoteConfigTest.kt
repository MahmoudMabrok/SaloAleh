package tools.mo3ta.salo.domain.ramadan

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class RamadanRemoteConfigTest {

    @Test
    fun manualRemoteWindowReplacesHijriLength() {
        val hijri = RamadanWindow(
            hijriYear = 1447,
            officialStart = LocalDate(2026, 2, 18),
            adjustedStart = LocalDate(2026, 2, 18),
            length = 30,
            adjustedEnd = LocalDate(2026, 3, 19),
            eidStart = LocalDate(2026, 3, 20),
            eidEnd = LocalDate(2026, 3, 21),
        )
        val remote = RamadanRemoteConfig(
            windowMode = RamadanRemoteWindowMode.Manual,
            manualStart = LocalDate(2026, 2, 28),
            manualEnd = LocalDate(2026, 3, 29),
            communityCounterEnabled = true,
        )
        val merged = mergeRemoteRamadanWindow(hijri, remote)!!
        assertEquals(LocalDate(2026, 2, 28), merged.adjustedStart)
        assertEquals(LocalDate(2026, 3, 29), merged.adjustedEnd)
        assertEquals(30, merged.length)
    }
}
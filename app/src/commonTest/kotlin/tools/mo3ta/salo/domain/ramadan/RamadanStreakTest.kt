package tools.mo3ta.salo.domain.ramadan

import kotlin.test.Test
import kotlin.test.assertEquals

class RamadanStreakTest {
    @Test
    fun extendsOnConsecutiveDays() {
        val s1 = advanceRamadanStreak(RamadanStreakState(0, 0, null), "2026-03-01", "2026-02-28", true)
        assertEquals(1, s1.current)
        val s2 = advanceRamadanStreak(s1, "2026-03-02", "2026-03-01", true)
        assertEquals(2, s2.current)
        assertEquals(2, s2.longest)
    }

    @Test
    fun resetsAfterGap() {
        val s1 = advanceRamadanStreak(RamadanStreakState(5, 5, "2026-03-01"), "2026-03-05", "2026-03-04", true)
        assertEquals(1, s1.current)
        assertEquals(5, s1.longest)
    }
}
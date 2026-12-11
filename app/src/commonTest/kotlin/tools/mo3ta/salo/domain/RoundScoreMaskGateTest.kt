package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RoundScoreMaskGateTest {

    @Test
    fun isActive_follows_fixture_window() {
        val inside = testRoundScoreMaskGate(maskWindowActive = true)
        val outside = testRoundScoreMaskGate(maskWindowActive = false)
        assertTrue(inside.isActive())
        assertFalse(outside.isActive())
    }

    @Test
    fun config_disabled_turns_off_mask() {
        val gate = testRoundScoreMaskGate(maskWindowActive = true)
        gate.setConfigEnabled(false)
        assertFalse(gate.isActive())
    }
}

private fun testRoundScoreMaskGate(maskWindowActive: Boolean): RoundScoreMaskGate =
    tools.mo3ta.salo.presentation.testRoundScoreMaskGate(maskWindowActive)
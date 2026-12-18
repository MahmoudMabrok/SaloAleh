package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ManualEntryCapTest {

    private val cap = MOHAMED_LOVERS_MANUAL_DAILY_CAP

    @Test
    fun empty_input_never_errors() {
        assertEquals(ManualEntryCap.Error.None, ManualEntryCap.validateAdd(0, remaining = 0, cap))
        assertEquals(ManualEntryCap.Error.None, ManualEntryCap.validateAdd(0, remaining = cap, cap))
        assertEquals(ManualEntryCap.Error.None, ManualEntryCap.validateAdd(0, remaining = -1, cap))
    }

    @Test
    fun whitespace_resolves_to_zero() {
        assertEquals(0, ManualEntryCap.resolveCount(null, "   "))
        assertEquals(ManualEntryCap.Error.None, ManualEntryCap.validateAdd(0, remaining = 0, cap))
    }

    @Test
    fun zero_count_never_errors() {
        assertEquals(ManualEntryCap.Error.None, ManualEntryCap.validateAdd(0, remaining = 0, cap))
    }

    @Test
    fun arabic_digits_filter_and_parse() {
        assertEquals("33", ManualEntryCap.filterCountDigits("٣٣"))
        assertEquals(33, ManualEntryCap.resolveCount(null, "٣٣"))
        assertEquals(15001, ManualEntryCap.resolveCount(null, "15001"))
    }

    @Test
    fun preset_wins_over_custom_field() {
        assertEquals(100, ManualEntryCap.resolveCount(100, "999"))
    }

    @Test
    fun allowance_exhausted_when_remaining_zero_and_positive_count() {
        assertEquals(
            ManualEntryCap.Error.AllowanceExhausted,
            ManualEntryCap.validateAdd(33, remaining = 0, cap),
        )
    }

    @Test
    fun valid_within_remaining() {
        assertEquals(ManualEntryCap.Error.None, ManualEntryCap.validateAdd(100, remaining = 500, cap))
        assertEquals(ManualEntryCap.Error.None, ManualEntryCap.validateAdd(500, remaining = 500, cap))
    }

    @Test
    fun exceeds_when_above_remaining_or_absolute_cap() {
        assertEquals(ManualEntryCap.Error.ExceedsRemaining, ManualEntryCap.validateAdd(501, remaining = 500, cap))
        assertEquals(ManualEntryCap.Error.ExceedsRemaining, ManualEntryCap.validateAdd(cap + 1, remaining = cap, cap))
    }

    @Test
    fun exceeds_message_limit_uses_remaining_not_flat_cap() {
        assertEquals(500, ManualEntryCap.exceedsMessageLimit(500, cap))
        assertEquals(cap, ManualEntryCap.exceedsMessageLimit(cap, cap))
    }

    @Test
    fun negative_remaining_treated_as_exhausted_for_positive_count() {
        assertEquals(
            ManualEntryCap.Error.AllowanceExhausted,
            ManualEntryCap.validateAdd(10, remaining = -5, cap),
        )
        assertFalse(ManualEntryCap.validateAdd(0, remaining = -5, cap) != ManualEntryCap.Error.None)
    }
}
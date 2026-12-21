package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class SalawatDailyCapTest {

    @Test
    fun server_day_total_is_the_round_total_minus_the_nightly_baseline() {
        assertEquals(3_000, SalawatDailyCap.serverDayTotal(totalCount = 12_000, yesterdayTotalScore = 9_000))
    }

    @Test
    fun server_day_total_of_a_player_with_no_baseline_is_their_whole_total() {
        // No baseline yet: they joined today, or the round node just rolled over — either way
        // everything on the node was earned today.
        assertEquals(450, SalawatDailyCap.serverDayTotal(totalCount = 450, yesterdayTotalScore = 0))
    }

    @Test
    fun server_day_total_never_goes_negative() {
        // A correction can drop the total below the baseline the cron stamped last night.
        assertEquals(0, SalawatDailyCap.serverDayTotal(totalCount = 800, yesterdayTotalScore = 1_200))
    }

    @Test
    fun remaining_counts_down_from_the_cap() {
        assertEquals(MOHAMED_LOVERS_DAILY_PUSH_CAP, SalawatDailyCap.remaining(pushedToday = 0))
        assertEquals(15_000, SalawatDailyCap.remaining(pushedToday = 20_000))
        assertEquals(0, SalawatDailyCap.remaining(pushedToday = MOHAMED_LOVERS_DAILY_PUSH_CAP))
        assertEquals(0, SalawatDailyCap.remaining(pushedToday = 90_000))
    }

    @Test
    fun allowed_push_clamps_to_what_is_left() {
        assertEquals(120, SalawatDailyCap.allowedPush(requested = 120, pushedToday = 0))
        assertEquals(9_000, SalawatDailyCap.allowedPush(requested = 9_000, pushedToday = 20_000))
        assertEquals(0, SalawatDailyCap.allowedPush(requested = 9_000, pushedToday = MOHAMED_LOVERS_DAILY_PUSH_CAP))
    }

    @Test
    fun the_very_first_push_of_a_day_is_capped_too() {
        assertEquals(
            MOHAMED_LOVERS_DAILY_PUSH_CAP,
            SalawatDailyCap.allowedPush(requested = 1_000_000, pushedToday = 0),
        )
    }

    @Test
    fun reconcilePushedToday_adopts_server_after_reinstall() {
        assertEquals(
            18_000,
            SalawatDailyCap.reconcilePushedToday(
                localPushed = 0,
                serverDayTotal = 18_000,
                previousYesterdayBaseline = null,
                currentYesterdayBaseline = 6_000,
            ),
        )
    }

    @Test
    fun reconcilePushedToday_resets_to_zero_when_baseline_catches_up_and_server_day_total_is_zero() {
        assertEquals(
            0,
            SalawatDailyCap.reconcilePushedToday(
                localPushed = MOHAMED_LOVERS_DAILY_PUSH_CAP,
                serverDayTotal = 0,
                previousYesterdayBaseline = 0,
                currentYesterdayBaseline = MOHAMED_LOVERS_DAILY_PUSH_CAP,
            ),
        )
    }

    @Test
    fun reconcilePushedToday_keeps_local_when_server_day_total_is_zeroed_at_round_rollover() {
        assertEquals(
            20_000,
            SalawatDailyCap.reconcilePushedToday(
                localPushed = 20_000,
                serverDayTotal = 0,
                previousYesterdayBaseline = 9_000,
                currentYesterdayBaseline = 0,
            ),
        )
    }

    @Test
    fun reconcilePushedToday_lowers_ledger_when_baseline_refreshes_upward() {
        assertEquals(
            19_999,
            SalawatDailyCap.reconcilePushedToday(
                localPushed = MOHAMED_LOVERS_DAILY_PUSH_CAP,
                serverDayTotal = 19_999,
                previousYesterdayBaseline = 0,
                currentYesterdayBaseline = 12_000,
            ),
        )
    }

    @Test
    fun reconcilePushedToday_keeps_local_when_server_lags_without_baseline_refresh() {
        assertEquals(
            8_000,
            SalawatDailyCap.reconcilePushedToday(
                localPushed = 8_000,
                serverDayTotal = 6_000,
                previousYesterdayBaseline = 5_000,
                currentYesterdayBaseline = 5_000,
            ),
        )
    }
}

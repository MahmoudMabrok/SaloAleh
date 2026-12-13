package tools.mo3ta.salo.domain.rajab

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RajabKhatmaReportTest {

    @Test
    fun khatmaCompletionId_isStableForSameInputs() {
        val start = LocalDate(2026, 12, 13)
        val end = LocalDate(2027, 2, 17)
        val uid = "11111111-1111-1111-1111-111111111111"
        val id1 = khatmaCompletionId(2, start, end)
        val id2 = khatmaCompletionId(2, start, end)
        assertEquals(id1, id2)
        assertTrue(id1.contains(start.toString()))
    }

    @Test
    fun qualifies_whenGoalWasLastDayOfRajab() {
        val today = LocalDate(2026, 12, 13)
        val rajabEnd = lastDayOfRajabGregorian(rajabHijriYearForPrep(today)!!)!!
        assertTrue(
            qualifiesRajabKhatmaCompletion(
                completionDay = today,
                end = rajabEnd,
                goalDate = rajabEnd,
            ),
        )
    }

    @Test
    fun doesNotQualify_outsidePrepSeason() {
        val rajabEnd = lastDayOfRajabGregorian(1448)!!
        assertFalse(
            qualifiesRajabKhatmaCompletion(
                completionDay = LocalDate.fromEpochDays(rajabEnd.toEpochDays() + 60),
                end = rajabEnd,
                goalDate = rajabEnd,
            ),
        )
    }
}
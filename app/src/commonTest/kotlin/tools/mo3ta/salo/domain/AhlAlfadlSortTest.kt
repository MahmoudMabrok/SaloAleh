package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class AhlAlfadlSortTest {

    @Test
    fun sortsByReferralCountThenSalawatThenId() {
        val sorted = sortAhlAlfadlEntries(
            listOf(
                AhlAlfadlEntry("BBB", "b", referralCount = 2, salawatTotal = 100),
                AhlAlfadlEntry("AAA", "a", referralCount = 3, salawatTotal = 10),
                AhlAlfadlEntry("CCC", "c", referralCount = 2, salawatTotal = 200),
                AhlAlfadlEntry("DDD", "d", referralCount = 2, salawatTotal = 100),
            ),
        )
        assertEquals(listOf("AAA", "CCC", "BBB", "DDD"), sorted.map { it.id })
    }

    @Test
    fun emptyList_staysEmpty() {
        assertEquals(emptyList(), sortAhlAlfadlEntries(emptyList()))
    }
}

package tools.mo3ta.salo.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StreakMilestoneNoticeTest {

    @Test
    fun exactMilestones_parseTheNameList() {
        for (days in listOf(7, 30, 90)) {
            val notice = parseStreakMilestoneNotice(
                type = STREAK_MILESTONE_NOTIFICATION_TYPE,
                milestoneDays = days.toString(),
                namesJson = """["أمين","Zayd"]""",
            )
            assertEquals(StreakMilestoneNotice(days, listOf("أمين", "Zayd")), notice)
        }
    }

    @Test
    fun neighbouringAndSnapshotOnlyDays_areIgnored() {
        for (days in listOf("6", "8", "9", "29", "31", "60", "89", "91", "0")) {
            assertNull(
                parseStreakMilestoneNotice(
                    type = STREAK_MILESTONE_NOTIFICATION_TYPE,
                    milestoneDays = days,
                    namesJson = """["أمين"]""",
                ),
            )
        }
    }

    @Test
    fun otherNotificationTypes_areIgnored() {
        assertNull(
            parseStreakMilestoneNotice(
                type = "daily_top3",
                milestoneDays = "7",
                namesJson = """["أمين"]""",
            ),
        )
        assertNull(
            parseStreakMilestoneNotice(
                type = null,
                milestoneDays = "7",
                namesJson = """["أمين"]""",
            ),
        )
    }

    @Test
    fun blankOrBrokenNameLists_doNotOpen() {
        assertNull(
            parseStreakMilestoneNotice(
                STREAK_MILESTONE_NOTIFICATION_TYPE,
                "7",
                namesJson = null,
            ),
        )
        assertNull(
            parseStreakMilestoneNotice(
                STREAK_MILESTONE_NOTIFICATION_TYPE,
                "7",
                namesJson = "   ",
            ),
        )
        assertNull(
            parseStreakMilestoneNotice(
                STREAK_MILESTONE_NOTIFICATION_TYPE,
                "7",
                namesJson = "not-json",
            ),
        )
        assertNull(
            parseStreakMilestoneNotice(
                STREAK_MILESTONE_NOTIFICATION_TYPE,
                "7",
                namesJson = "[]",
            ),
        )
        assertNull(
            parseStreakMilestoneNotice(
                STREAK_MILESTONE_NOTIFICATION_TYPE,
                "7",
                namesJson = """["  ", ""]""",
            ),
        )
    }

    @Test
    fun omittedCount_isKeptWhenNamesWereCutForThePayload() {
        val notice = parseStreakMilestoneNotice(
            type = STREAK_MILESTONE_NOTIFICATION_TYPE,
            milestoneDays = "30",
            namesJson = """["  أمين  "]""",
            namesOmitted = "4",
        )
        assertEquals(StreakMilestoneNotice(30, listOf("أمين"), omitted = 4), notice)
    }

    @Test
    fun badOmittedCount_doesNotDropTheNames() {
        val notice = parseStreakMilestoneNotice(
            type = STREAK_MILESTONE_NOTIFICATION_TYPE,
            milestoneDays = "90",
            namesJson = """["أمين"]""",
            namesOmitted = "nope",
        )
        assertEquals(StreakMilestoneNotice(90, listOf("أمين"), omitted = 0), notice)
    }
}

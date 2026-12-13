package tools.mo3ta.salo.domain.rajab

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.engagement.DailyGoalStore

class RajabSalawatProgressTest {

  @Test
  fun mainScreenTapsAdvanceRajabSalawatViaDailyGoalStore() {
        val store = DailyGoalStore(MapSettings())
        val today = LocalDate(2026, 12, 13)
        store.recordTap(today, 400)
        val progress = rajabSalawatDayProgress(store.todayProgress(today))
        assertEquals(400, progress.count)
        assertFalse(progress.objectiveMet)

        store.recordTap(today, 600)
        val after = rajabSalawatDayProgress(store.todayProgress(today))
        assertEquals(1_000, after.count)
        assertTrue(after.objectiveMet)
    }

    @Test
  fun rajabSalawatProgressClampsNegativeToZero() {
        assertEquals(0, rajabSalawatDayProgress(-5).count)
        assertFalse(rajabSalawatDayProgress(-5).objectiveMet)
    }
}
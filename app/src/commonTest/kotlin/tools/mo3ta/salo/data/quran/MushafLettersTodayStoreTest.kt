package tools.mo3ta.salo.data.quran

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate

class MushafLettersTodayStoreTest {

    @Test
    fun accumulatesWithinDayAndResetsOnRollover() {
        val settings = MapSettings()
        val store = MushafLettersTodayStore(settings)
        val day = LocalDate(2026, 1, 2)
        assertEquals(100, store.addLetters(day, 100))
        assertEquals(250, store.addLetters(day, 150))
        assertEquals(250, store.lettersToday(day))
        val next = LocalDate(2026, 1, 3)
        assertEquals(0, store.lettersToday(next))
        assertEquals(40, store.addLetters(next, 40))
    }
}
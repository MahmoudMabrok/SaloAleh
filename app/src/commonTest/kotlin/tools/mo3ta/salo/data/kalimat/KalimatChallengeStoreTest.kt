package tools.mo3ta.salo.data.kalimat

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate

class KalimatChallengeStoreTest {

  private val today = LocalDate(2026, 12, 9)

  @Test
  fun lifetimeAccumulatesOnTapAndManualEntry() {
    val store = KalimatChallengeStore(MapSettings())
    assertEquals(0, store.lifetimeCount())
    store.incrementToday(today)
    store.incrementToday(today)
    store.addToday(today, count = 5)
    assertEquals(7, store.lifetimeCount())
    assertEquals(7, store.todayCount(today))
  }

  @Test
  fun restoreLifetimeNeverLowersExistingTotal() {
    val store = KalimatChallengeStore(MapSettings())
    store.incrementToday(today)
    store.restoreLifetime(100)
    assertEquals(100, store.lifetimeCount())
    store.restoreLifetime(50)
    assertEquals(100, store.lifetimeCount())
  }
}
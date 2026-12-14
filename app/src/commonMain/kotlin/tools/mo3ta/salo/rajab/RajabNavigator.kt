package tools.mo3ta.salo.rajab

import tools.mo3ta.salo.data.rajab.RajabAdhkarPeriod
import tools.mo3ta.salo.domain.rajab.RajabWirdId

class RajabNavigator {
    var openKhatmaDetail: () -> Unit = {}
    var openAlBaqaraDetail: () -> Unit = {}
    var openSalawatDetail: () -> Unit = {}
    var openAdhkar: () -> Unit = {}

    /** Consumed by [tools.mo3ta.salo.ui.rajab.RajabAdhkarScreen] when opened from a push. */
    var pendingAdhkarPeriod: RajabAdhkarPeriod? = null

    fun openFromNotificationWird(wire: String?) {
        when (RajabWirdId.fromWire(wire.orEmpty())) {
            RajabWirdId.AlBaqara -> openAlBaqaraDetail()
            RajabWirdId.Salawat1000 -> openSalawatDetail()
            RajabWirdId.AdhkarMorning -> {
                pendingAdhkarPeriod = RajabAdhkarPeriod.Morning
                openAdhkar()
            }
            RajabWirdId.AdhkarEvening -> {
                pendingAdhkarPeriod = RajabAdhkarPeriod.Evening
                openAdhkar()
            }
            RajabWirdId.KhatmaWird,
            null,
            -> openKhatmaDetail()
        }
    }
}
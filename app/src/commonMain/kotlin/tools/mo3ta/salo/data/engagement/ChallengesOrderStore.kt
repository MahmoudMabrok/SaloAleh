package tools.mo3ta.salo.data.engagement

import com.russhwolf.settings.Settings
import tools.mo3ta.salo.domain.mergeChallengeHubOrder

class ChallengesOrderStore(private val settings: Settings) {

    fun readSavedIds(): List<String> =
        settings.getStringOrNull(KEY_ORDER)
            ?.split(ID_SEPARATOR)
            ?.filter { it.isNotBlank() }
            .orEmpty()

    fun loadMergedOrder(): List<String> = mergeChallengeHubOrder(readSavedIds())

    fun saveOrder(order: List<String>) {
        settings.putString(KEY_ORDER, order.joinToString(ID_SEPARATOR))
    }

    fun clearOrder() {
        settings.remove(KEY_ORDER)
    }

    private companion object {
        const val KEY_ORDER = "challenges_hub_order"
        const val ID_SEPARATOR = ","
    }
}
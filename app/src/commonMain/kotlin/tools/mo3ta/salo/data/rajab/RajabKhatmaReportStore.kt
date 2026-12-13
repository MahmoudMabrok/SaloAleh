package tools.mo3ta.salo.data.rajab

import com.russhwolf.settings.Settings

/** Avoid duplicate client reports for the same khatma id. */
class RajabKhatmaReportStore(private val settings: Settings) {

    fun hasReported(khatmaId: String): Boolean =
        settings.getStringOrNull(reportedKey(khatmaId)) != null

    fun markReported(khatmaId: String) {
        settings.putString(reportedKey(khatmaId), "1")
    }

    private fun reportedKey(khatmaId: String) = "rajab_khatma_reported_$khatmaId"
}
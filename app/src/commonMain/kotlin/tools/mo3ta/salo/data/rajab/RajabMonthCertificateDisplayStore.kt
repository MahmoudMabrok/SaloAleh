package tools.mo3ta.salo.data.rajab

import com.russhwolf.settings.Settings

/** Local preference for showing the private monthly sadaqa total on shareable certificates. */
class RajabMonthCertificateDisplayStore(private val settings: Settings) {

    fun showSadaqaTotalOnCertificate(): Boolean =
        settings.getBoolean(KEY_SHOW_SADAQA_TOTAL, DEFAULT_SHOW_SADAQA_TOTAL)

    fun setShowSadaqaTotalOnCertificate(show: Boolean) {
        settings.putBoolean(KEY_SHOW_SADAQA_TOTAL, show)
    }

    companion object {
        const val KEY_SHOW_SADAQA_TOTAL = "rajab_month_certificate_show_sadaqa_total"
        const val DEFAULT_SHOW_SADAQA_TOTAL = false
    }
}
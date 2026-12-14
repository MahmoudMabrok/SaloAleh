package tools.mo3ta.salo.ui.rajab

import tools.mo3ta.salo.domain.rajab.RajabWirdId

object RajabFinishersTags {
    const val SHEET = "rajab_finishers_sheet"
    fun inlineRow(wirdId: RajabWirdId): String = "rajab_finishers_inline_${wirdId.wire}"
}
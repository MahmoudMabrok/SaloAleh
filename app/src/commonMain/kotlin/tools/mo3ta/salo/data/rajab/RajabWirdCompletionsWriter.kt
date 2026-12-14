package tools.mo3ta.salo.data.rajab

import tools.mo3ta.salo.domain.rajab.RajabWirdId

interface RajabWirdCompletionsWriter {
    suspend fun recordWirdCompletion(periodKey: String, wirdId: RajabWirdId): Boolean
}
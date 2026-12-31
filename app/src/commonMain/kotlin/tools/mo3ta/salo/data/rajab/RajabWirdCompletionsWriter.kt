package tools.mo3ta.salo.data.rajab

import tools.mo3ta.salo.domain.rajab.RajabWirdId

interface RajabWirdCompletionsWriter {
    /** @param sadaqaDayTotal absolute Cairo-day sadaqa sum when [wirdId] is [RajabWirdId.Sadaqah]. */
    suspend fun recordWirdCompletion(
        periodKey: String,
        wirdId: RajabWirdId,
        sadaqaDayTotal: Long? = null,
    ): Boolean

    /** Idempotent: writes the absolute day total (never increments remotely). */
    suspend fun syncSadaqaDayTotal(periodKey: String, dayTotal: Long): Boolean
}
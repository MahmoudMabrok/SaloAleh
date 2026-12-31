package tools.mo3ta.salo.data.rajab

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.ServerValue
import dev.gitlive.firebase.database.database
import tools.mo3ta.salo.data.country.CountryCodeProvider
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.rajab.RajabCompletionTypes
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.rajab.coerceRajabSadaqaAmount
import tools.mo3ta.salo.domain.rajab.rajabPublicParticipantCode

private const val RAJAB_COMPLETIONS_ROOT = "rajab/completions"

class RajabCompletionsFirebaseClient(
    private val sessionStore: MohamedLoversSessionStore,
    private val countryCodeProvider: CountryCodeProvider,
) : RajabWirdCompletionsWriter {

    private fun uid(): String = sessionStore.getOrCreateUid()

    private fun root() = Firebase.database.reference()

    private fun publishedName(): String = sessionStore.getPublishedName().trim().take(40)

    private fun countryCode(): String {
        val raw = countryCodeProvider.get().trim().uppercase()
        return if (raw.length == 2) raw else "XX"
    }

    override suspend fun recordWirdCompletion(
        periodKey: String,
        wirdId: RajabWirdId,
        sadaqaDayTotal: Long?,
    ): Boolean {
        if (periodKey.isBlank()) return false
        val updates = completionPayload(wirdId, periodKey, sadaqaDayTotal = sadaqaDayTotal) ?: return false
        return runCatching {
            root().child("$RAJAB_COMPLETIONS_ROOT/${wirdId.rtdbType}/$periodKey/${uid()}")
                .setValue(updates)
        }.isSuccess
    }

    override suspend fun syncSadaqaDayTotal(periodKey: String, dayTotal: Long): Boolean {
        if (periodKey.isBlank()) return false
        val total = dayTotal.coerceRajabSadaqaAmount()
        if (total <= 0) return false
        return runCatching {
            root()
                .child("$RAJAB_COMPLETIONS_ROOT/${RajabWirdId.Sadaqah.rtdbType}/$periodKey/${uid()}")
                .updateChildren(mapOf("amount" to total))
        }.isSuccess
    }

    suspend fun recordKhatmaCompletion(khatmaId: String): Boolean {
        if (khatmaId.isBlank()) return false
        val updates = completionPayload(RajabWirdId.KhatmaWird, khatmaId, RajabCompletionTypes.KHATMA_SEASON) ?: return false
        return runCatching {
            root()
                .child("$RAJAB_COMPLETIONS_ROOT/${RajabCompletionTypes.KHATMA_SEASON}/$khatmaId/${uid()}")
                .setValue(updates)
        }.isSuccess
    }

    private fun completionPayload(
        wirdId: RajabWirdId,
        periodKey: String,
        rtdbType: String = wirdId.rtdbType,
        sadaqaDayTotal: Long? = null,
    ): Map<String, Any?>? {
        val name = communityName(wirdId)
        if (name.isEmpty() || rtdbType.isBlank() || periodKey.isBlank()) return null
        val payload = mutableMapOf<String, Any?>(
            "name" to name,
            "country" to countryCode(),
            "at" to ServerValue.TIMESTAMP,
        )
        if (wirdId == RajabWirdId.Sadaqah) {
            val total = sadaqaDayTotal?.coerceRajabSadaqaAmount() ?: 0L
            if (total > 0) {
                payload["amount"] = total
            }
        }
        return payload
    }

    private fun communityName(wirdId: RajabWirdId): String = when (wirdId) {
        RajabWirdId.Sadaqah -> rajabPublicParticipantCode(uid())
        else -> publishedName()
    }
}
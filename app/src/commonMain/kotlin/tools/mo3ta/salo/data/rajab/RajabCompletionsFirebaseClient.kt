package tools.mo3ta.salo.data.rajab

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.ServerValue
import dev.gitlive.firebase.database.database
import tools.mo3ta.salo.data.country.CountryCodeProvider
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore
import tools.mo3ta.salo.domain.rajab.RajabCompletionTypes
import tools.mo3ta.salo.domain.rajab.RajabWirdId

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

    override suspend fun recordWirdCompletion(periodKey: String, wirdId: RajabWirdId): Boolean {
        if (periodKey.isBlank()) return false
        val updates = completionPayload(wirdId.rtdbType, periodKey) ?: return false
        return runCatching {
            root().child("$RAJAB_COMPLETIONS_ROOT/${wirdId.rtdbType}/$periodKey/${uid()}")
                .setValue(updates)
        }.isSuccess
    }

    suspend fun recordKhatmaCompletion(khatmaId: String): Boolean {
        if (khatmaId.isBlank()) return false
        val updates = completionPayload(RajabCompletionTypes.KHATMA_SEASON, khatmaId) ?: return false
        return runCatching {
            root()
                .child("$RAJAB_COMPLETIONS_ROOT/${RajabCompletionTypes.KHATMA_SEASON}/$khatmaId/${uid()}")
                .setValue(updates)
        }.isSuccess
    }

    private fun completionPayload(type: String, periodKey: String): Map<String, Any?>? {
        val name = publishedName()
        if (name.isEmpty() || type.isBlank() || periodKey.isBlank()) return null
        return mapOf(
            "name" to name,
            "country" to countryCode(),
            "at" to ServerValue.TIMESTAMP,
        )
    }
}
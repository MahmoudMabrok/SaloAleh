package tools.mo3ta.salo.domain.rajab

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.community.ExperiencesApiOrigin
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.rajab.RajabKhatmaCompletionPayload
import tools.mo3ta.salo.data.rajab.RajabKhatmaCompletionRemote
import tools.mo3ta.salo.data.rajab.RajabKhatmaReportStore
import tools.mo3ta.salo.data.session.MohamedLoversSessionStore

class RajabKhatmaCompletionReporter(
    private val scope: CoroutineScope,
    private val khatmaStore: KhatmaStore,
    private val sessionStore: MohamedLoversSessionStore,
    private val reportStore: RajabKhatmaReportStore,
    private val remote: RajabKhatmaCompletionRemote,
    private val apiOrigin: ExperiencesApiOrigin,
    private val countryCode: () -> String,
) {
    fun onKhatmaNewlyCompleted(today: LocalDate) {
        val current = khatmaStore.current(today)
        if (!current.isComplete) return
        val end = current.end ?: today
        val goal = khatmaStore.goalDate(current.number)
        if (!qualifiesRajabKhatmaCompletion(today, end, goal)) return
        val khatmaId = khatmaCompletionId(current.number, current.start, end)
        if (reportStore.hasReported(khatmaId)) return

        scope.launch {
            val origin = apiOrigin.current()
            if (origin.isEmpty()) return@launch
            val payload = RajabKhatmaCompletionPayload(
                uid = sessionStore.getOrCreateUid(),
                khatmaId = khatmaId,
                displayName = sessionStore.getPublishedName(),
                countryCode = countryCode().takeIf { it.length == 2 },
            )
            if (remote.reportCompletion(origin, payload)) {
                reportStore.markReported(khatmaId)
            }
        }
    }
}
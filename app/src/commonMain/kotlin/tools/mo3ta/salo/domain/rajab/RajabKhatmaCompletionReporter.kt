package tools.mo3ta.salo.domain.rajab

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import tools.mo3ta.salo.data.quran.KhatmaStore
import tools.mo3ta.salo.data.rajab.RajabCompletionsFirebaseClient
import tools.mo3ta.salo.data.rajab.RajabKhatmaReportStore
class RajabKhatmaCompletionReporter(
    private val scope: CoroutineScope,
    private val khatmaStore: KhatmaStore,
    private val reportStore: RajabKhatmaReportStore,
    private val completions: RajabCompletionsFirebaseClient,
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
            if (completions.recordKhatmaCompletion(khatmaId)) {
                reportStore.markReported(khatmaId)
            }
        }
    }
}
package tools.mo3ta.salo.ramadanprep

/**
 * Remote manifest is refreshed at most once per Cairo calendar day.
 */
fun shouldRefreshRamadanPrepRemote(
    lastFetchedCairoDay: String?,
    todayCairoDay: String,
): Boolean = lastFetchedCairoDay == null || lastFetchedCairoDay != todayCairoDay
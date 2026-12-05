package tools.mo3ta.salo.featuredapps

/** Remote manifest is refreshed at most once per Cairo calendar day. */
fun shouldRefreshFeaturedAppsRemote(
    lastFetchedCairoDay: String?,
    todayCairoDay: String,
): Boolean = lastFetchedCairoDay == null || lastFetchedCairoDay != todayCairoDay
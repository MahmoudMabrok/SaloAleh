package tools.mo3ta.salo.navigation

/**
 * Mirrors the Rajab / Ramadan-prep / Quran-related branches of the root `when` in [tools.mo3ta.salo.App].
 * Rajab detail routes are ordered above [RamadanPrep]; Ramadan prep is above challenge screens.
 */
enum class RajabRelatedFullscreenRoute {
    RajabKhatmaDetail,
    RajabAlBaqaraDetail,
    RajabSalawatDetail,
    RajabAdhkar,
    RajabDeedDetail,
    RamadanPrep,
    QuranChallenge,
    AlBaqaraChallenge,
    MainTabs,
}

data class RajabRelatedOverlayFlags(
    var showRajabKhatmaDetail: Boolean = false,
    var showRajabAlBaqaraDetail: Boolean = false,
    var showRajabSalawatDetail: Boolean = false,
    var showRajabAdhkar: Boolean = false,
    var showRajabDeedDetail: Boolean = false,
    var showRamadanPrep: Boolean = false,
    var showQuranChallenge: Boolean = false,
    var showAlBaqaraChallenge: Boolean = false,
)

fun resolveRajabRelatedFullscreenRoute(flags: RajabRelatedOverlayFlags): RajabRelatedFullscreenRoute =
    when {
        flags.showRajabKhatmaDetail -> RajabRelatedFullscreenRoute.RajabKhatmaDetail
        flags.showRajabAlBaqaraDetail -> RajabRelatedFullscreenRoute.RajabAlBaqaraDetail
        flags.showRajabSalawatDetail -> RajabRelatedFullscreenRoute.RajabSalawatDetail
        flags.showRajabAdhkar -> RajabRelatedFullscreenRoute.RajabAdhkar
        flags.showRajabDeedDetail -> RajabRelatedFullscreenRoute.RajabDeedDetail
        flags.showRamadanPrep -> RajabRelatedFullscreenRoute.RamadanPrep
        flags.showQuranChallenge -> RajabRelatedFullscreenRoute.QuranChallenge
        flags.showAlBaqaraChallenge -> RajabRelatedFullscreenRoute.AlBaqaraChallenge
        else -> RajabRelatedFullscreenRoute.MainTabs
    }

/** Leaving Rajab detail for a challenge must also dismiss Ramadan prep or prep wins the `when`. */
fun openQuranChallengeFromRajabKhatmaDetail(flags: RajabRelatedOverlayFlags) {
    flags.showRajabKhatmaDetail = false
    flags.showRamadanPrep = false
    flags.showQuranChallenge = true
}

fun openAlBaqaraChallengeFromRajabDetail(flags: RajabRelatedOverlayFlags) {
    flags.showRajabAlBaqaraDetail = false
    flags.showRamadanPrep = false
    flags.showAlBaqaraChallenge = true
}

fun openMainTabFromRajabSalawatDetail(flags: RajabRelatedOverlayFlags) {
    flags.showRajabSalawatDetail = false
    flags.showRamadanPrep = false
}
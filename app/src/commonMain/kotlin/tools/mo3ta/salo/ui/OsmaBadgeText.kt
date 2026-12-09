package tools.mo3ta.salo.ui

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.ChallengeType
import tools.mo3ta.salo.domain.OsmaBadgeDefinition
import tools.mo3ta.salo.domain.OsmaBadgeSeriesState
import tools.mo3ta.salo.domain.challengeTypeFromOsmaProgress
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.challenge_baqiyat_title
import tools.mo3ta.salo.generated.resources.challenge_dhikr_title
import tools.mo3ta.salo.generated.resources.challenge_ghars_title
import tools.mo3ta.salo.generated.resources.challenge_hawqala_title
import tools.mo3ta.salo.generated.resources.challenge_istighfar_title
import tools.mo3ta.salo.generated.resources.challenge_kalimat_title
import tools.mo3ta.salo.generated.resources.challenge_quran_title
import tools.mo3ta.salo.generated.resources.challenge_zabad_title
import tools.mo3ta.salo.generated.resources.challenge_alf_hasana_title

@Composable
internal fun osmaSeriesTitle(state: OsmaBadgeSeriesState): String {
    state.challenge?.let { return stringResource(challengeTitleRes(it)) }
    return stringResource(state.titleRes, *state.titleArgs.toTypedArray())
}

@Composable
internal fun osmaBadgeTitle(def: OsmaBadgeDefinition): String {
    val challenge = challengeTypeFromOsmaProgress(def.progressKind)
    return if (challenge != null) {
        val days = def.titleArgs.firstOrNull()?.toString()?.toArabicIndicDigits() ?: ""
        stringResource(def.titleRes, days, stringResource(challengeTitleRes(challenge)))
    } else {
        stringResource(def.titleRes, *def.titleArgs.toTypedArray())
    }
}

@Composable
internal fun osmaBadgeDescription(def: OsmaBadgeDefinition): String {
    val challenge = challengeTypeFromOsmaProgress(def.progressKind)
    return if (challenge != null) {
        val days = def.descriptionArgs.firstOrNull()?.toString()?.toArabicIndicDigits() ?: ""
        stringResource(def.descriptionRes, days, stringResource(challengeTitleRes(challenge)))
    } else {
        stringResource(def.descriptionRes, *def.descriptionArgs.toTypedArray())
    }
}

private fun challengeTitleRes(challenge: ChallengeType): StringResource = when (challenge) {
    ChallengeType.DHIKR -> Res.string.challenge_dhikr_title
    ChallengeType.BAQIYAT -> Res.string.challenge_baqiyat_title
    ChallengeType.ISTIGHFAR -> Res.string.challenge_istighfar_title
    ChallengeType.ZABAD -> Res.string.challenge_zabad_title
    ChallengeType.QURAN -> Res.string.challenge_quran_title
    ChallengeType.GHARS -> Res.string.challenge_ghars_title
    ChallengeType.ALF_HASANA -> Res.string.challenge_alf_hasana_title
    ChallengeType.KALIMAT -> Res.string.challenge_kalimat_title
    ChallengeType.HAWQALA -> Res.string.challenge_hawqala_title
}
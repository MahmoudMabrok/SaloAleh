package tools.mo3ta.salo.ui.rajab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.rajab.RAJAB_SALAWAT_DAILY_TARGET
import tools.mo3ta.salo.domain.rajab.RajabFinisher
import tools.mo3ta.salo.domain.rajab.RajabPrepMonth
import tools.mo3ta.salo.domain.rajab.RajabWirdId
import tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
import tools.mo3ta.salo.domain.rajab.formatRajabDistinctMushafPagesPhrase
import tools.mo3ta.salo.domain.rajab.formatRajabKhatmaDailyProgress
import tools.mo3ta.salo.domain.rajab.formatRajabPagesPerDay
import tools.mo3ta.salo.domain.rajab.formatRajabSalawatDailyProgress
import tools.mo3ta.salo.domain.rajab.rajabPrepMonthCertificateLockHintMonthName
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rajab_adhkar_evening_short
import tools.mo3ta.salo.generated.resources.rajab_adhkar_morning_short
import tools.mo3ta.salo.generated.resources.rajab_adhkar_period_done
import tools.mo3ta.salo.generated.resources.rajab_adhkar_period_pending
import tools.mo3ta.salo.generated.resources.rajab_adhkar_title
import tools.mo3ta.salo.generated.resources.rajab_albaqara_done
import tools.mo3ta.salo.generated.resources.rajab_albaqara_not_done
import tools.mo3ta.salo.generated.resources.rajab_albaqara_title
import tools.mo3ta.salo.generated.resources.rajab_deed_subtitle_done
import tools.mo3ta.salo.generated.resources.rajab_deed_subtitle_pending
import tools.mo3ta.salo.generated.resources.rajab_qiyam_title
import tools.mo3ta.salo.generated.resources.rajab_sadaqah_title
import tools.mo3ta.salo.generated.resources.rajab_sadaqah_card_community_month
import tools.mo3ta.salo.generated.resources.rajab_sadaqah_card_community_today
import tools.mo3ta.salo.generated.resources.rajab_sadaqah_card_yours_month
import tools.mo3ta.salo.generated.resources.rajab_sadaqah_card_yours_today
import tools.mo3ta.salo.generated.resources.rajab_silat_rahim_title
import tools.mo3ta.salo.generated.resources.rajab_khatma_distinct_pages_month
import tools.mo3ta.salo.generated.resources.rajab_khatma_progress
import tools.mo3ta.salo.generated.resources.rajab_khatma_rajab_goal_cta
import tools.mo3ta.salo.generated.resources.rajab_khatma_title
import tools.mo3ta.salo.generated.resources.rajab_month_certificate_locked_hint
import tools.mo3ta.salo.generated.resources.rajab_salawat_progress
import tools.mo3ta.salo.generated.resources.rajab_salawat_title
import tools.mo3ta.salo.generated.resources.rajab_works_section_subtitle
import tools.mo3ta.salo.generated.resources.rajab_works_section_title
import tools.mo3ta.salo.generated.resources.shaban_khatma_shaban_goal_cta
import tools.mo3ta.salo.generated.resources.shaban_khatma_title
import tools.mo3ta.salo.generated.resources.shaban_works_locked_opens_hijri
import tools.mo3ta.salo.generated.resources.shaban_works_section_subtitle
import tools.mo3ta.salo.generated.resources.shaban_works_section_title
import tools.mo3ta.salo.presentation.RajabWorksUiState
import tools.mo3ta.salo.presentation.sadaqaCardFor
import tools.mo3ta.salo.ui.components.rajabRippleClickable

object RajabWorksTags {
    const val SECTION = "rajab_works_section"
    const val SHABAN_SECTION = "shaban_works_section"
    const val SHABAN_LOCKED = "shaban_works_locked"
    const val MONTH_CERTIFICATE_LOCKED_HINT = "rajab_month_certificate_locked_hint"

    fun workCard(wirdId: RajabWirdId): String = "rajab_work_card_${wirdId.name}"
}

@Composable
fun RajabWorksSection(
    state: RajabWorksUiState,
    onOpenKhatma: () -> Unit,
    onOpenAlBaqara: () -> Unit,
    onOpenSalawat: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenSadaqah: () -> Unit,
    onOpenSilatRahim: () -> Unit,
    onOpenQiyam: () -> Unit,
    onApplyRajabKhatmaGoal: () -> Unit,
    showRajabKhatmaCta: Boolean,
    onOpenMonthCertificate: () -> Unit,
    onMonthCertificateLockedClick: () -> Unit,
    monthCertificateHighlighted: Boolean,
    monthCertificateUnlocked: Boolean,
    modifier: Modifier = Modifier,
) {
    PrepWorksSection(
        prepMonth = RajabPrepMonth.Rajab,
        title = stringResource(Res.string.rajab_works_section_title),
        subtitle = stringResource(Res.string.rajab_works_section_subtitle),
        locked = false,
        lockedMessage = null,
        state = state,
        testTag = RajabWorksTags.SECTION,
        onOpenKhatma = onOpenKhatma,
        onOpenAlBaqara = onOpenAlBaqara,
        onOpenSalawat = onOpenSalawat,
        onOpenAdhkar = onOpenAdhkar,
        onOpenSadaqah = onOpenSadaqah,
        onOpenSilatRahim = onOpenSilatRahim,
        onOpenQiyam = onOpenQiyam,
        showKhatmaCta = showRajabKhatmaCta,
        khatmaPagesPreview = state.khatmaRajabPagesPreview,
        khatmaGoalIsSeasonEnd = state.khatmaGoalIsRajabEnd,
        onApplyKhatmaGoal = onApplyRajabKhatmaGoal,
        onOpenMonthCertificate = onOpenMonthCertificate,
        onMonthCertificateLockedClick = onMonthCertificateLockedClick,
        monthCertificateHighlighted = monthCertificateHighlighted,
        monthCertificateUnlocked = monthCertificateUnlocked,
        modifier = modifier,
    )
}

@Composable
fun ShabanWorksSection(
    state: RajabWorksUiState,
    onOpenKhatma: () -> Unit,
    onOpenAlBaqara: () -> Unit,
    onOpenSalawat: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenSadaqah: () -> Unit,
    onOpenSilatRahim: () -> Unit,
    onOpenQiyam: () -> Unit,
    onApplyShabanKhatmaGoal: () -> Unit,
    showShabanKhatmaCta: Boolean,
    onOpenMonthCertificate: () -> Unit,
    onMonthCertificateLockedClick: () -> Unit,
    monthCertificateHighlighted: Boolean,
    monthCertificateUnlocked: Boolean,
    modifier: Modifier = Modifier,
) {
    val locked = !state.shabanUnlocked
    val lockedMessage = if (locked && state.shabanOpensOnHijriLine.isNotBlank()) {
        val hijri = stringResource(
            Res.string.shaban_works_locked_opens_hijri,
            state.shabanOpensOnHijriLine,
        )
        val greg = state.shabanOpensOnGregorianLine
        if (greg.isNotBlank()) "$hijri\n$greg" else hijri
    } else {
        null
    }
    PrepWorksSection(
        prepMonth = RajabPrepMonth.Shaban,
        title = stringResource(Res.string.shaban_works_section_title),
        subtitle = stringResource(Res.string.shaban_works_section_subtitle),
        locked = locked,
        lockedMessage = lockedMessage,
        state = state,
        testTag = RajabWorksTags.SHABAN_SECTION,
        onOpenKhatma = onOpenKhatma,
        onOpenAlBaqara = onOpenAlBaqara,
        onOpenSalawat = onOpenSalawat,
        onOpenAdhkar = onOpenAdhkar,
        onOpenSadaqah = onOpenSadaqah,
        onOpenSilatRahim = onOpenSilatRahim,
        onOpenQiyam = onOpenQiyam,
        showKhatmaCta = showShabanKhatmaCta,
        khatmaPagesPreview = state.khatmaShabanPagesPreview,
        khatmaGoalIsSeasonEnd = state.khatmaGoalIsShabanEnd,
        onApplyKhatmaGoal = onApplyShabanKhatmaGoal,
        onOpenMonthCertificate = onOpenMonthCertificate,
        onMonthCertificateLockedClick = onMonthCertificateLockedClick,
        monthCertificateHighlighted = monthCertificateHighlighted,
        monthCertificateUnlocked = monthCertificateUnlocked,
        modifier = modifier,
    )
}

@Composable
private fun PrepWorksSection(
    prepMonth: RajabPrepMonth,
    title: String,
    subtitle: String,
    locked: Boolean,
    lockedMessage: String?,
    state: RajabWorksUiState,
    testTag: String,
    onOpenKhatma: () -> Unit,
    onOpenAlBaqara: () -> Unit,
    onOpenSalawat: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenSadaqah: () -> Unit,
    onOpenSilatRahim: () -> Unit,
    onOpenQiyam: () -> Unit,
    showKhatmaCta: Boolean,
    khatmaPagesPreview: Int?,
    khatmaGoalIsSeasonEnd: Boolean,
    onApplyKhatmaGoal: () -> Unit,
    onOpenMonthCertificate: () -> Unit,
    onMonthCertificateLockedClick: () -> Unit,
    monthCertificateHighlighted: Boolean,
    monthCertificateUnlocked: Boolean,
    modifier: Modifier = Modifier,
) {
    val certLocked = !monthCertificateUnlocked
    val khatmaTitle = when (prepMonth) {
        RajabPrepMonth.Rajab -> stringResource(Res.string.rajab_khatma_title)
        RajabPrepMonth.Shaban -> stringResource(Res.string.shaban_khatma_title)
    }
    val contentAlpha = if (locked) 0.42f else 1f
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = RajabUiTheme.sectionSurface(),
        border = BorderStroke(1.dp, RajabUiTheme.border()),
        shadowElevation = 1.dp,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = RajabUiTheme.titleText(),
                )
                if (locked) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = RajabUiTheme.mutedText(),
                        modifier = Modifier
                            .size(22.dp)
                            .testTag(RajabWorksTags.SHABAN_LOCKED),
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = RajabUiTheme.bodyText(),
                lineHeight = 22.sp,
            )
            RajabMonthCertificateEntryButton(
                highlighted = monthCertificateHighlighted,
                locked = certLocked,
                onClick = onOpenMonthCertificate,
                onLockedClick = onMonthCertificateLockedClick,
            )
            if (certLocked) {
                Text(
                    text = stringResource(
                        Res.string.rajab_month_certificate_locked_hint,
                        rajabPrepMonthCertificateLockHintMonthName(prepMonth),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(RajabWorksTags.MONTH_CERTIFICATE_LOCKED_HINT),
                    style = MaterialTheme.typography.bodySmall,
                    color = RajabUiTheme.mutedText(),
                    lineHeight = 20.sp,
                )
            }
            if (lockedMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RajabUiTheme.trackColor(),
                    border = BorderStroke(1.dp, RajabUiTheme.border()),
                ) {
                    Text(
                        text = lockedMessage,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = RajabUiTheme.mutedText(),
                        lineHeight = 20.sp,
                    )
                }
            }
            Column(
                modifier = Modifier.alpha(contentAlpha),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (locked) {
                    LockedRajabDeedRow(title = khatmaTitle)
                    LockedRajabDeedRow(title = stringResource(Res.string.rajab_albaqara_title))
                    LockedRajabDeedRow(title = stringResource(Res.string.rajab_salawat_title))
                    LockedRajabDeedRow(title = stringResource(Res.string.rajab_adhkar_title))
                    LockedRajabDeedRow(title = stringResource(Res.string.rajab_sadaqah_title))
                    LockedRajabDeedRow(title = stringResource(Res.string.rajab_silat_rahim_title))
                    LockedRajabDeedRow(title = stringResource(Res.string.rajab_qiyam_title))
                } else {
                    RajabWorkDeedCard(
                        title = khatmaTitle,
                        finishers = state.communityFinishers.forWird(RajabWirdId.KhatmaWird),
                        wirdId = RajabWirdId.KhatmaWird,
                        subtitle = buildString {
                            append(
                                if (state.khatmaWirdTarget > 0) {
                                    formatRajabKhatmaDailyProgress(state.khatmaTodayNew, state.khatmaWirdTarget)
                                } else {
                                    formatRajabKhatmaDailyProgress(state.khatmaReadCount, KHATMA_PAGE_COUNT)
                                },
                            )
                            val distinct = state.khatmaDistinctPagesFor(prepMonth)
                            if (distinct > 0) {
                                append('\n')
                                append(
                                    stringResource(
                                        Res.string.rajab_khatma_distinct_pages_month,
                                        formatRajabDistinctMushafPagesPhrase(distinct),
                                    ),
                                )
                            }
                        },
                        subtitleMaxLines = 4,
                        done = RajabWirdId.KhatmaWird in state.attestedWirdIds,
                        progress = if (state.khatmaWirdTarget > 0) {
                            state.khatmaTodayNew.toFloat() / state.khatmaWirdTarget
                        } else {
                            state.khatmaReadCount.toFloat() / tools.mo3ta.salo.domain.KHATMA_PAGE_COUNT
                        },
                        enabled = true,
                        onClick = onOpenKhatma,
                    )
                    RajabWorkDeedCard(
                        title = stringResource(Res.string.rajab_albaqara_title),
                        finishers = state.communityFinishers.forWird(RajabWirdId.AlBaqara),
                        wirdId = RajabWirdId.AlBaqara,
                        subtitle = if (state.alBaqaraDone) {
                            stringResource(Res.string.rajab_albaqara_done)
                        } else {
                            stringResource(Res.string.rajab_albaqara_not_done)
                        },
                        done = RajabWirdId.AlBaqara in state.attestedWirdIds,
                        progress = if (state.alBaqaraDone) 1f else 0f,
                        enabled = true,
                        onClick = onOpenAlBaqara,
                    )
                    RajabWorkDeedCard(
                        title = stringResource(Res.string.rajab_salawat_title),
                        finishers = state.communityFinishers.forWird(RajabWirdId.Salawat1000),
                        wirdId = RajabWirdId.Salawat1000,
                        subtitle = stringResource(
                            Res.string.rajab_salawat_progress,
                            formatRajabSalawatDailyProgress(state.salawatToday, RAJAB_SALAWAT_DAILY_TARGET),
                        ),
                        done = RajabWirdId.Salawat1000 in state.attestedWirdIds,
                        progress = state.salawatToday.toFloat() / RAJAB_SALAWAT_DAILY_TARGET,
                        enabled = true,
                        onClick = onOpenSalawat,
                    )
                    val morningShort = stringResource(Res.string.rajab_adhkar_morning_short)
                    val eveningShort = stringResource(Res.string.rajab_adhkar_evening_short)
                    val periodDone = stringResource(Res.string.rajab_adhkar_period_done)
                    val periodPending = stringResource(Res.string.rajab_adhkar_period_pending)
                    RajabWorkDeedCard(
                        title = stringResource(Res.string.rajab_adhkar_title),
                        finishers = emptyList(),
                        wirdId = null,
                        extraFinishers = listOf(
                            RajabWirdId.AdhkarMorning to state.communityFinishers.forWird(RajabWirdId.AdhkarMorning),
                            RajabWirdId.AdhkarEvening to state.communityFinishers.forWird(RajabWirdId.AdhkarEvening),
                        ),
                        subtitle = adhkarPeriodSubtitle(
                            morningShort,
                            eveningShort,
                            state.adhkarMorningDone,
                            state.adhkarEveningDone,
                            periodDone,
                            periodPending,
                        ),
                        done = RajabWirdId.AdhkarMorning in state.attestedWirdIds &&
                            RajabWirdId.AdhkarEvening in state.attestedWirdIds,
                        progress = (
                            (if (state.adhkarMorningDone) 1 else 0) +
                                (if (state.adhkarEveningDone) 1 else 0)
                            ) / 2f,
                        enabled = true,
                        onClick = onOpenAdhkar,
                    )
                    val deedPending = stringResource(Res.string.rajab_deed_subtitle_pending)
                    val deedDone = stringResource(Res.string.rajab_deed_subtitle_done)
                    val sadaqaCard = state.sadaqaCardFor(prepMonth)
                    val sadaqaCommunityTodayLine = stringResource(
                        Res.string.rajab_sadaqah_card_community_today,
                        formatRajabAmountLabel(state.communitySadaqaTodayTotal),
                    )
                    val sadaqaCommunityMonthLine = stringResource(
                        Res.string.rajab_sadaqah_card_community_month,
                        sadaqaCard.hijriMonthLabel,
                        formatRajabAmountLabel(sadaqaCard.communityMonthTotal),
                    )
                    val sadaqaYoursTodayLine = if (state.sadaqaDailyTotal > 0) {
                        stringResource(
                            Res.string.rajab_sadaqah_card_yours_today,
                            formatRajabAmountLabel(state.sadaqaDailyTotal),
                        )
                    } else {
                        null
                    }
                    val sadaqaYoursMonthLine = if (sadaqaCard.personalMonthTotal > 0) {
                        stringResource(
                            Res.string.rajab_sadaqah_card_yours_month,
                            sadaqaCard.hijriMonthLabel,
                            formatRajabAmountLabel(sadaqaCard.personalMonthTotal),
                        )
                    } else {
                        null
                    }
                    RajabWorkDeedCard(
                        title = stringResource(Res.string.rajab_sadaqah_title),
                        finishers = state.communityFinishers.forWird(RajabWirdId.Sadaqah),
                        wirdId = RajabWirdId.Sadaqah,
                        subtitle = buildString {
                            append(if (RajabWirdId.Sadaqah in state.attestedWirdIds) deedDone else deedPending)
                            append('\n').append(sadaqaCommunityTodayLine)
                            append('\n').append(sadaqaCommunityMonthLine)
                            sadaqaYoursTodayLine?.let { append('\n').append(it) }
                            sadaqaYoursMonthLine?.let { append('\n').append(it) }
                        },
                        subtitleMaxLines = 6,
                        done = RajabWirdId.Sadaqah in state.attestedWirdIds,
                        progress = if (RajabWirdId.Sadaqah in state.attestedWirdIds) 1f else 0f,
                        enabled = true,
                        onClick = onOpenSadaqah,
                    )
                    RajabWorkDeedCard(
                        title = stringResource(Res.string.rajab_silat_rahim_title),
                        finishers = state.communityFinishers.forWird(RajabWirdId.SilatRahim),
                        wirdId = RajabWirdId.SilatRahim,
                        subtitle = if (RajabWirdId.SilatRahim in state.attestedWirdIds) deedDone else deedPending,
                        done = RajabWirdId.SilatRahim in state.attestedWirdIds,
                        progress = if (RajabWirdId.SilatRahim in state.attestedWirdIds) 1f else 0f,
                        enabled = true,
                        onClick = onOpenSilatRahim,
                    )
                    RajabWorkDeedCard(
                        title = stringResource(Res.string.rajab_qiyam_title),
                        finishers = state.communityFinishers.forWird(RajabWirdId.QiyamLayl),
                        wirdId = RajabWirdId.QiyamLayl,
                        subtitle = if (RajabWirdId.QiyamLayl in state.attestedWirdIds) deedDone else deedPending,
                        done = RajabWirdId.QiyamLayl in state.attestedWirdIds,
                        progress = if (RajabWirdId.QiyamLayl in state.attestedWirdIds) 1f else 0f,
                        enabled = true,
                        onClick = onOpenQiyam,
                    )
                }
            }
            if (!locked && showKhatmaCta && khatmaPagesPreview != null && !khatmaGoalIsSeasonEnd) {
                val ctaRes = when (prepMonth) {
                    RajabPrepMonth.Rajab -> Res.string.rajab_khatma_rajab_goal_cta
                    RajabPrepMonth.Shaban -> Res.string.shaban_khatma_shaban_goal_cta
                }
                OutlinedButton(
                    onClick = onApplyKhatmaGoal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, RajabUiTheme.accent()),
                ) {
                    Text(
                        text = stringResource(
                            ctaRes,
                            formatRajabPagesPerDay(khatmaPagesPreview),
                        ),
                        color = RajabUiTheme.accent(),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

private fun RajabWorksUiState.khatmaDistinctPagesFor(prepMonth: RajabPrepMonth): Int = when (prepMonth) {
    RajabPrepMonth.Rajab -> khatmaDistinctPagesRajabMonth
    RajabPrepMonth.Shaban -> khatmaDistinctPagesShabanMonth
}

@Composable
private fun LockedRajabDeedRow(title: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = RajabUiTheme.cardSurface(),
        border = BorderStroke(1.dp, RajabUiTheme.border()),
    ) {
        Text(
            text = title,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = RajabUiTheme.titleText(),
            lineHeight = 22.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun adhkarPeriodSubtitle(
    morning: String,
    evening: String,
    morningDone: Boolean,
    eveningDone: Boolean,
    periodDone: String,
    periodPending: String,
): String = buildString {
    append(morning)
    append(": ")
    append(if (morningDone) periodDone else periodPending)
    append("، ")
    append(evening)
    append(": ")
    append(if (eveningDone) periodDone else periodPending)
}

@Composable
private fun RajabWorkDeedCard(
    title: String,
    subtitle: String,
    done: Boolean,
    progress: Float,
    enabled: Boolean,
    onClick: () -> Unit,
    finishers: List<RajabFinisher> = emptyList(),
    wirdId: RajabWirdId? = null,
    extraFinishers: List<Pair<RajabWirdId, List<RajabFinisher>>> = emptyList(),
    subtitleMaxLines: Int = 2,
) {
    val clamped = progress.coerceIn(0f, 1f)
    val percent = remember(clamped) { (clamped * 100f).toInt().coerceIn(0, 100) }
    val clickModifier = if (enabled) {
        Modifier.rajabRippleClickable(onClick = onClick)
    } else {
        Modifier
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(clickModifier)
            .then(if (wirdId != null) Modifier.testTag(RajabWorksTags.workCard(wirdId)) else Modifier),
        shape = RoundedCornerShape(14.dp),
        color = RajabUiTheme.cardSurface(),
        border = BorderStroke(1.dp, RajabUiTheme.border()),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = RajabUiTheme.titleText(),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 22.sp,
                    )
                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        color = RajabUiTheme.bodyText(),
                        lineHeight = 20.sp,
                        maxLines = subtitleMaxLines,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (done) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(RajabUiTheme.accent().copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = RajabUiTheme.accent(),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RajabWorkProgressBar(
                    progress = clamped,
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp),
                )
                Text(
                    text = "${percent.toArabicDigits()}٪",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = RajabUiTheme.mutedText(),
                    textAlign = TextAlign.End,
                )
            }
            if (wirdId != null && finishers.isNotEmpty()) {
                RajabWirdFinishersInline(
                    wirdId = wirdId,
                    finishers = finishers,
                )
            }
            extraFinishers.forEach { (id, list) ->
                if (list.isEmpty()) return@forEach
                RajabWirdFinishersInline(
                    wirdId = id,
                    finishers = list,
                    inlineLabelRes = rajabAdhkarFinisherInlineLabelRes(id),
                )
            }
        }
    }
}

@Composable
fun RajabWorkProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val track = RajabUiTheme.trackColor()
    val fill = RajabUiTheme.accent()
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50)),
    ) {
        Box(Modifier.matchParentSize().background(track))
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .background(fill),
        )
    }
}
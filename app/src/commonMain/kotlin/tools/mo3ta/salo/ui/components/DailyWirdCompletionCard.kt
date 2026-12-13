package tools.mo3ta.salo.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.rajab.toArabicDigits
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.daily_wird_attest_cta
import tools.mo3ta.salo.generated.resources.daily_wird_attested_body
import tools.mo3ta.salo.generated.resources.daily_wird_community_line
import tools.mo3ta.salo.generated.resources.daily_wird_community_loading
import tools.mo3ta.salo.generated.resources.daily_wird_saved_account
import tools.mo3ta.salo.generated.resources.daily_wird_share
import tools.mo3ta.salo.generated.resources.rajab_wird_share_card_byline
import tools.mo3ta.salo.ui.performSuccessHaptic
import tools.mo3ta.salo.ui.rajab.RajabUiTheme
import tools.mo3ta.salo.ui.rajab.embedDisplayNameForShare

object DailyWirdCardTags {
    const val CARD = "daily_wird_card"
    const val DONE_BOX = "daily_wird_done_box"
    const val ATTEST_BUTTON = "daily_wird_attest_button"
    const val COMMUNITY_LOADING = "daily_wird_community_loading"
}

@Composable
fun DailyWirdCompletionCard(
    badgeLabel: String,
    title: String,
    dateLine: String,
    communityCount: Int?,
    communityLoading: Boolean = false,
    objectiveDone: Boolean,
    attested: Boolean,
    onAttest: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
    openChallenge: (() -> Unit)? = null,
    hexBandLabel: String,
    sharerDisplayName: String? = null,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(DailyWirdCardTags.CARD),
        shape = RoundedCornerShape(20.dp),
        color = RajabUiTheme.cardSurface(),
        border = androidx.compose.foundation.BorderStroke(1.dp, RajabUiTheme.border()),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            WirdMedallionBadge(label = badgeLabel, bandLabel = hexBandLabel)

            sharerDisplayName?.let { rawName ->
                Text(
                    text = stringResource(
                        Res.string.rajab_wird_share_card_byline,
                        embedDisplayNameForShare(rawName),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                    fontWeight = FontWeight.SemiBold,
                    color = RajabUiTheme.accent(),
                    lineHeight = 24.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Clip,
                )
            }

            Text(
                text = title,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineSmall.copy(textDirection = TextDirection.Rtl),
                fontWeight = FontWeight.Bold,
                color = RajabUiTheme.titleText(),
                lineHeight = 32.sp,
                textAlign = TextAlign.Center,
            )

            InfoRow(
                icon = {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = RajabUiTheme.mutedText(),
                        modifier = Modifier.size(20.dp),
                    )
                },
                text = dateLine,
            )

            when {
                communityLoading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(DailyWirdCardTags.COMMUNITY_LOADING),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = RajabUiTheme.accent(),
                        )
                        Text(
                            text = stringResource(Res.string.daily_wird_community_loading),
                            fontSize = 14.sp,
                            color = RajabUiTheme.mutedText(),
                        )
                    }
                }
                communityCount != null && communityCount > 0 -> {
                    InfoRow(
                        icon = {
                            Icon(
                                Icons.Default.Groups,
                                contentDescription = null,
                                tint = RajabUiTheme.mutedText(),
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        text = stringResource(
                            Res.string.daily_wird_community_line,
                            communityCount.toArabicDigits(),
                        ),
                    )
                }
            }

            AttestationBlock(
                attested = attested,
                objectiveDone = objectiveDone,
                openChallenge = openChallenge,
                onAttest = {
                    performSuccessHaptic()
                    onAttest()
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.daily_wird_saved_account),
                    style = MaterialTheme.typography.bodySmall,
                    color = RajabUiTheme.mutedText(),
                )
                TextButton(onClick = onShare) {
                    Text(
                        stringResource(Res.string.daily_wird_share),
                        color = RajabUiTheme.accent(),
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Default.Share,
                        contentDescription = null,
                        tint = RajabUiTheme.accent(),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AttestationBlock(
    attested: Boolean,
    objectiveDone: Boolean,
    openChallenge: (() -> Unit)?,
    onAttest: () -> Unit,
) {
    AnimatedVisibility(
        visible = attested,
        enter = fadeIn() + scaleIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(DailyWirdCardTags.DONE_BOX),
            color = RajabUiTheme.doneFill(),
            shape = RoundedCornerShape(14.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = RajabUiTheme.accent(),
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = stringResource(Res.string.daily_wird_attested_body),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = RajabUiTheme.doneText(),
                    lineHeight = 24.sp,
                )
            }
        }
    }

    if (!attested) {
        when {
            objectiveDone -> {
                Button(
                    onClick = onAttest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag(DailyWirdCardTags.ATTEST_BUTTON),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RajabUiTheme.accent(),
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        stringResource(Res.string.daily_wird_attest_cta),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    )
                }
            }
            openChallenge != null -> {
                Button(
                    onClick = openChallenge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RajabUiTheme.accent(),
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        stringResource(Res.string.daily_wird_attest_cta),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(icon: @Composable () -> Unit, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        icon()
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            color = RajabUiTheme.bodyText(),
            lineHeight = 22.sp,
            textAlign = TextAlign.Start,
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
        )
    }
}

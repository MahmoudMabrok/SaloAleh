package tools.mo3ta.salo.ui.challenges

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.ChallengeFreezePillPhrase
import tools.mo3ta.salo.domain.challengeFreezePillPhrase
import tools.mo3ta.salo.domain.hubFreezePillVisibleSnowflakes
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.challenges_card_freeze_a11y_many
import tools.mo3ta.salo.generated.resources.challenges_card_freeze_a11y_one
import tools.mo3ta.salo.generated.resources.challenges_card_freeze_a11y_two
import tools.mo3ta.salo.generated.resources.challenges_card_freeze_a11y_zero
import tools.mo3ta.salo.ui.toArabicIndicDigits

private val HubFreezeActiveColor = Color(0xFFB8E4F0)
private val HubFreezeMutedColor = Color(0xFF6E8494)

@Composable
fun challengeFreezePillContentDescription(remaining: Int): String {
    return when (challengeFreezePillPhrase(remaining)) {
        ChallengeFreezePillPhrase.ZERO -> stringResource(Res.string.challenges_card_freeze_a11y_zero)
        ChallengeFreezePillPhrase.ONE -> stringResource(Res.string.challenges_card_freeze_a11y_one)
        ChallengeFreezePillPhrase.TWO -> stringResource(Res.string.challenges_card_freeze_a11y_two)
        ChallengeFreezePillPhrase.MANY -> stringResource(
            Res.string.challenges_card_freeze_a11y_many,
            remaining.coerceAtLeast(0).toArabicIndicDigits(),
        )
    }
}

@Composable
fun HubFreezeRemainingPill(
    freezeRemaining: Int,
    onClick: (() -> Unit)? = null,
    compact: Boolean = false,
    goldVariant: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val muted = freezeRemaining <= 0
    val textColor = when {
        goldVariant && muted -> Color(0xFF9BB4C4)
        goldVariant -> Color(0xFFE6F7FF)
        muted -> HubFreezeMutedColor
        else -> HubFreezeActiveColor
    }
    val surfaceColor = when {
        goldVariant -> Color(0xFF0D2838).copy(alpha = 0.65f)
        muted -> Color.White.copy(alpha = 0.05f)
        else -> Color(0xFF1E3A52).copy(alpha = 0.55f)
    }
    val borderColor = when {
        goldVariant && muted -> Color(0xFF8BA8B8).copy(alpha = 0.35f)
        goldVariant -> Color(0xFFC8EEFF).copy(alpha = 0.55f)
        muted -> Color.White.copy(alpha = 0.06f)
        else -> HubFreezeActiveColor.copy(alpha = 0.35f)
    }
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    val a11y = challengeFreezePillContentDescription(freezeRemaining)
    val iconSize = if (compact) 10.dp else 11.dp
    val spacing = if (compact) 1.dp else 2.dp
    val (iconCount, overflow) = hubFreezePillVisibleSnowflakes(freezeRemaining)

    Surface(
        modifier = modifier
            .then(clickModifier)
            .semantics { contentDescription = a11y }
            .testTag("challenge_freeze_pill"),
        shape = RoundedCornerShape(20.dp),
        color = surfaceColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 5.dp else 7.dp,
                vertical = if (compact) 1.dp else 2.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(iconCount) {
                Icon(
                    imageVector = Icons.Filled.AcUnit,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(iconSize),
                )
            }
            if (overflow != null && overflow > 0) {
                Text(
                    text = "+" + overflow.toArabicIndicDigits(),
                    color = textColor,
                    fontSize = if (compact) 9.sp else 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun HubCardStreakFreezeRow(
    streak: Int,
    freezeRemaining: Int,
    onStreakClick: (() -> Unit)?,
    compact: Boolean,
    goldStreak: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (streak > 0) {
            if (goldStreak) {
                HubGoldStreakPill(streak = streak, onClick = onStreakClick, compact = compact)
            } else {
                HubSoftStreakPill(streak = streak, onClick = onStreakClick, compact = compact)
            }
        }
        HubFreezeRemainingPill(
            freezeRemaining = freezeRemaining,
            onClick = onStreakClick,
            compact = compact,
            goldVariant = goldStreak,
        )
    }
}
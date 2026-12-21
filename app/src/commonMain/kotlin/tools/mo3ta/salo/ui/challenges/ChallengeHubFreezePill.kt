package tools.mo3ta.salo.ui.challenges

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.ChallengeFreezePillPhrase
import tools.mo3ta.salo.domain.challengeFreezePillPhrase
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.challenges_card_freeze_many
import tools.mo3ta.salo.generated.resources.challenges_card_freeze_one
import tools.mo3ta.salo.generated.resources.challenges_card_freeze_two
import tools.mo3ta.salo.generated.resources.challenges_card_freeze_zero
import tools.mo3ta.salo.ui.toArabicIndicDigits

private val HubFreezeActiveColor = Color(0xFFB8E4F0)
private val HubFreezeMutedColor = Color(0xFF6E8494)

@Composable
fun challengeFreezePillLabel(remaining: Int): String {
    return when (challengeFreezePillPhrase(remaining)) {
        ChallengeFreezePillPhrase.ZERO -> stringResource(Res.string.challenges_card_freeze_zero)
        ChallengeFreezePillPhrase.ONE -> stringResource(Res.string.challenges_card_freeze_one)
        ChallengeFreezePillPhrase.TWO -> stringResource(Res.string.challenges_card_freeze_two)
        ChallengeFreezePillPhrase.MANY -> stringResource(
            Res.string.challenges_card_freeze_many,
            remaining.toArabicIndicDigits(),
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
    Surface(
        modifier = modifier
            .then(clickModifier)
            .testTag("challenge_freeze_pill"),
        shape = RoundedCornerShape(20.dp),
        color = surfaceColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Text(
            text = challengeFreezePillLabel(freezeRemaining),
            color = textColor,
            fontSize = if (compact) 9.5.sp else 10.5.sp,
            fontWeight = if (muted) FontWeight.SemiBold else FontWeight.ExtraBold,
            maxLines = 1,
            modifier = Modifier.padding(
                horizontal = if (compact) 5.dp else 7.dp,
                vertical = if (compact) 1.dp else 2.dp,
            ),
        )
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
    androidx.compose.foundation.layout.Row(
        modifier = modifier,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(if (compact) 3.dp else 5.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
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
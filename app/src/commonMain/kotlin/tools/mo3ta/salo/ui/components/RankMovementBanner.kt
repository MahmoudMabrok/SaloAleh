package tools.mo3ta.salo.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.RankMovement
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.rank_climbed_few
import tools.mo3ta.salo.generated.resources.rank_climbed_many
import tools.mo3ta.salo.generated.resources.rank_climbed_one
import tools.mo3ta.salo.generated.resources.rank_climbed_two
import tools.mo3ta.salo.generated.resources.rank_drop_encouragement
import tools.mo3ta.salo.generated.resources.rank_dropped_few
import tools.mo3ta.salo.generated.resources.rank_dropped_many
import tools.mo3ta.salo.generated.resources.rank_dropped_one
import tools.mo3ta.salo.generated.resources.rank_dropped_two
import tools.mo3ta.salo.generated.resources.since_last_visit

@Composable
fun RankMovementBanner(
    delta: Int?,
    oldRank: Int,
    newRank: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    skipAutoDismissForTest: Boolean = false,
) {
    val movement = remember(oldRank, newRank) { RankMovement.snapshot(oldRank, newRank) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(delta, movement.shouldShow) {
        if (delta != null && movement.shouldShow) {
            visible = true
            if (!skipAutoDismissForTest) {
                delay(4000)
                visible = false
                delay(300)
                onDismiss()
            }
        }
    }

    RankMovementBannerContent(
        movement = movement,
        visible = visible,
        onDismiss = {
            visible = false
            onDismiss()
        },
        modifier = modifier,
    )
}

@Composable
internal fun RankMovementBannerContent(
    movement: RankMovement.Snapshot,
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rose = movement.direction == RankMovement.Direction.Rose
    val bgColor = if (rose) Color(0xFF1A2A1A) else Color(0xFF252320)
    val accentColor = if (rose) Color(0xFF4A8A4A) else Color(0xFF8A7A50)
    val textColor = if (rose) Color(0xFF4AEE4A) else Color(0xFFD4C49A)

    AnimatedVisibility(
        visible = visible && movement.shouldShow,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .testTag("rank_movement_banner")
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .background(
                    color = bgColor,
                    shape = RoundedCornerShape(12.dp),
                )
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                ) { onDismiss() }
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Text(
                text = stringResource(Res.string.since_last_visit),
                style = MaterialTheme.typography.bodySmall,
                color = accentColor,
            )
            Text(
                text = rankMovementHeadline(rose = rose, count = movement.positions),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
            )
            if (!rose) {
                Text(
                    text = stringResource(Res.string.rank_drop_encouragement),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9A9080),
                )
            }
            Text(
                text = RankMovement.rankTransitionLabel(movement.oldRank, movement.newRank),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF666666),
            )
        }
    }
}

@Composable
private fun rankMovementHeadline(rose: Boolean, count: Int): String {
    return if (rose) {
        when (count) {
            1 -> stringResource(Res.string.rank_climbed_one)
            2 -> stringResource(Res.string.rank_climbed_two)
            in 3..10 -> stringResource(Res.string.rank_climbed_few, count)
            else -> stringResource(Res.string.rank_climbed_many, count)
        }
    } else {
        when (count) {
            1 -> stringResource(Res.string.rank_dropped_one)
            2 -> stringResource(Res.string.rank_dropped_two)
            in 3..10 -> stringResource(Res.string.rank_dropped_few, count)
            else -> stringResource(Res.string.rank_dropped_many, count)
        }
    }
}
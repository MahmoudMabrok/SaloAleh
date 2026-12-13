package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.daily_wird_attest_cta
import tools.mo3ta.salo.generated.resources.daily_wird_attested_body
import tools.mo3ta.salo.generated.resources.daily_wird_badge_in_day
import tools.mo3ta.salo.generated.resources.daily_wird_community_line
import tools.mo3ta.salo.generated.resources.daily_wird_saved_account
import tools.mo3ta.salo.generated.resources.daily_wird_share
import tools.mo3ta.salo.ui.quran.QuranColors

object DailyWirdCardTags {
    const val CARD = "daily_wird_card"
    const val DONE_BOX = "daily_wird_done_box"
    const val ATTEST_BUTTON = "daily_wird_attest_button"
}

@Composable
fun DailyWirdCompletionCard(
    badgeLabel: String,
    title: String,
    dateLine: String,
    communityCount: Int?,
    objectiveDone: Boolean,
    attested: Boolean,
    onAttest: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
    openChallenge: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(DailyWirdCardTags.CARD),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                WirdHexagonBadge(label = badgeLabel)
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A2E28),
                        lineHeight = 24.sp,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFF6B7C76), modifier = Modifier.size(18.dp))
                Text(text = dateLine, fontSize = 13.sp, color = Color(0xFF4A5C56), lineHeight = 18.sp)
            }
            if (communityCount != null && communityCount > 0) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Groups, contentDescription = null, tint = Color(0xFF6B7C76), modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(Res.string.daily_wird_community_line, communityCount),
                        fontSize = 13.sp,
                        color = Color(0xFF4A5C56),
                    )
                }
            }
            when {
                attested -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFE8F5EE))
                            .padding(14.dp)
                            .testTag(DailyWirdCardTags.DONE_BOX),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E8B57), modifier = Modifier.size(22.dp))
                            Text(
                                text = stringResource(Res.string.daily_wird_attested_body),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1F4D3A),
                                lineHeight = 20.sp,
                            )
                        }
                    }
                }
                objectiveDone -> {
                    Button(
                        onClick = onAttest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(DailyWirdCardTags.ATTEST_BUTTON),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QuranColors.LightTeal,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(stringResource(Res.string.daily_wird_attest_cta), fontWeight = FontWeight.SemiBold)
                    }
                }
                openChallenge != null -> {
                    Button(
                        onClick = openChallenge,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QuranColors.LightTeal,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(stringResource(Res.string.daily_wird_attest_cta), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.daily_wird_saved_account),
                    fontSize = 12.sp,
                    color = Color(0xFF9AA8A3),
                )
                TextButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color(0xFF1976D2), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(stringResource(Res.string.daily_wird_share), color = Color(0xFF1976D2), fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun WirdHexagonBadge(label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFB8E4D8),
            modifier = Modifier.size(width = 72.dp, height = 76.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A4D40),
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp,
                    maxLines = 3,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(22.dp)
                .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(Color(0xFF2A8F72)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.daily_wird_badge_in_day),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            )
        }
    }
}
package tools.mo3ta.salo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.rajab.toArabicDigits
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
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val inDay = stringResource(Res.string.daily_wird_badge_in_day)
            WirdHexagonBadge(label = badgeLabel, inDayLabel = inDay)

            Text(
                text = title,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A2E28),
                lineHeight = 32.sp,
                textAlign = TextAlign.End,
            )

            InfoRow(
                icon = { Icon(Icons.Default.CalendarMonth, null, tint = Color(0xFF6B7C76), modifier = Modifier.size(20.dp)) },
                text = dateLine,
            )

            if (communityCount != null && communityCount > 0) {
                InfoRow(
                    icon = { Icon(Icons.Default.Groups, null, tint = Color(0xFF6B7C76), modifier = Modifier.size(20.dp)) },
                    text = stringResource(Res.string.daily_wird_community_line, communityCount.toArabicDigits()),
                )
            }

            when {
                attested -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFE8F5EE))
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag(DailyWirdCardTags.DONE_BOX),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF2E8B57),
                                modifier = Modifier.size(24.dp),
                            )
                            Text(
                                text = stringResource(Res.string.daily_wird_attested_body),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1F4D3A),
                                lineHeight = 22.sp,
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
                        Text(stringResource(Res.string.daily_wird_attest_cta), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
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
                        Text(stringResource(Res.string.daily_wird_attest_cta), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.daily_wird_saved_account),
                    fontSize = 13.sp,
                    color = Color(0xFF9AA8A3),
                )
                TextButton(onClick = onShare) {
                    Text(
                        stringResource(Res.string.daily_wird_share),
                        color = Color(0xFF1976D2),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color(0xFF1976D2), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoRow(icon: @Composable () -> Unit, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        icon()
        Text(text = text, fontSize = 14.sp, color = Color(0xFF4A5C56), lineHeight = 20.sp, modifier = Modifier.weight(1f))
    }
}

/** Pointy-top hexagon: upper mint body + lower «في يوم» band, single outline. */
@Composable
private fun WirdHexagonBadge(label: String, inDayLabel: String) {
    val topColor = Color(0xFFB8E4D8)
    val bandColor = Color(0xFF2A8F72)
    val bandFraction = 0.24f
    Box(
        modifier = Modifier
            .width(124.dp)
            .height(118.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val path = hexagonPath(w, h)
            val bandTop = h * (1f - bandFraction)
            drawPath(path, topColor)
            clipPath(path) {
                drawRect(bandColor, topLeft = Offset(0f, bandTop), size = Size(w, h - bandTop))
            }
            drawPath(path, Color(0xFF1F6B56).copy(alpha = 0.12f), style = Stroke(width = 1.5f))
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A4D40),
                    textAlign = TextAlign.Center,
                    lineHeight = 17.sp,
                    maxLines = 4,
                )
            }
            Text(
                text = inDayLabel,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun hexagonPath(width: Float, height: Float): Path = Path().apply {
    val insetX = width * 0.08f
    val midY = height * 0.22f
    moveTo(width / 2f, 0f)
    lineTo(width - insetX, midY)
    lineTo(width - insetX, height - midY)
    lineTo(width / 2f, height)
    lineTo(insetX, height - midY)
    lineTo(insetX, midY)
    close()
}
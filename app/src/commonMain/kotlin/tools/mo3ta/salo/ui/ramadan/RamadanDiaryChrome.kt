package tools.mo3ta.salo.ui.ramadan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.ramadan.HijriParts
import tools.mo3ta.salo.domain.ramadan.RamadanDailyPrayerTimes
import tools.mo3ta.salo.domain.ramadan.RamadanDebugOverride
import tools.mo3ta.salo.domain.ramadan.formatPrayerClock
import tools.mo3ta.salo.domain.ramadan.ramadanScorePercent
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.ramadan_last_ten_badge
import tools.mo3ta.salo.generated.resources.ramadan_label_iftar
import tools.mo3ta.salo.generated.resources.ramadan_label_suhoor
import tools.mo3ta.salo.generated.resources.ramadan_prayer_asr
import tools.mo3ta.salo.generated.resources.ramadan_prayer_dhuhr
import tools.mo3ta.salo.generated.resources.ramadan_prayer_fajr
import tools.mo3ta.salo.generated.resources.ramadan_prayer_isha
import tools.mo3ta.salo.generated.resources.ramadan_prayer_maghrib
import tools.mo3ta.salo.generated.resources.ramadan_prayer_sunrise
import tools.mo3ta.salo.generated.resources.ramadan_reminders_prayer_card
import tools.mo3ta.salo.generated.resources.ramadan_settings_calculation
import tools.mo3ta.salo.generated.resources.ramadan_settings_title

@Composable
internal fun RamadanGreenSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = RamadanPalette.Cream,
            checkedTrackColor = RamadanPalette.Teal,
            checkedBorderColor = RamadanPalette.Teal,
            uncheckedThumbColor = RamadanPalette.Cream,
            uncheckedTrackColor = Color(0xFFD8E0DB),
            uncheckedBorderColor = Color(0xFFB8C4BC),
        ),
    )
}

@Composable
internal fun RamadanHeroHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    trailingPill: String? = null,
    onSettings: (() -> Unit)? = null,
    heroExtra: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF154D30), RamadanPalette.ForestDeep),
                ),
            )
            .statusBarsPadding()
            .padding(bottom = 20.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = RamadanPalette.Cream)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (onSettings != null) {
                        IconButton(onClick = onSettings) {
                            Icon(Icons.Default.Settings, contentDescription = stringResource(Res.string.ramadan_settings_title), tint = RamadanPalette.Gold)
                        }
                    }
                    if (trailingPill != null) {
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        ) {
                            Text(
                                trailingPill,
                                Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                color = RamadanPalette.Cream,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(title, color = RamadanPalette.Cream, fontWeight = FontWeight.Bold, fontSize = 22.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, color = RamadanPalette.Cream.copy(alpha = 0.82f), fontSize = 13.sp, textAlign = TextAlign.Center)
                if (heroExtra != null) {
                    Spacer(Modifier.height(12.dp))
                    heroExtra()
                }
            }
        }
    }
}

@Composable
internal fun RamadanSectionCard(
    title: String,
    badge: String? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = RamadanPalette.Card,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, RamadanPalette.Stroke),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RamadanPalette.Forest)
                if (badge != null) {
                    Surface(color = RamadanPalette.TealMuted, shape = RoundedCornerShape(12.dp)) {
                        Text(badge, Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 11.sp, color = RamadanPalette.Teal, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
internal fun RamadanPrayerTile(
    label: String,
    done: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        onClick = onClick,
        modifier = Modifier.size(width = 62.dp, height = 78.dp),
        shape = shape,
        color = if (done) RamadanPalette.TealMuted else RamadanPalette.Cream,
        border = BorderStroke(1.dp, if (done) RamadanPalette.Teal else RamadanPalette.Stroke),
    ) {
        Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (done) {
                Box(
                    Modifier.size(22.dp).background(RamadanPalette.Teal, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Check, null, tint = RamadanPalette.Cream, modifier = Modifier.size(14.dp))
                }
            } else {
                Icon(Icons.Outlined.Circle, null, tint = RamadanPalette.Muted, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(label, fontSize = 12.sp, textAlign = TextAlign.Center, color = RamadanPalette.Forest, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
internal fun RamadanRtlProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val fraction = progress.coerceIn(0f, 1f)
  Box(
        modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(RamadanPalette.TealMuted),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction)
                .height(12.dp)
                .align(Alignment.CenterEnd)
                .background(RamadanPalette.Teal, RoundedCornerShape(8.dp)),
        )
    }
}

internal fun ramadanDebugLabel(entry: RamadanDebugOverride): String = when (entry) {
    RamadanDebugOverride.None -> "بدون"
    RamadanDebugOverride.ForceHidden -> "إخفاء القسم"
    RamadanDebugOverride.ForceRamadanDay1 -> "اليوم ١"
    RamadanDebugOverride.ForceRamadanDay12 -> "اليوم ١٢"
    RamadanDebugOverride.ForceRamadanDay21 -> "اليوم ٢١"
    RamadanDebugOverride.ForceRamadanDay29 -> "آخر يومين"
    RamadanDebugOverride.ForceRamadanMid -> "منتصف رمضان"
    RamadanDebugOverride.ForceEid -> "العيد"
    RamadanDebugOverride.ForceTeaser -> "تيزر رمضان"
}

internal fun formatRamadanHeroGregorianHijri(today: LocalDate, hijri: HijriParts): String {
    val weekday = weekdayArabic(today.dayOfWeek)
    val month = hijriMonthArabic(hijri.month)
    return "$weekday ${formatRamadanNumber(hijri.day)} $month ${formatRamadanNumber(hijri.year)}"
}

private fun weekdayArabic(day: DayOfWeek): String = when (day) {
    DayOfWeek.MONDAY -> "الإثنين"
    DayOfWeek.TUESDAY -> "الثلاثاء"
    DayOfWeek.WEDNESDAY -> "الأربعاء"
    DayOfWeek.THURSDAY -> "الخميس"
    DayOfWeek.FRIDAY -> "الجمعة"
    DayOfWeek.SATURDAY -> "السبت"
    DayOfWeek.SUNDAY -> "الأحد"
    else -> "الأحد"
}

private fun hijriMonthArabic(month: Int): String = when (month) {
    9 -> "رمضان"
    8 -> "شعبان"
    10 -> "شوال"
    else -> "رمضان"
}

internal fun formatRamadanPercentInRing(score: Int): String =
    "${formatRamadanNumber(ramadanScorePercent(score))}٪"

@Composable
internal fun RamadanPrayerTimesTodayCard(
    cityName: String,
    times: RamadanDailyPrayerTimes,
    suhoorLeadMinutes: Int,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = RamadanPalette.Card),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, RamadanPalette.Stroke),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                stringResource(Res.string.ramadan_reminders_prayer_card, cityName),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = RamadanPalette.Forest,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
            )
            Text(
                stringResource(Res.string.ramadan_settings_calculation),
                fontSize = 11.sp,
                color = RamadanPalette.Muted,
            )
            val suhoorTime = times.suhoor(suhoorLeadMinutes)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RamadanPrayerTimeCell(
                    label = stringResource(Res.string.ramadan_label_suhoor),
                    time = formatPrayerClock(suhoorTime),
                    highlightGold = true,
                    modifier = Modifier.weight(1f),
                )
                RamadanPrayerTimeCell(
                    label = stringResource(Res.string.ramadan_prayer_fajr),
                    time = formatPrayerClock(times.fajr),
                    modifier = Modifier.weight(1f),
                )
                RamadanPrayerTimeCell(
                    label = stringResource(Res.string.ramadan_prayer_sunrise),
                    time = formatPrayerClock(times.sunrise),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RamadanPrayerTimeCell(
                    label = stringResource(Res.string.ramadan_prayer_dhuhr),
                    time = formatPrayerClock(times.dhuhr),
                    modifier = Modifier.weight(1f),
                )
                RamadanPrayerTimeCell(
                    label = stringResource(Res.string.ramadan_prayer_asr),
                    time = formatPrayerClock(times.asr),
                    modifier = Modifier.weight(1f),
                )
                RamadanPrayerTimeCell(
                    label = stringResource(Res.string.ramadan_label_iftar),
                    time = formatPrayerClock(times.maghrib),
                    highlightGold = true,
                    modifier = Modifier.weight(1f),
                )
            }
            RamadanPrayerTimeCell(
                label = stringResource(Res.string.ramadan_prayer_isha),
                time = formatPrayerClock(times.isha),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RamadanPrayerTimeCell(
    label: String,
    time: String,
    modifier: Modifier = Modifier,
    highlightGold: Boolean = false,
) {
    val border = if (highlightGold) RamadanPalette.Gold else RamadanPalette.Stroke
    val bg = if (highlightGold) RamadanPalette.Gold.copy(alpha = 0.14f) else RamadanPalette.Cream
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, fontSize = 11.sp, color = RamadanPalette.Forest, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            Text(
                easternizeWesternDigitsIn(time),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (highlightGold) RamadanPalette.GoldDark else RamadanPalette.Forest,
            )
        }
    }
}

@Composable
internal fun RamadanLastTenHeroBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = RamadanPalette.Gold,
        shape = RoundedCornerShape(12.dp),
    ) {
        Text(
            stringResource(Res.string.ramadan_last_ten_badge),
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = RamadanPalette.ForestDeep,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun RamadanAdhkarChallengeChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = RamadanPalette.Cream,
        border = BorderStroke(1.dp, RamadanPalette.Teal.copy(alpha = 0.35f)),
    ) {
        Text(
            easternizeWesternDigitsIn(label),
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = RamadanPalette.Forest,
            textAlign = TextAlign.Start,
        )
    }
}

@Composable
internal fun RamadanHeroStatChip(
    label: String,
    value: String,
    highlightGold: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.12f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = RamadanPalette.Cream.copy(alpha = 0.85f), fontSize = 10.sp, textAlign = TextAlign.Center)
            Text(
                value,
                color = if (highlightGold) RamadanPalette.Gold else RamadanPalette.Cream,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            )
        }
    }
}
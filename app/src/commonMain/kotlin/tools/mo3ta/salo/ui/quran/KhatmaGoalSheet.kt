package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.backup_restore_cancel
import tools.mo3ta.salo.generated.resources.khatma_goal_clear
import tools.mo3ta.salo.generated.resources.khatma_goal_custom_days
import tools.mo3ta.salo.generated.resources.khatma_goal_preset_days
import tools.mo3ta.salo.generated.resources.khatma_goal_save
import tools.mo3ta.salo.generated.resources.khatma_goal_sheet_title
import tools.mo3ta.salo.generated.resources.khatma_reminder_time
import tools.mo3ta.salo.generated.resources.khatma_wird_reminder
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KhatmaGoalSheet(
    visible: Boolean,
    phase2: KhatmaPhase2Ui,
    today: LocalDate,
    onDismiss: () -> Unit,
    onSave: (goalDate: LocalDate?, reminderEnabled: Boolean, hour: Int, minute: Int, abandonmentReminderEnabled: Boolean) -> Unit,
) {
    if (!visible) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = QuranColors.Cream,
    ) {
        KhatmaGoalSheetContent(
            phase2 = phase2,
            today = today,
            onDismiss = onDismiss,
            onSave = onSave,
            modifier = Modifier.navigationBarsPadding(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KhatmaGoalSheetContent(
    phase2: KhatmaPhase2Ui,
    today: LocalDate,
    onDismiss: () -> Unit = {},
    onSave: (goalDate: LocalDate?, reminderEnabled: Boolean, hour: Int, minute: Int, abandonmentReminderEnabled: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var reminderOn by remember(phase2.reminderEnabled) { mutableStateOf(phase2.reminderEnabled) }
    var abandonmentOn by remember(phase2.abandonmentReminderEnabled) {
        mutableStateOf(phase2.abandonmentReminderEnabled)
    }
    var hour by remember(phase2.reminderHour) { mutableIntStateOf(phase2.reminderHour) }
    var minute by remember(phase2.reminderMinute) { mutableIntStateOf(phase2.reminderMinute) }
    var customDays by remember { mutableStateOf("") }
    var pickedGoal by remember(phase2.goalDate) { mutableStateOf(phase2.goalDate) }

    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(Res.string.khatma_goal_sheet_title),
            color = QuranColors.Ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(30, 60, 90).forEach { days ->
                GoalPresetChip(
                    label = stringResource(Res.string.khatma_goal_preset_days, days),
                    selected = pickedGoal == today.plusDays(days),
                    onClick = { pickedGoal = today.plusDays(days) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        OutlinedTextField(
            value = customDays,
            onValueChange = { customDays = it.filter { ch -> ch.isDigit() }.take(3) },
            label = { Text(stringResource(Res.string.khatma_goal_custom_days)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.khatma_wird_reminder),
                color = QuranColors.Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Switch(
                checked = reminderOn,
                onCheckedChange = { reminderOn = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = QuranColors.Teal,
                    checkedBorderColor = QuranColors.Teal,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = QuranColors.Track,
                    uncheckedBorderColor = QuranColors.Stroke,
                ),
            )
        }
        if (reminderOn) {
            KhatmaReminderTimePickerRow(
                hour = hour,
                minute = minute,
                onTimePicked = { h, m ->
                    hour = h
                    minute = m
                },
            )
        }
        KhatmaAbandonmentReminderRow(
            checked = abandonmentOn,
            onCheckedChange = { abandonmentOn = it },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (pickedGoal != null) {
                KhatmaSheetButton(
                    label = stringResource(Res.string.khatma_goal_clear),
                    filled = false,
                    onClick = {
                        onSave(null, reminderOn, hour, minute, abandonmentOn)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            KhatmaSheetButton(
                label = stringResource(Res.string.khatma_goal_save),
                filled = true,
                onClick = {
                    val days = customDays.toIntOrNull()
                    val goal = if (days != null && days > 0) today.plusDays(days) else pickedGoal
                    onSave(goal, reminderOn, hour, minute, abandonmentOn)
                    onDismiss()
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KhatmaReminderTimePickerRow(
    hour: Int,
    minute: Int,
    onTimePicked: (Int, Int) -> Unit,
) {
    var showPicker by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(Res.string.khatma_reminder_time),
            color = QuranColors.Muted,
            fontSize = 12.sp,
        )
        Surface(
            onClick = { showPicker = true },
            shape = RoundedCornerShape(12.dp),
            color = QuranColors.Card,
            border = BorderStroke(1.dp, QuranColors.Stroke),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = formatKhatmaReminderTime(hour, minute),
                color = QuranColors.Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }
    }
    if (showPicker) {
        val state = rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onTimePicked(state.hour, state.minute)
                        showPicker = false
                    },
                ) {
                    Text(stringResource(Res.string.khatma_goal_save), color = QuranColors.Teal)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(stringResource(Res.string.backup_restore_cancel), color = QuranColors.Muted)
                }
            },
            containerColor = QuranColors.Cream,
            text = { TimePicker(state = state) },
        )
    }
}

@Composable
private fun GoalPresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) QuranColors.GoldDeep else QuranColors.Cream,
        border = BorderStroke(1.dp, QuranColors.Gold),
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else QuranColors.Ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 4.dp),
        )
    }
}

@Composable
internal fun KhatmaSheetButton(
    label: String,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (filled) QuranColors.GoldDeep else QuranColors.Cream,
        border = BorderStroke(1.dp, QuranColors.Gold),
    ) {
        Text(
            text = label,
            color = if (filled) Color.White else QuranColors.Ink,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        )
    }
}

private fun LocalDate.plusDays(days: Int): LocalDate =
    LocalDate.fromEpochDays(toEpochDays() + days)
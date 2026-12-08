package tools.mo3ta.salo.ui.quran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import tools.mo3ta.salo.domain.dailyWirdTarget
import tools.mo3ta.salo.domain.daysUntilGoalInclusive
import tools.mo3ta.salo.domain.goalDateForDailyWird
import tools.mo3ta.salo.domain.isLongerThanRecommendedKhatmaPlan
import tools.mo3ta.salo.domain.khatmaPlanFromInclusiveDays
import tools.mo3ta.salo.domain.matchingDurationPreset
import tools.mo3ta.salo.domain.remainingPagesAtDayStart
import tools.mo3ta.salo.domain.validWirdPagesPerDay
import tools.mo3ta.salo.generated.resources.Res
import tools.mo3ta.salo.generated.resources.khatma_goal_save
import tools.mo3ta.salo.generated.resources.khatma_goal_summary
import tools.mo3ta.salo.generated.resources.khatma_wird_edit_days_label
import tools.mo3ta.salo.generated.resources.khatma_wird_edit_pages_error
import tools.mo3ta.salo.generated.resources.khatma_wird_edit_pages_label
import tools.mo3ta.salo.generated.resources.khatma_wird_edit_title
import tools.mo3ta.salo.generated.resources.khatma_wird_reminder
import tools.mo3ta.salo.presentation.KhatmaPhase2Ui
import tools.mo3ta.salo.ui.toArabicIndicDigits
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KhatmaWirdEditSheet(
    visible: Boolean,
    phase2: KhatmaPhase2Ui,
    readCount: Int,
    newUniquePagesToday: Int,
    today: LocalDate,
    onDismiss: () -> Unit,
    onSave: (goalDate: LocalDate, reminderEnabled: Boolean, hour: Int, minute: Int, abandonmentReminderEnabled: Boolean) -> Unit,
) {
    if (!visible) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = QuranColors.Cream,
    ) {
        KhatmaWirdEditSheetContent(
            phase2 = phase2,
            readCount = readCount,
            newUniquePagesToday = newUniquePagesToday,
            today = today,
            onDismiss = onDismiss,
            onSave = onSave,
            modifier = Modifier.navigationBarsPadding(),
        )
    }
}

@Composable
internal fun KhatmaWirdEditSheetContent(
    phase2: KhatmaPhase2Ui,
    readCount: Int,
    newUniquePagesToday: Int,
    today: LocalDate,
    onDismiss: () -> Unit = {},
    onSave: (goalDate: LocalDate, reminderEnabled: Boolean, hour: Int, minute: Int, abandonmentReminderEnabled: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val remainingAtStart = remember(readCount, newUniquePagesToday) {
        remainingPagesAtDayStart(readCount, newUniquePagesToday)
    }
    var pagesInput by remember(phase2.dailyWirdTarget) {
        mutableStateOf(phase2.dailyWirdTarget.takeIf { it > 0 }?.toString().orEmpty())
    }
    var daysInput by remember(phase2.goalDate) {
        mutableStateOf(
            phase2.goalDate?.let { daysUntilGoalInclusive(today, it).toString() }.orEmpty(),
        )
    }
    var goalDate by remember(phase2.goalDate) { mutableStateOf(phase2.goalDate) }
    var pagesError by remember { mutableStateOf(false) }
    var reminderOn by remember(phase2.reminderEnabled) { mutableStateOf(phase2.reminderEnabled) }
    var abandonmentOn by remember(phase2.abandonmentReminderEnabled) {
        mutableStateOf(phase2.abandonmentReminderEnabled)
    }
    var hour by remember(phase2.reminderHour) { mutableIntStateOf(phase2.reminderHour) }
    var minute by remember(phase2.reminderMinute) { mutableIntStateOf(phase2.reminderMinute) }

    fun syncGoalFromPages(pages: Int) {
        val valid = validWirdPagesPerDay(pages, remainingAtStart)
        pagesError = valid == null
        if (valid == null) return
        val goal = goalDateForDailyWird(readCount, newUniquePagesToday, today, valid) ?: return
        goalDate = goal
        daysInput = daysUntilGoalInclusive(today, goal).toString()
        pagesInput = valid.toString()
    }

    fun syncPagesFromGoal(goal: LocalDate) {
        goalDate = goal
        daysInput = daysUntilGoalInclusive(today, goal).toString()
        val target = dailyWirdTarget(readCount, newUniquePagesToday, today, goal)
        pagesInput = if (target > 0) target.toString() else ""
        pagesError = target < 1
    }

    fun applyPresetDays(days: Int) {
        val plan = khatmaPlanFromInclusiveDays(today, days, remainingAtStart) ?: return
        syncPagesFromGoal(plan.goalDate)
        pagesInput = plan.pagesPerDay.toString()
        pagesError = false
    }

    val selectedPreset = matchingDurationPreset(today, goalDate)
    val inclusiveDays = goalDate?.let { daysUntilGoalInclusive(today, it) }

    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(Res.string.khatma_wird_edit_title),
            color = QuranColors.Ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
        KhatmaDurationPresetRow(
            selectedPresetDays = selectedPreset,
            onPresetSelected = ::applyPresetDays,
        )
        KhatmaHadithGuidanceCard()
        if (inclusiveDays != null && isLongerThanRecommendedKhatmaPlan(inclusiveDays)) {
            KhatmaLongPlanHint()
        }
        OutlinedTextField(
            value = pagesInput.toKhatmaNumericDisplay(),
            onValueChange = { raw ->
                pagesInput = raw.filterKhatmaNumericInput()
                val parsed = pagesInput.toIntOrNull() ?: run {
                    pagesError = pagesInput.isNotEmpty()
                    return@OutlinedTextField
                }
                syncGoalFromPages(parsed)
            },
            label = { Text(stringResource(Res.string.khatma_wird_edit_pages_label)) },
            isError = pagesError,
            supportingText = {
                if (pagesError) {
                    Text(
                        stringResource(
                            Res.string.khatma_wird_edit_pages_error,
                            remainingAtStart.toArabicIndicDigits(),
                        ),
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = daysInput.toKhatmaNumericDisplay(),
            onValueChange = { raw ->
                daysInput = raw.filterKhatmaNumericInput()
                val days = daysInput.toIntOrNull() ?: return@OutlinedTextField
                if (days < 1) {
                    pagesError = true
                    return@OutlinedTextField
                }
                val goal = today.plusDays(days - 1)
                if (goal < today) {
                    pagesError = true
                    return@OutlinedTextField
                }
                syncPagesFromGoal(goal)
            },
            label = { Text(stringResource(Res.string.khatma_wird_edit_days_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        goalDate?.let { goal ->
            Text(
                text = stringResource(Res.string.khatma_goal_summary, goal.toKhatmaGoalDateLabel()),
                color = QuranColors.Muted,
                fontSize = 13.sp,
            )
        }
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
        KhatmaSheetButton(
            label = stringResource(Res.string.khatma_goal_save),
            filled = true,
            onClick = {
                val goal = goalDate
                val pages = pagesInput.toIntOrNull()
                if (goal == null || goal < today || pages == null || validWirdPagesPerDay(pages, remainingAtStart) == null) {
                    pagesError = true
                    return@KhatmaSheetButton
                }
                onSave(goal, reminderOn, hour, minute, abandonmentOn)
                onDismiss()
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun LocalDate.plusDays(days: Int): LocalDate =
    LocalDate.fromEpochDays(toEpochDays() + days)
package com.pixel.callreminderprototype.feature.reminders

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.CalendarPickerDialog
import com.pixel.callreminderprototype.core.designsystem.components.SwipeDeleteButton
import com.pixel.callreminderprototype.core.designsystem.components.SwipeRightButton
import com.pixel.callreminderprototype.core.designsystem.components.TimePickerWheelDialog
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.domain.model.RepeatMode
import java.util.Calendar

@Composable
fun ReminderEditorScreen(
    reminderId: String?,
    onBack: () -> Unit,
    viewModel: RemindersViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val errorMsg by viewModel.editorError.collectAsStateWithLifecycle()
    val existing = remember(reminderId, uiState.allReminders) {
        reminderId?.let { id -> uiState.allReminders.firstOrNull { it.id == id } }
    }

    val defaultCal = remember {
        Calendar.getInstance().apply { add(Calendar.MINUTE, 5) }
    }

    var title by remember(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    var description by remember(existing?.id) { mutableStateOf(existing?.description.orEmpty()) }
    var year by remember(existing?.id) {
        val c = Calendar.getInstance().apply {
            timeInMillis = existing?.timeMillis ?: defaultCal.timeInMillis
        }
        mutableIntStateOf(c.get(Calendar.YEAR))
    }
    var monthZero by remember(existing?.id) {
        val c = Calendar.getInstance().apply {
            timeInMillis = existing?.timeMillis ?: defaultCal.timeInMillis
        }
        mutableIntStateOf(c.get(Calendar.MONTH))
    }
    var dayOfMonth by remember(existing?.id) {
        val c = Calendar.getInstance().apply {
            timeInMillis = existing?.timeMillis ?: defaultCal.timeInMillis
        }
        mutableIntStateOf(c.get(Calendar.DAY_OF_MONTH))
    }
    var hour24 by remember(existing?.id) {
        val c = Calendar.getInstance().apply {
            timeInMillis = existing?.timeMillis ?: defaultCal.timeInMillis
        }
        mutableIntStateOf(c.get(Calendar.HOUR_OF_DAY))
    }
    var minute by remember(existing?.id) {
        val c = Calendar.getInstance().apply {
            timeInMillis = existing?.timeMillis ?: defaultCal.timeInMillis
        }
        mutableIntStateOf(c.get(Calendar.MINUTE))
    }
    var repeatMode by remember(existing?.id) {
        mutableStateOf(existing?.repeat ?: RepeatMode.NONE)
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.clearEditorError()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RemindoColors.SageMist)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RemindoColors.InkBlack)
            }
            Text(
                text = if (existing == null) "New Reminder Call" else "Edit Reminder Call",
                color = RemindoColors.InkBlack,
                style = MaterialTheme.typography.headlineMedium
            )
        }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = RemindoColors.SageAccent,
            unfocusedBorderColor = RemindoColors.SageBorder,
            focusedContainerColor = RemindoColors.SageSurface,
            unfocusedContainerColor = RemindoColors.SageSurface,
            focusedTextColor = RemindoColors.InkBlack,
            unfocusedTextColor = RemindoColors.InkBlack
        )

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                viewModel.clearEditorError()
            },
            label = { Text("Reminder Title (min 4 letters)") },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = {
                description = it
                viewModel.clearEditorError()
            },
            label = { Text("What should ReminDO say? (min 9 letters)") },
            minLines = 3,
            maxLines = 5,
            colors = fieldColors,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(RemindoColors.SageSurface)
                    .border(1.dp, RemindoColors.SageBorder, RoundedCornerShape(18.dp))
                    .clickable { showDatePicker = true }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = RemindoColors.SageAccent)
                Text(
                    text = DateTimeUtils.formatEditorDate(year, monthZero, dayOfMonth),
                    color = RemindoColors.InkBlack,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(
                modifier = Modifier
                    .weight(0.85f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(RemindoColors.SageSurface)
                    .border(1.dp, RemindoColors.SageBorder, RoundedCornerShape(18.dp))
                    .clickable { showTimePicker = true }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.AccessTime, contentDescription = null, tint = RemindoColors.SageAccent)
                Text(
                    text = DateTimeUtils.formatTime12(hour24, minute),
                    color = RemindoColors.InkBlack,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Text("Repeat", color = RemindoColors.InkBlack, style = MaterialTheme.typography.titleMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RepeatMode.entries.forEach { mode ->
                FilterChip(
                    selected = repeatMode == mode,
                    onClick = { repeatMode = mode },
                    label = { Text(mode.storageValue) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RemindoColors.EspressoDark,
                        selectedLabelColor = Color.White,
                        containerColor = RemindoColors.SageSurface,
                        labelColor = RemindoColors.InkBlack
                    )
                )
            }
        }

        if (errorMsg != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RemindoColors.ErrorRed.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMsg.orEmpty(),
                    color = RemindoColors.ErrorRed,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        SwipeRightButton(
            label = if (existing == null) "Swipe right to schedule call" else "Swipe right to update call",
            onCompleted = {
                viewModel.saveReminder(
                    existingId = existing?.id,
                    title = title,
                    description = description,
                    year = year,
                    monthZeroBased = monthZero,
                    dayOfMonth = dayOfMonth,
                    hour24 = hour24,
                    minute = minute,
                    repeatMode = repeatMode,
                    onSaved = onBack
                )
            }
        )

        if (existing != null) {
            SwipeDeleteButton(
                onDelete = {
                    viewModel.deleteReminder(existing.id, onDeleted = onBack)
                }
            )
        }
    }

    if (showDatePicker) {
        CalendarPickerDialog(
            initialYear = year,
            initialMonthZeroBased = monthZero,
            initialDayOfMonth = dayOfMonth,
            minDateStartMillis = DateTimeUtils.startOfDayMillis(),
            onDismiss = { showDatePicker = false },
            onConfirm = { y, m, d ->
                year = y
                monthZero = m
                dayOfMonth = d
                showDatePicker = false
            }
        )
    }

    if (showTimePicker) {
        TimePickerWheelDialog(
            initialHour24 = hour24,
            initialMinute = minute,
            selectedYear = year,
            selectedMonthZeroBased = monthZero,
            selectedDayOfMonth = dayOfMonth,
            onWheelTick = viewModel::playWheelTick,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                hour24 = h
                minute = m
                showTimePicker = false
            }
        )
    }
}

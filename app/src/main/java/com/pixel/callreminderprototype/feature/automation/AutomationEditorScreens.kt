package com.pixel.callreminderprototype.feature.automation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.pixel.callreminderprototype.core.designsystem.components.SwipeDeleteButton
import com.pixel.callreminderprototype.core.designsystem.components.SwipeRightButton
import com.pixel.callreminderprototype.core.designsystem.components.TimePickerWheelDialog
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.core.designsystem.components.WaterQuantityPickerDialog
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.usecase.OccurrenceCalculator
import com.pixel.callreminderprototype.domain.usecase.RemindoValidation
import java.util.Calendar

@Composable
fun AutomationEditorScreen(
    category: AutomationCategory,
    onBack: () -> Unit,
    onAddItem: () -> Unit,
    onEditItem: (String) -> Unit,
    viewModel: AutomationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filtered = remember(uiState.allItems, category) {
        uiState.allItems.filter { it.type == AutomationType.REMINDER && it.category == category }
    }
    val screenTitle = when (category) {
        AutomationCategory.TABLETS -> "Tablets & Medicine"
        AutomationCategory.AUTO -> "Automatic Reminders"
        AutomationCategory.HYDRATION -> "Hydration Breaks"
    }

    UniverseDustBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Text(screenTitle, color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    }
                    Button(
                        onClick = onAddItem,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.ActionOrange)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("Add")
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(20.dp), color = RemindoColors.DarkSurface, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No $screenTitle schedules yet. Tap Add to create one.",
                            color = RemindoColors.DarkTextMuted,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(RemindoColors.DarkSurface)
                            .border(1.dp, RemindoColors.DarkBorder, RoundedCornerShape(20.dp))
                            .clickable { onEditItem(item.id) }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(item.title, color = Color.White, style = MaterialTheme.typography.titleMedium)
                            val detail = buildString {
                                append(DateTimeUtils.formatTime12(item.hour, item.minute))
                                append(" • ")
                                append(OccurrenceCalculator.formatAutomationDaysLabel(item.days))
                                if (item.mealTiming.isNotBlank()) {
                                    append(" • ")
                                    append(item.mealTiming)
                                }
                            }
                            Text(detail, color = RemindoColors.CalendarTeal, style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = item.enabled,
                            onCheckedChange = { viewModel.toggleEnabled(item) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutomationItemEditorScreen(
    category: AutomationCategory,
    itemId: String?,
    onBack: () -> Unit,
    viewModel: AutomationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val errorMsg by viewModel.editorError.collectAsStateWithLifecycle()
    val existing = remember(itemId, uiState.allItems) {
        itemId?.let { id -> uiState.allItems.firstOrNull { it.id == id } }
    }

    val defaultTime = remember { Calendar.getInstance().apply { add(Calendar.MINUTE, 5) } }

    var title by remember(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    var note by remember(existing?.id) {
        mutableStateOf(
            when {
                existing != null -> existing.subtitle.ifBlank { existing.title }
                category == AutomationCategory.HYDRATION -> "250 mL"
                else -> ""
            }
        )
    }
    var hour24 by remember(existing?.id) {
        mutableIntStateOf(existing?.hour ?: defaultTime.get(Calendar.HOUR_OF_DAY))
    }
    var minute by remember(existing?.id) {
        mutableIntStateOf(existing?.minute ?: defaultTime.get(Calendar.MINUTE))
    }
    var days by remember(existing?.id) {
        mutableStateOf(existing?.days ?: emptyList())
    }
    var mealTiming by remember(existing?.id) {
        mutableStateOf(existing?.mealTiming.orEmpty())
    }

    var showTimePicker by remember { mutableStateOf(false) }
    var showWaterPicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.clearEditorError()
    }

    val mealOptions = remember(hour24, category) {
        if (category == AutomationCategory.TABLETS) RemindoValidation.getTabletMealOptions(hour24) else emptyList()
    }
    LaunchedEffect(mealOptions) {
        if (mealOptions.isNotEmpty() && mealTiming !in mealOptions) {
            mealTiming = mealOptions.first()
        } else if (mealOptions.isEmpty()) {
            mealTiming = ""
        }
    }

    val header = when (category) {
        AutomationCategory.TABLETS -> if (existing == null) "Add Tablet Schedule" else "Edit Tablet Schedule"
        AutomationCategory.AUTO -> if (existing == null) "Add Automatic Reminder" else "Edit Automatic Reminder"
        AutomationCategory.HYDRATION -> if (existing == null) "Add Hydration Alert" else "Edit Hydration Alert"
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
            Text(header, color = RemindoColors.InkBlack, style = MaterialTheme.typography.headlineMedium)
        }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = RemindoColors.SageAccent,
            unfocusedBorderColor = RemindoColors.SageBorder,
            focusedContainerColor = RemindoColors.SageSurface,
            unfocusedContainerColor = RemindoColors.SageSurface,
            focusedTextColor = RemindoColors.InkBlack,
            unfocusedTextColor = RemindoColors.InkBlack
        )

        if (category == AutomationCategory.HYDRATION) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(RemindoColors.SageSurface)
                    .border(1.dp, RemindoColors.SageBorder, RoundedCornerShape(18.dp))
                    .clickable { showWaterPicker = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = RemindoColors.BlueAccent)
                Column {
                    Text("Water Quantity", color = RemindoColors.BrownSubtle, style = MaterialTheme.typography.labelMedium)
                    Text(note.ifBlank { "250 mL" }, color = RemindoColors.InkBlack, style = MaterialTheme.typography.titleMedium)
                }
            }
        } else {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    viewModel.clearEditorError()
                },
                label = {
                    Text(if (category == AutomationCategory.TABLETS) "Tablet / Medicine Name" else "Reminder Title (min 4 letters)")
                },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = {
                    note = it
                    viewModel.clearEditorError()
                },
                label = {
                    Text(if (category == AutomationCategory.TABLETS) "Dosage / Note (optional)" else "Spoken Reminder Message (min 9 letters)")
                },
                minLines = 2,
                colors = fieldColors,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(RemindoColors.SageSurface)
                .border(1.dp, RemindoColors.SageBorder, RoundedCornerShape(18.dp))
                .clickable { showTimePicker = true }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.AccessTime, contentDescription = null, tint = RemindoColors.SageAccent)
            Text(
                text = "Call Time: ${DateTimeUtils.formatTime12(hour24, minute)}",
                color = RemindoColors.InkBlack,
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (mealOptions.isNotEmpty()) {
            Text("Meal Timing", color = RemindoColors.InkBlack, style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                mealOptions.forEach { opt ->
                    FilterChip(
                        selected = mealTiming == opt,
                        onClick = { mealTiming = opt },
                        label = { Text(opt) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RemindoColors.EspressoDark,
                            selectedLabelColor = Color.White,
                            containerColor = RemindoColors.SageSurface,
                            labelColor = RemindoColors.InkBlack
                        )
                    )
                }
            }
        }

        Text(
            text = "Repeat Days (${OccurrenceCalculator.formatAutomationDaysLabel(days)})",
            color = RemindoColors.InkBlack,
            style = MaterialTheme.typography.titleMedium
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val dayPairs = listOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 0 to "Sun")
            dayPairs.forEach { (dayIdx, label) ->
                val isSelected = days.isEmpty() || dayIdx in days
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        days = if (days.isEmpty()) {
                            dayPairs.map { it.first }.filter { it != dayIdx }
                        } else if (dayIdx in days) {
                            days.filter { it != dayIdx }
                        } else {
                            (days + dayIdx).distinct()
                        }
                    },
                    label = { Text(label) },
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
                Text(errorMsg.orEmpty(), color = RemindoColors.ErrorRed, modifier = Modifier.padding(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        SwipeRightButton(
            label = if (existing == null) "Swipe right to save automation" else "Swipe right to update automation",
            onCompleted = {
                viewModel.saveAutomationItem(
                    existingId = existing?.id,
                    category = category,
                    title = title,
                    noteOrQuantity = note,
                    hour24 = hour24,
                    minute = minute,
                    days = days,
                    mealTiming = mealTiming,
                    onSaved = onBack
                )
            }
        )

        if (existing != null) {
            SwipeDeleteButton(
                onDelete = {
                    viewModel.deleteAutomation(existing.id, onDeleted = onBack)
                }
            )
        }
    }

    if (showTimePicker) {
        TimePickerWheelDialog(
            initialHour24 = hour24,
            initialMinute = minute,
            onWheelTick = viewModel::playWheelTick,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                hour24 = h
                minute = m
                showTimePicker = false
            }
        )
    }

    if (showWaterPicker) {
        WaterQuantityPickerDialog(
            initialLabel = note.ifBlank { "250 mL" },
            onWheelTick = viewModel::playWheelTick,
            onDismiss = { showWaterPicker = false },
            onConfirm = { selected ->
                note = selected
                showWaterPicker = false
            }
        )
    }
}

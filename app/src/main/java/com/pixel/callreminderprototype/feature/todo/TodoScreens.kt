package com.pixel.callreminderprototype.feature.todo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.CalendarPickerDialog
import com.pixel.callreminderprototype.core.designsystem.components.SwipeRightButton
import com.pixel.callreminderprototype.core.designsystem.components.TimePickerWheelDialog
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import java.util.Calendar

@Composable
fun TodoListScreen(
    onAddTodo: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenProgress: () -> Unit,
    viewModel: TodoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val quoteIdx by viewModel.quoteIndex.collectAsStateWithLifecycle()
    val quote = viewModel.currentQuote(quoteIdx)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RemindoColors.PaperTan)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "To-Do",
                    color = RemindoColors.EspressoText,
                    style = MaterialTheme.typography.displaySmall
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = RemindoColors.EspressoDark
                ) {
                    Text(
                        text = "${uiState.pendingTodos.size} Pending",
                        color = RemindoColors.PaperTan,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(RemindoColors.QuoteCardTan)
                    .clickable { viewModel.nextQuote() }
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DAILY FOCUS",
                        color = RemindoColors.BrownSubtle,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Next quote",
                        tint = RemindoColors.BrownSubtle,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "\"${quote.text}\"",
                    color = RemindoColors.EspressoText,
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic)
                )
                Text(
                    text = "Inspired by ${quote.author}",
                    color = RemindoColors.BrownSubtle,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddTodo,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.ActionOrange),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" Add Task", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenCalendar,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = RemindoColors.EspressoDark, modifier = Modifier.size(17.dp))
                    Text(" Calendar", color = RemindoColors.EspressoDark, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenProgress,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.BarChart, contentDescription = null, tint = RemindoColors.EspressoDark, modifier = Modifier.size(17.dp))
                    Text(" Progress", color = RemindoColors.EspressoDark, maxLines = 1)
                }
            }
        }

        if (uiState.pendingTodos.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(RemindoColors.WarmCardTan)
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("All caught up", color = RemindoColors.EspressoText, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Add a task above. Swipe right on any task to mark Completed, or swipe left to mark Missed.",
                        color = RemindoColors.BrownSubtle,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(uiState.pendingTodos, key = { it.id }) { item ->
                TodoTaskCard(
                    item = item,
                    isFutureLocked = viewModel.isFutureTask(item),
                    onSwipeCompleted = { viewModel.markCompleted(item) },
                    onSwipeMissed = { viewModel.markMissed(item) },
                    onDelete = { viewModel.deleteTodo(item.id) }
                )
            }
        }
    }
}

@Composable
fun TodoEditorScreen(
    onBack: () -> Unit,
    viewModel: TodoViewModel = hiltViewModel()
) {
    val errorMsg by viewModel.editorError.collectAsStateWithLifecycle()
    val nowCal = remember { Calendar.getInstance() }

    var title by remember { mutableStateOf("") }
    var year by remember { mutableIntStateOf(nowCal.get(Calendar.YEAR)) }
    var monthZero by remember { mutableIntStateOf(nowCal.get(Calendar.MONTH)) }
    var dayOfMonth by remember { mutableIntStateOf(nowCal.get(Calendar.DAY_OF_MONTH)) }
    var hasTime by remember { mutableStateOf(false) }
    var hour24 by remember {
        val c = Calendar.getInstance().apply { add(Calendar.MINUTE, 10) }
        mutableIntStateOf(c.get(Calendar.HOUR_OF_DAY))
    }
    var minute by remember {
        val c = Calendar.getInstance().apply { add(Calendar.MINUTE, 10) }
        mutableIntStateOf(c.get(Calendar.MINUTE))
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
            Text("Add To-Do Task", color = RemindoColors.InkBlack, style = MaterialTheme.typography.headlineMedium)
        }

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                viewModel.clearEditorError()
            },
            label = { Text("Task Name") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RemindoColors.SageAccent,
                unfocusedBorderColor = RemindoColors.SageBorder,
                focusedContainerColor = RemindoColors.SageSurface,
                unfocusedContainerColor = RemindoColors.SageSurface,
                focusedTextColor = RemindoColors.InkBlack,
                unfocusedTextColor = RemindoColors.InkBlack
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(RemindoColors.SageSurface)
                .border(1.dp, RemindoColors.SageBorder, RoundedCornerShape(18.dp))
                .clickable { showDatePicker = true }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = RemindoColors.SageAccent)
            Column {
                Text("Date", color = RemindoColors.BrownSubtle, style = MaterialTheme.typography.labelMedium)
                Text(
                    text = DateTimeUtils.formatEditorDate(year, monthZero, dayOfMonth),
                    color = RemindoColors.InkBlack,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(RemindoColors.SageSurface)
                .border(1.dp, RemindoColors.SageBorder, RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Schedule Notification Time", color = RemindoColors.InkBlack, style = MaterialTheme.typography.titleMedium)
                Text("Optional alert at a specific minute", color = RemindoColors.BrownSubtle, style = MaterialTheme.typography.bodyMedium)
            }
            Switch(checked = hasTime, onCheckedChange = { hasTime = it })
        }

        if (hasTime) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(RemindoColors.SageSurface)
                    .border(1.dp, RemindoColors.SageBorder, RoundedCornerShape(18.dp))
                    .clickable { showTimePicker = true }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.AccessTime, contentDescription = null, tint = RemindoColors.SageAccent)
                Text(
                    text = "Alert Time: ${DateTimeUtils.formatTime12(hour24, minute)}",
                    color = RemindoColors.InkBlack,
                    style = MaterialTheme.typography.bodyLarge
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
            label = "Swipe right to save task",
            onCompleted = {
                viewModel.addTodo(
                    title = title,
                    year = year,
                    monthZeroBased = monthZero,
                    dayOfMonth = dayOfMonth,
                    hasTime = hasTime,
                    hour24 = hour24,
                    minute = minute,
                    onSaved = onBack
                )
            }
        )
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

@Composable
fun TodoProgressScreen(
    onBack: () -> Unit,
    viewModel: TodoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Completed (${uiState.completedTodos.size})",
        "Pending (${uiState.pendingTodos.size})",
        "Missed (${uiState.missedTodos.size})"
    )

    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Progress Tracker", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = RemindoColors.DarkSurface,
                contentColor = RemindoColors.CalendarTeal
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, maxLines = 1) }
                    )
                }
            }

            val itemsToShow = when (selectedTab) {
                0 -> uiState.completedTodos
                1 -> uiState.pendingTodos
                else -> uiState.missedTodos
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (itemsToShow.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = RemindoColors.DarkSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No tasks in this category.",
                                color = RemindoColors.DarkTextMuted,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(itemsToShow, key = { it.id }) { item ->
                        TodoTaskCard(
                            item = item,
                            isFutureLocked = viewModel.isFutureTask(item),
                            onSwipeCompleted = { viewModel.markCompleted(item) },
                            onSwipeMissed = { viewModel.markMissed(item) },
                            onDelete = { viewModel.deleteTodo(item.id) }
                        )
                    }
                }
            }
        }
    }
}

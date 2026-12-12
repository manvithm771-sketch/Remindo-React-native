package com.pixel.callreminderprototype.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.feature.reminders.HomeReminderCard
import com.pixel.callreminderprototype.feature.todo.TodoTaskCard
import com.pixel.callreminderprototype.feature.todo.TodoViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun RemindersCalendarScreen(
    onBack: () -> Unit,
    onOpenReminderDetail: (String) -> Unit,
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val now = remember { Calendar.getInstance() }
    var year by remember { mutableIntStateOf(now.get(Calendar.YEAR)) }
    var monthZero by remember { mutableIntStateOf(now.get(Calendar.MONTH)) }
    var day by remember { mutableIntStateOf(now.get(Calendar.DAY_OF_MONTH)) }

    val selectedKey = DateTimeUtils.dateKey(year, monthZero, day)
    val dayReminders = uiState.remindersByDateKey[selectedKey].orEmpty()

    UniverseDustBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text("Reminders Calendar", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                }
            }

            item {
                MetallicCalendarCard(
                    displayedYear = year,
                    displayedMonthZero = monthZero,
                    selectedYear = year,
                    selectedMonthZero = monthZero,
                    selectedDay = day,
                    countsByDateKey = uiState.remindersByDateKey.mapValues { it.value.size },
                    onPrevMonth = {
                        if (monthZero == 0) {
                            monthZero = 11
                            year--
                        } else monthZero--
                        day = 1
                    },
                    onNextMonth = {
                        if (monthZero == 11) {
                            monthZero = 0
                            year++
                        } else monthZero++
                        day = 1
                    },
                    onSelectDay = { day = it }
                )
            }

            item {
                Text(
                    text = "${DateTimeUtils.formatEditorDate(year, monthZero, day)} (${dayReminders.size})",
                    color = RemindoColors.PaperTan,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (dayReminders.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(20.dp), color = RemindoColors.DarkSurface, modifier = Modifier.fillMaxWidth()) {
                        Text("No reminder calls scheduled for this date.", color = RemindoColors.DarkTextMuted, modifier = Modifier.padding(18.dp))
                    }
                }
            } else {
                items(dayReminders, key = { it.id }) { reminder ->
                    HomeReminderCard(reminder = reminder, onClick = { onOpenReminderDetail(reminder.id) })
                }
            }
        }
    }
}

@Composable
fun TodoCalendarScreen(
    onBack: () -> Unit,
    calendarViewModel: CalendarViewModel = hiltViewModel(),
    todoViewModel: TodoViewModel = hiltViewModel()
) {
    val uiState by calendarViewModel.uiState.collectAsStateWithLifecycle()
    val now = remember { Calendar.getInstance() }
    var year by remember { mutableIntStateOf(now.get(Calendar.YEAR)) }
    var monthZero by remember { mutableIntStateOf(now.get(Calendar.MONTH)) }
    var day by remember { mutableIntStateOf(now.get(Calendar.DAY_OF_MONTH)) }

    val selectedKey = DateTimeUtils.dateKey(year, monthZero, day)
    val dayTodos = uiState.todosByDateKey[selectedKey].orEmpty()

    UniverseDustBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text("To-Do Calendar", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                }
            }

            item {
                MetallicCalendarCard(
                    displayedYear = year,
                    displayedMonthZero = monthZero,
                    selectedYear = year,
                    selectedMonthZero = monthZero,
                    selectedDay = day,
                    countsByDateKey = uiState.todosByDateKey.mapValues { it.value.size },
                    onPrevMonth = {
                        if (monthZero == 0) {
                            monthZero = 11
                            year--
                        } else monthZero--
                        day = 1
                    },
                    onNextMonth = {
                        if (monthZero == 11) {
                            monthZero = 0
                            year++
                        } else monthZero++
                        day = 1
                    },
                    onSelectDay = { day = it }
                )
            }

            item {
                Text(
                    text = "${DateTimeUtils.formatEditorDate(year, monthZero, day)} (${dayTodos.size})",
                    color = RemindoColors.PaperTan,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (dayTodos.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(20.dp), color = RemindoColors.DarkSurface, modifier = Modifier.fillMaxWidth()) {
                        Text("No tasks for this date.", color = RemindoColors.DarkTextMuted, modifier = Modifier.padding(18.dp))
                    }
                }
            } else {
                items(dayTodos, key = { it.id }) { todo ->
                    TodoTaskCard(
                        item = todo,
                        isFutureLocked = todoViewModel.isFutureTask(todo),
                        onSwipeCompleted = { todoViewModel.markCompleted(todo) },
                        onSwipeMissed = { todoViewModel.markMissed(todo) },
                        onDelete = { todoViewModel.deleteTodo(todo.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MetallicCalendarCard(
    displayedYear: Int,
    displayedMonthZero: Int,
    selectedYear: Int,
    selectedMonthZero: Int,
    selectedDay: Int,
    countsByDateKey: Map<String, Int>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDay: (Int) -> Unit
) {
    val cal = remember(displayedYear, displayedMonthZero) {
        Calendar.getInstance().apply {
            set(displayedYear, displayedMonthZero, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val monthTitle = remember(displayedYear, displayedMonthZero) {
        SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstOffset = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY

    val cells = buildList<Int?> {
        repeat(firstOffset) { add(null) }
        for (d in 1..daysInMonth) add(d)
        while (size % 7 != 0) add(null)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(RemindoColors.DarkSurface)
            .border(1.dp, RemindoColors.DarkBorder, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevMonth) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month", tint = Color.White)
            }
            Text(monthTitle, color = Color.White, style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = onNextMonth) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month", tint = Color.White)
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                Text(
                    text = it,
                    color = RemindoColors.DarkTextMuted,
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        cells.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                week.forEach { d ->
                    if (d == null) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val key = DateTimeUtils.dateKey(displayedYear, displayedMonthZero, d)
                        val count = countsByDateKey[key] ?: 0
                        val selected = displayedYear == selectedYear && displayedMonthZero == selectedMonthZero && d == selectedDay

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) RemindoColors.CalendarTeal else Color.Transparent)
                                .clickable { onSelectDay(d) }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = d.toString(),
                                color = if (selected) Color(0xFF0E1D1B) else Color.White,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp
                            )
                            if (count > 0) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) Color(0xFF0E1D1B) else RemindoColors.ActionOrange)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

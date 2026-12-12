package com.pixel.callreminderprototype.core.designsystem.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.domain.usecase.RemindoValidation
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun TimePickerWheelDialog(
    initialHour24: Int,
    initialMinute: Int,
    selectedYear: Int? = null,
    selectedMonthZeroBased: Int? = null,
    selectedDayOfMonth: Int? = null,
    onWheelTick: () -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (hour24: Int, minute: Int) -> Unit
) {
    val initIsPm = initialHour24 >= 12
    val initHour12 = when (val h = initialHour24 % 12) {
        0 -> 12
        else -> h
    }

    var selectedHour12 by remember { mutableIntStateOf(initHour12) }
    var selectedMinute by remember { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }
    var isPm by remember { mutableStateOf(initIsPm) }
    var validationWarning by remember { mutableStateOf<String?>(null) }

    fun toHour24(h12: Int, pm: Boolean): Int {
        return when {
            !pm && h12 == 12 -> 0
            pm && h12 == 12 -> 12
            pm -> h12 + 12
            else -> h12
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = RemindoColors.DarkSurface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Select Time",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WheelColumn(
                        items = (1..12).map { it.toString().padStart(2, '0') },
                        selectedIndex = selectedHour12 - 1,
                        onSelect = { idx ->
                            selectedHour12 = idx + 1
                            validationWarning = null
                            onWheelTick()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Text(":", color = RemindoColors.CalendarTeal, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    WheelColumn(
                        items = (0..59).map { it.toString().padStart(2, '0') },
                        selectedIndex = selectedMinute,
                        onSelect = { idx ->
                            selectedMinute = idx
                            validationWarning = null
                            onWheelTick()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    WheelColumn(
                        items = listOf("AM", "PM"),
                        selectedIndex = if (isPm) 1 else 0,
                        onSelect = { idx ->
                            isPm = idx == 1
                            validationWarning = null
                            onWheelTick()
                        },
                        modifier = Modifier.weight(0.9f)
                    )
                }

                if (validationWarning != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = validationWarning.orEmpty(),
                        color = RemindoColors.StatusMissed,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = RemindoColors.DarkTextMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val h24 = toHour24(selectedHour12, isPm)
                            if (selectedYear != null && selectedMonthZeroBased != null && selectedDayOfMonth != null) {
                                val chosen = Calendar.getInstance().apply {
                                    set(selectedYear, selectedMonthZeroBased, selectedDayOfMonth, h24, selectedMinute, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }.timeInMillis
                                if (chosen < RemindoValidation.nextMinuteMillis()) {
                                    validationWarning = "Choose a time in the next minute or later."
                                    return@Button
                                }
                            } else if (RemindoValidation.isWithinCurrentMinute(h24, selectedMinute)) {
                                validationWarning = "Choose a time in the next minute or later."
                                return@Button
                            }
                            onConfirm(h24, selectedMinute)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RemindoColors.CalendarTeal,
                            contentColor = Color(0xFF0E1D1B)
                        ),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text("Set Time", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun WaterQuantityPickerDialog(
    initialLabel: String = "250 mL",
    onWheelTick: () -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val options = remember {
        buildList {
            for (ml in 100..950 step 50) add("$ml mL")
            var liters = 1.0
            while (liters <= 10.01) {
                val formatted = if (liters % 1.0 == 0.0) {
                    "${liters.toInt()} L"
                } else {
                    String.format(Locale.US, "%.1f L", liters)
                }
                add(formatted)
                liters += 0.5
            }
        }
    }

    val initialIdx = remember(initialLabel) {
        options.indexOfFirst { it.equals(initialLabel.trim(), ignoreCase = true) }
            .takeIf { it >= 0 } ?: options.indexOf("250 mL").coerceAtLeast(0)
    }
    var selectedIdx by remember { mutableIntStateOf(initialIdx) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = RemindoColors.DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Select Water Quantity", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(14.dp))
                WheelColumn(
                    items = options,
                    selectedIndex = selectedIdx,
                    onSelect = { idx ->
                        selectedIdx = idx
                        onWheelTick()
                    },
                    modifier = Modifier.fillMaxWidth(0.75f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = RemindoColors.DarkTextMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(options[selectedIdx]) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RemindoColors.CalendarTeal,
                            contentColor = Color(0xFF0E1D1B)
                        ),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text("Confirm", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun WheelColumn(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (selectedIndex - 1).coerceAtLeast(0))
    LaunchedEffect(selectedIndex) {
        val target = (selectedIndex - 1).coerceAtLeast(0)
        listState.animateScrollToItem(target)
    }
    LazyColumn(
        state = listState,
        modifier = modifier
            .height(168.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF141416))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        itemsIndexed(items) { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) RemindoColors.CalendarTeal.copy(alpha = 0.2f) else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selected) RemindoColors.CalendarTeal else Color.White.copy(alpha = 0.6f),
                    fontSize = if (selected) 20.sp else 16.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun CalendarPickerDialog(
    initialYear: Int,
    initialMonthZeroBased: Int,
    initialDayOfMonth: Int,
    minDateStartMillis: Long? = null,
    onDismiss: () -> Unit,
    onConfirm: (year: Int, monthZeroBased: Int, dayOfMonth: Int) -> Unit
) {
    var displayedYear by remember { mutableIntStateOf(initialYear) }
    var displayedMonth by remember { mutableIntStateOf(initialMonthZeroBased) }
    var selectedYear by remember { mutableIntStateOf(initialYear) }
    var selectedMonth by remember { mutableIntStateOf(initialMonthZeroBased) }
    var selectedDay by remember { mutableIntStateOf(initialDayOfMonth) }

    val cal = remember(displayedYear, displayedMonth) {
        Calendar.getInstance().apply {
            set(displayedYear, displayedMonth, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val monthTitle = remember(displayedYear, displayedMonth) {
        SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOffset = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = RemindoColors.DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (displayedMonth == 0) {
                            displayedMonth = 11
                            displayedYear--
                        } else {
                            displayedMonth--
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month", tint = Color.White)
                    }
                    Text(monthTitle, color = Color.White, style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = {
                        if (displayedMonth == 11) {
                            displayedMonth = 0
                            displayedYear++
                        } else {
                            displayedMonth++
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                        Text(
                            text = d,
                            color = RemindoColors.DarkTextMuted,
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val cells = buildList<Int?> {
                    repeat(firstDayOffset) { add(null) }
                    for (day in 1..daysInMonth) add(day)
                    while (size % 7 != 0) add(null)
                }

                cells.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        week.forEach { day ->
                            if (day == null) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val cellMillis = Calendar.getInstance().apply {
                                    set(displayedYear, displayedMonth, day, 0, 0, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }.timeInMillis
                                val disabled = minDateStartMillis != null && cellMillis < minDateStartMillis
                                val isSelected = displayedYear == selectedYear &&
                                    displayedMonth == selectedMonth &&
                                    day == selectedDay

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(2.dp)
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) RemindoColors.CalendarTeal else Color.Transparent)
                                        .clickable(enabled = !disabled) {
                                            selectedYear = displayedYear
                                            selectedMonth = displayedMonth
                                            selectedDay = day
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day.toString(),
                                        color = when {
                                            isSelected -> Color(0xFF0E1D1B)
                                            disabled -> Color.White.copy(alpha = 0.25f)
                                            else -> Color.White
                                        },
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = RemindoColors.DarkTextMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(selectedYear, selectedMonth, selectedDay) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RemindoColors.CalendarTeal,
                            contentColor = Color(0xFF0E1D1B)
                        ),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text("Confirm", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

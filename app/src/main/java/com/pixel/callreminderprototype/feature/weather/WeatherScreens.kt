package com.pixel.callreminderprototype.feature.weather

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.SwipeRightButton
import com.pixel.callreminderprototype.core.designsystem.components.TimePickerWheelDialog
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.domain.model.HourlySlotKind
import com.pixel.callreminderprototype.domain.usecase.OccurrenceCalculator
import java.util.Calendar

@Composable
fun WeatherReportScreen(
    onBack: () -> Unit,
    onAddWeatherSchedule: () -> Unit,
    viewModel: WeatherViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditCityDialog by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) viewModel.autoDetectDistrict()
    }

    UniverseDustBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Text("Weather Report", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    }
                    IconButton(onClick = { viewModel.refreshWeather() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Weather", tint = RemindoColors.CalendarTeal)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(RemindoColors.DarkSurface)
                        .border(1.dp, RemindoColors.DarkBorder, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DISTRICT", color = RemindoColors.DarkTextMuted, style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = uiState.city.ifBlank { "Not selected" },
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = {
                            if (viewModel.hasLocationPermission()) {
                                viewModel.autoDetectDistrict()
                            } else {
                                locationLauncher.launch(
                                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                                )
                            }
                        }) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = "Auto detect", tint = RemindoColors.CalendarTeal)
                        }
                        IconButton(onClick = { showEditCityDialog = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit district", tint = Color.White)
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = RemindoColors.CalendarTeal)
                    }
                }
            }

            if (uiState.errorMessage != null) {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = RemindoColors.ErrorRed.copy(alpha = 0.2f)) {
                        Text(uiState.errorMessage.orEmpty(), color = Color.White, modifier = Modifier.padding(14.dp))
                    }
                }
            }

            val weather = uiState.detailedWeather
            if (weather != null) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(RemindoColors.DarkSurface)
                            .border(1.dp, RemindoColors.CalendarTeal.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${weather.temperatureC}°C", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                                Text(weather.condition, color = RemindoColors.CalendarTeal, style = MaterialTheme.typography.titleMedium)
                                Text("Feels like ${weather.feelsLikeC}°C • H ${weather.highC}° / L ${weather.lowC}°", color = RemindoColors.DarkTextMuted)
                            }
                            OutlinedButton(
                                onClick = { viewModel.speakWeatherNow(weather.spokenReport) },
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = RemindoColors.PaperTan)
                                Text(" Speak", color = RemindoColors.PaperTan)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Humidity ${weather.humidityPercent}%", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                            Text("Wind ${weather.windKmh} km/h", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                            Text("Rain ${weather.rainChancePercent}%", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }

                        if (weather.hourlySlots.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(weather.hourlySlots, key = { it.id }) { slot ->
                                    Column(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.Black.copy(alpha = 0.35f))
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(slot.timeLabel, color = RemindoColors.DarkTextMuted, style = MaterialTheme.typography.labelMedium)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        val label = when (slot.kind) {
                                            HourlySlotKind.SUNRISE -> "Sunrise"
                                            HourlySlotKind.SUNSET -> "Sunset"
                                            HourlySlotKind.WEATHER -> "${slot.temperatureC ?: "--"}°"
                                        }
                                        Text(label, color = Color.White, style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily Weather Call Schedules", color = RemindoColors.PaperTan, style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = onAddWeatherSchedule,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.ActionOrange)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(" Schedule")
                    }
                }
            }

            if (uiState.weatherAutomations.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(20.dp), color = RemindoColors.DarkSurface, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No daily weather call schedules yet.",
                            color = RemindoColors.DarkTextMuted,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(uiState.weatherAutomations, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(RemindoColors.DarkSurface)
                            .border(1.dp, RemindoColors.DarkBorder, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = DateTimeUtils.formatTime12(item.hour, item.minute),
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${item.city.ifBlank { uiState.city }} • ${OccurrenceCalculator.formatAutomationDaysLabel(item.days)}",
                                color = RemindoColors.CalendarTeal,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = item.enabled, onCheckedChange = { viewModel.toggleWeatherAutomation(item) })
                            IconButton(onClick = { viewModel.deleteWeatherAutomation(item.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = RemindoColors.DarkTextMuted)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditCityDialog) {
        var cityDraft by remember(uiState.city) { mutableStateOf(uiState.city) }
        AlertDialog(
            onDismissRequest = { showEditCityDialog = false },
            title = { Text("Set District / City") },
            text = {
                OutlinedTextField(
                    value = cityDraft,
                    onValueChange = { cityDraft = it },
                    label = { Text("City / District") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateCity(cityDraft)
                    showEditCityDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditCityDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddWeatherScreen(
    onBack: () -> Unit,
    viewModel: WeatherViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val defaultTime = remember { Calendar.getInstance().apply { add(Calendar.MINUTE, 5) } }

    var cityInput by remember(uiState.city) { mutableStateOf(uiState.city) }
    var hour24 by remember { mutableIntStateOf(defaultTime.get(Calendar.HOUR_OF_DAY)) }
    var minute by remember { mutableIntStateOf(defaultTime.get(Calendar.MINUTE)) }
    var days by remember { mutableStateOf(emptyList<Int>()) }
    var showTimePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RemindoColors.SageMist)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RemindoColors.InkBlack)
            }
            Text("Schedule Weather Call", color = RemindoColors.InkBlack, style = MaterialTheme.typography.headlineMedium)
        }

        OutlinedTextField(
            value = cityInput,
            onValueChange = { cityInput = it },
            label = { Text("Verified District / City") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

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
            Text("Report Call Time: ${DateTimeUtils.formatTime12(hour24, minute)}", color = RemindoColors.InkBlack)
        }

        Text("Days (${OccurrenceCalculator.formatAutomationDaysLabel(days)})", color = RemindoColors.InkBlack, style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val dayPairs = listOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 0 to "Sun")
            dayPairs.forEach { (idx, label) ->
                val selected = days.isEmpty() || idx in days
                FilterChip(
                    selected = selected,
                    onClick = {
                        days = if (days.isEmpty()) {
                            dayPairs.map { it.first }.filter { it != idx }
                        } else if (idx in days) {
                            days.filter { it != idx }
                        } else {
                            (days + idx).distinct()
                        }
                    },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RemindoColors.EspressoDark,
                        selectedLabelColor = Color.White,
                        containerColor = RemindoColors.SageSurface
                    )
                )
            }
        }

        if (uiState.errorMessage != null) {
            Surface(shape = RoundedCornerShape(14.dp), color = RemindoColors.ErrorRed.copy(alpha = 0.14f)) {
                Text(uiState.errorMessage.orEmpty(), color = RemindoColors.ErrorRed, modifier = Modifier.padding(12.dp))
            }
        }

        SwipeRightButton(
            label = "Swipe right to schedule weather call",
            onCompleted = {
                viewModel.saveWeatherAutomation(
                    city = cityInput,
                    hour24 = hour24,
                    minute = minute,
                    days = days,
                    onSaved = onBack
                )
            }
        )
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
}

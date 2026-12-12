package com.pixel.callreminderprototype.feature.automation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.R
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LED_FONT: Map<Char, List<String>> = mapOf(
    '0' to listOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"),
    '1' to listOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
    '2' to listOf("01110", "10001", "00001", "00110", "01000", "10000", "11111"),
    '3' to listOf("01110", "10001", "00001", "00110", "00001", "10001", "01110"),
    '4' to listOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"),
    '5' to listOf("11111", "10000", "11110", "00001", "00001", "10001", "01110"),
    '6' to listOf("00110", "01000", "10000", "11110", "10001", "10001", "01110"),
    '7' to listOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
    '8' to listOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
    '9' to listOf("01110", "10001", "10001", "01111", "00001", "00010", "01100"),
    ':' to listOf("00000", "00100", "00100", "00000", "00100", "00100", "00000")
)

@Composable
fun AutomationScreen(
    onOpenWeather: () -> Unit,
    onOpenCategory: (AutomationCategory) -> Unit,
    onOpenDropbuy: () -> Unit,
    viewModel: AutomationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        viewModel.refreshWeatherSummary()
        while (true) {
            delay(1_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val timeStr = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.US).format(Date(nowMillis))
    }
    val datePillStr = remember(nowMillis) {
        SimpleDateFormat("dd/MM", Locale.US).format(Date(nowMillis))
    }

    UniverseDustBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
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
                        text = "Automation",
                        color = RemindoColors.PaperTan,
                        style = MaterialTheme.typography.displaySmall
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = RemindoColors.DarkSurface,
                        modifier = Modifier.border(1.dp, RemindoColors.DarkBorder, RoundedCornerShape(999.dp))
                    ) {
                        Text(
                            text = datePillStr,
                            color = RemindoColors.CalendarTeal,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(RemindoColors.DarkSurface)
                        .border(1.dp, RemindoColors.DarkBorder, RoundedCornerShape(22.dp))
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DotMatrixClockCanvas(timeText = timeStr, modifier = Modifier.height(42.dp).width(164.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("LIVE ENGINE", color = RemindoColors.DarkTextMuted, style = MaterialTheme.typography.labelSmall)
                        Text("Daily Call Routines", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                AutomationCategoryCard(
                    title = "Weather Report",
                    subtitle = uiState.weatherSnapshot?.let {
                        "${it.city} • ${it.temperatureC}°C • ${it.condition}"
                    } ?: if (uiState.weatherCity.isNotBlank()) {
                        "${uiState.weatherCity} • ${uiState.weatherCount} scheduled"
                    } else {
                        "Daily spoken weather briefing"
                    },
                    badgeText = "${uiState.weatherCount} active",
                    iconRes = R.drawable.auto_weather_sun_cloud,
                    accentColor = RemindoColors.CalendarTeal,
                    onClick = onOpenWeather
                )
            }

            item {
                AutomationCategoryCard(
                    title = "Tablets & Medicine",
                    subtitle = "Before or after meal spoken tablet reminders",
                    badgeText = "${uiState.tabletsCount} saved",
                    iconRes = R.drawable.auto_pill_icon,
                    accentColor = RemindoColors.ActionOrange,
                    onClick = { onOpenCategory(AutomationCategory.TABLETS) }
                )
            }

            item {
                AutomationCategoryCard(
                    title = "Automatic Reminders",
                    subtitle = "Recurring daily habit calls with encouragement",
                    badgeText = "${uiState.autoCount} saved",
                    iconRes = R.drawable.auto_reminder_gear,
                    accentColor = RemindoColors.PaperTan,
                    onClick = { onOpenCategory(AutomationCategory.AUTO) }
                )
            }

            item {
                AutomationCategoryCard(
                    title = "Hydration",
                    subtitle = "Scheduled water break calls by quantity",
                    badgeText = "${uiState.hydrationCount} saved",
                    iconRes = R.drawable.auto_hydration_drop,
                    accentColor = RemindoColors.BlueAccent,
                    onClick = { onOpenCategory(AutomationCategory.HYDRATION) }
                )
            }

            item {
                AutomationCategoryCard(
                    title = "Dropbuy",
                    subtitle = "Track product prices & alert on target drop",
                    badgeText = "${uiState.dropbuyCount} tracked",
                    iconRes = R.drawable.dropbuy_shopping_bags,
                    accentColor = RemindoColors.DropbuyBorder,
                    onClick = onOpenDropbuy
                )
            }
        }
    }
}

@Composable
private fun DotMatrixClockCanvas(
    timeText: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val chars = timeText.toCharArray()
        val colsPerChar = 5
        val rows = 7
        val totalCols = chars.size * colsPerChar + (chars.size - 1)
        val cellSize = minOf(size.width / totalCols, size.height / rows)
        val dotRadius = cellSize * 0.34f

        var colCursor = 0
        for (ch in chars) {
            val matrix = LED_FONT[ch] ?: LED_FONT['0']!!
            for (r in 0 until rows) {
                val rowStr = matrix[r]
                for (c in 0 until colsPerChar) {
                    val lit = rowStr[c] == '1'
                    val cx = (colCursor + c + 0.5f) * cellSize
                    val cy = (r + 0.5f) * cellSize
                    drawCircle(
                        color = if (lit) RemindoColors.PaperTan else Color.White.copy(alpha = 0.08f),
                        radius = dotRadius,
                        center = Offset(cx, cy)
                    )
                }
            }
            colCursor += colsPerChar + 1
        }
    }
}

@Composable
private fun AutomationCategoryCard(
    title: String,
    subtitle: String,
    badgeText: String,
    @DrawableRes iconRes: Int,
    accentColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(RemindoColors.DarkSurface)
            .border(1.dp, RemindoColors.DarkBorder, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(14.dp))
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = RemindoColors.DarkTextMuted, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = accentColor.copy(alpha = 0.16f)
            ) {
                Text(
                    text = badgeText,
                    color = accentColor,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = RemindoColors.DarkTextMuted
        )
    }
}

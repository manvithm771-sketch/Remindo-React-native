package com.pixel.callreminderprototype.feature.reminders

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.SwipeDeleteButton
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.domain.usecase.SpokenMessageBuilder

@Composable
fun RemindersListScreen(
    onBack: () -> Unit,
    onAddReminder: () -> Unit,
    onOpenDetail: (String) -> Unit,
    viewModel: RemindersViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    UniverseDustBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        Text(
                            text = "All Reminders",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    Button(
                        onClick = onAddReminder,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.ActionOrange)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("Add")
                    }
                }
            }

            if (uiState.allReminders.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = RemindoColors.DarkSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No reminders saved yet.",
                            color = RemindoColors.DarkTextMuted,
                            modifier = Modifier.padding(22.dp)
                        )
                    }
                }
            } else {
                items(uiState.allReminders, key = { it.id }) { reminder ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(RemindoColors.DarkSurface)
                            .border(1.dp, RemindoColors.DarkBorder, RoundedCornerShape(20.dp))
                            .clickable { onOpenDetail(reminder.id) }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = reminder.title,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${DateTimeUtils.formatDateTimeMedium(reminder.timeMillis)} • ${reminder.repeat.storageValue}",
                                color = RemindoColors.CalendarTeal,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (reminder.hiddenFromHome) {
                                Text(
                                    text = "Completed occurrence",
                                    color = RemindoColors.StatusCompleted,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                        Switch(
                            checked = reminder.enabled,
                            onCheckedChange = { viewModel.toggleEnabled(reminder) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReminderDetailScreen(
    reminderId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    viewModel: RemindersViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reminder = uiState.allReminders.firstOrNull { it.id == reminderId }
    val context = LocalContext.current

    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "Reminder Details",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            if (reminder == null) {
                Text("Reminder not found.", color = RemindoColors.DarkTextMuted)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(RemindoColors.DarkSurface)
                        .border(1.dp, RemindoColors.DarkBorder, RoundedCornerShape(24.dp))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = RemindoColors.CalendarTeal.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = reminder.repeat.storageValue,
                                color = RemindoColors.CalendarTeal,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Switch(
                            checked = reminder.enabled,
                            onCheckedChange = { viewModel.toggleEnabled(reminder) }
                        )
                    }

                    Text(
                        text = reminder.title,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text(
                        text = DateTimeUtils.formatDateTimeMedium(reminder.timeMillis),
                        color = RemindoColors.PaperTan,
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (reminder.description.isNotBlank()) {
                        Text(
                            text = reminder.description,
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("SPOKEN CALL SCRIPT", color = RemindoColors.DarkTextMuted, style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = SpokenMessageBuilder.buildAnnouncementText(
                                    title = reminder.title,
                                    customSpokenMessage = reminder.description,
                                    firstName = uiState.firstName
                                ),
                                color = RemindoColors.PaperTan,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onEdit(reminder.id) },
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = Color.White)
                            Text(" Edit", color = Color.White)
                        }
                        Button(
                            onClick = { viewModel.previewCall(context, reminder, uiState.firstName) },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.ActionOrange),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null)
                            Text(" Test Call", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                SwipeDeleteButton(
                    onDelete = {
                        viewModel.deleteReminder(reminder.id, onDeleted = onBack)
                    }
                )
            }
        }
    }
}

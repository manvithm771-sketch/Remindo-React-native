package com.pixel.callreminderprototype.feature.reminders

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.R
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.BrushStrokeRow
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode

@Composable
fun ReminderHomeScreen(
    onAddReminder: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenAllReminders: () -> Unit,
    onOpenReminderDetail: (String) -> Unit,
    viewModel: RemindersViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RemindoColors.PaperTan)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.remindo_wordmark),
                        contentDescription = "ReminDO",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(34.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val greetingName = uiState.firstName.ifBlank { "Friend" }
                    Text(
                        text = "Hello, $greetingName",
                        color = RemindoColors.EspressoText,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = RemindoColors.EspressoDark
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = RemindoColors.ActionOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${uiState.activeCount} Active",
                            color = RemindoColors.PaperTan,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddReminder,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RemindoColors.ActionOrange,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1.25f)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Add Call", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onOpenCalendar,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = RemindoColors.EspressoDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Calendar", color = RemindoColors.EspressoDark, maxLines = 1)
                }

                OutlinedButton(
                    onClick = onOpenAllReminders,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.weight(0.95f)
                ) {
                    Icon(
                        Icons.Rounded.FormatListBulleted,
                        contentDescription = null,
                        tint = RemindoColors.EspressoDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("All", color = RemindoColors.EspressoDark)
                }
            }
        }

        if (uiState.homeReminders.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(RemindoColors.WarmCardTan)
                        .border(1.5.dp, RemindoColors.EspressoBorder.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "No scheduled reminder calls yet",
                        color = RemindoColors.EspressoText,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Tap Add Call to schedule your first incoming voice reminder. ReminDO will ring and speak your message right on time.",
                        color = RemindoColors.BrownSubtle,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            item {
                Text(
                    text = "UPCOMING REMINDER CALLS",
                    color = RemindoColors.BrownSubtle,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            items(uiState.homeReminders, key = { it.id }) { reminder ->
                HomeReminderCard(
                    reminder = reminder,
                    onClick = { onOpenReminderDetail(reminder.id) }
                )
            }
        }
    }
}

@Composable
fun HomeReminderCard(
    reminder: ReminderItem,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(RemindoColors.WarmCardTan)
            .border(1.5.dp, RemindoColors.EspressoBorder.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrushStrokeRow(seed = reminder.id)
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (reminder.enabled) RemindoColors.SuccessGreen.copy(alpha = 0.14f)
                else RemindoColors.MutedGray.copy(alpha = 0.18f)
            ) {
                Text(
                    text = if (reminder.enabled) "Active" else "Paused",
                    color = if (reminder.enabled) RemindoColors.SuccessGreen else RemindoColors.MutedGray,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Text(
            text = reminder.title,
            color = RemindoColors.InkBlack,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        if (reminder.description.isNotBlank()) {
            Text(
                text = reminder.description,
                color = RemindoColors.BrownSubtle,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = DateTimeUtils.formatDateTimeMedium(reminder.timeMillis),
                color = RemindoColors.EspressoText,
                style = MaterialTheme.typography.labelLarge
            )
            if (reminder.repeat != RepeatMode.NONE) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = RemindoColors.EspressoDark.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = reminder.repeat.storageValue,
                        color = RemindoColors.EspressoDark,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

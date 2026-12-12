package com.pixel.callreminderprototype.feature.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.pixel.callreminderprototype.R
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.PermissionEditorialCard
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import java.io.File

@Composable
fun SettingsScreen(
    onOpenPermissions: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenFeedback: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profileError by viewModel.profileError.collectAsStateWithLifecycle()
    var showEditProfileDialog by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) viewModel.saveProfilePhoto(uri)
    }

    UniverseDustBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Settings",
                    color = RemindoColors.PaperTan,
                    style = MaterialTheme.typography.displaySmall
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(RemindoColors.DarkSurface)
                        .border(1.dp, RemindoColors.DarkBorder, RoundedCornerShape(24.dp))
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .clickable { imagePicker.launch("image/*") },
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        val path = uiState.profileImagePath
                        if (!path.isNullOrBlank() && File(path).exists()) {
                            AsyncImage(
                                model = File(path),
                                contentDescription = "Profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.profile_image),
                                contentDescription = "Default profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(RemindoColors.ActionOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = "Change photo", tint = Color.White, modifier = Modifier.size(13.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = uiState.account?.firstName?.ifBlank { "ReminDO User" } ?: "ReminDO User",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = uiState.account?.email.orEmpty(),
                            color = RemindoColors.DarkTextMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (!uiState.account?.city.isNullOrBlank()) {
                            Text(
                                text = uiState.account?.city.orEmpty(),
                                color = RemindoColors.CalendarTeal,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    IconButton(onClick = {
                        viewModel.clearProfileError()
                        showEditProfileDialog = true
                    }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = RemindoColors.PaperTan)
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(RemindoColors.DarkSurface)
                        .border(1.dp, RemindoColors.DarkBorder, RoundedCornerShape(24.dp))
                ) {
                    SettingsOptionRow(
                        icon = Icons.Rounded.Security,
                        title = "Calling & Alarm Permissions",
                        subtitle = "${uiState.permissionStatus.completedCount}/4 granted",
                        onClick = onOpenPermissions
                    )
                    HorizontalDivider(color = RemindoColors.DarkDivider)
                    SettingsOptionRow(
                        icon = Icons.Rounded.Mic,
                        title = "Voice",
                        subtitle = "Coming soon",
                        onClick = onOpenVoice
                    )
                    HorizontalDivider(color = RemindoColors.DarkDivider)
                    SettingsOptionRow(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        title = "FAQ",
                        subtitle = "Answers to common questions",
                        onClick = onOpenFaq
                    )
                    HorizontalDivider(color = RemindoColors.DarkDivider)
                    SettingsOptionRow(
                        icon = Icons.Rounded.Feedback,
                        title = "Feedback & Issues",
                        subtitle = "Reach the ReminDO team on WhatsApp",
                        onClick = onOpenFeedback
                    )
                    HorizontalDivider(color = RemindoColors.DarkDivider)
                    SettingsOptionRow(
                        icon = Icons.Rounded.PrivacyTip,
                        title = "Privacy & Policy",
                        subtitle = "How your local device data is protected",
                        onClick = onOpenPrivacyPolicy
                    )
                }
            }

            val identity = uiState.installIdentity
            if (identity != null) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "ReminDO v${identity.appVersion} • Local Device Storage",
                            color = RemindoColors.DarkTextMuted,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "Install ID: ${identity.installationId.take(12)}...",
                            color = RemindoColors.DarkTextMuted.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }

    if (showEditProfileDialog) {
        var nameInput by remember(uiState.account) { mutableStateOf(uiState.account?.firstName.orEmpty()) }
        var emailInput by remember(uiState.account) { mutableStateOf(uiState.account?.email.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            viewModel.clearProfileError()
                        },
                        label = { Text("Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = {
                            emailInput = it
                            viewModel.clearProfileError()
                        },
                        label = { Text("Email") },
                        singleLine = true
                    )
                    if (profileError != null) {
                        Text(profileError.orEmpty(), color = RemindoColors.ErrorRed)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveProfile(nameInput, emailInput) {
                        showEditProfileDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = RemindoColors.PaperTan)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = RemindoColors.DarkTextMuted, style = MaterialTheme.typography.bodyMedium)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = RemindoColors.DarkTextMuted)
    }
}

@Composable
fun SettingsPermissionsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val status = uiState.permissionStatus
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissions()
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { viewModel.refreshPermissions() }

    val phoneLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { viewModel.refreshPermissions() }

    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Permissions", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            }

            PermissionEditorialCard(
                stepLabel = "Notifications",
                title = "Notifications",
                description = "Receive incoming reminder calls, To-Do alerts, and Dropbuy target alerts.",
                granted = status.notifications,
                buttonLabel = "Allow Notifications",
                containerColor = RemindoColors.CardGreenBg,
                onActionClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.refreshPermissions()
                    }
                }
            )

            PermissionEditorialCard(
                stepLabel = "Exact Alarms",
                title = "Alarms & Reminders",
                description = "Guarantees scheduled reminder calls fire on the exact minute.",
                granted = status.exactAlarms,
                buttonLabel = "Allow Exact Alarms",
                containerColor = RemindoColors.CardOliveBg,
                onActionClick = {
                    runCatching { context.startActivity(viewModel.getExactAlarmIntent()) }
                }
            )

            PermissionEditorialCard(
                stepLabel = "Phone Status",
                title = "Phone Status",
                description = "Allows Android Telecom to register ReminDO reminder calls cleanly.",
                granted = status.phoneState,
                buttonLabel = "Allow Phone Access",
                containerColor = RemindoColors.CardRedBg,
                onActionClick = {
                    phoneLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                }
            )

            PermissionEditorialCard(
                stepLabel = "Calling Account",
                title = "ReminDO Calling Account",
                description = "Keep ReminDO enabled inside System Calling Accounts.",
                granted = status.callingAccount,
                buttonLabel = "Open Calling Accounts",
                containerColor = RemindoColors.CardDarkBg,
                onActionClick = {
                    runCatching { context.startActivity(viewModel.getCallingAccountsIntent()) }
                }
            )
        }
    }
}

@Composable
fun VoiceComingSoonScreen(onBack: () -> Unit) {
    UniverseDustBackground {
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Voice", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            }

            Spacer(modifier = Modifier.height(72.dp))

            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(RemindoColors.DarkSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = null, tint = RemindoColors.ActiveNavTan, modifier = Modifier.size(44.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Coming Soon", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Voice settings are not available yet. This feature will be introduced in a future update.",
                color = RemindoColors.DarkTextMuted,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

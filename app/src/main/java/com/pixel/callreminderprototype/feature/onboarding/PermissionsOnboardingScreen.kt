package com.pixel.callreminderprototype.feature.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.PermissionEditorialCard
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground

@Composable
fun PermissionsOnboardingScreen(
    onAllPermissionsGranted: () -> Unit,
    viewModel: PermissionsOnboardingViewModel = hiltViewModel()
) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissions()
    }

    LaunchedEffect(status.allGranted) {
        if (status.allGranted) {
            onAllPermissionsGranted()
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshPermissions()
    }

    val phoneStateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshPermissions()
    }

    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Before Your First Call",
                color = RemindoColors.PaperTan,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "${status.completedCount} of 4 permissions ready. ReminDO delivers scheduled reminders as real phone calls.",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyMedium
            )

            PermissionEditorialCard(
                stepLabel = "Step 1 • Alerts",
                title = "Notifications",
                description = "Allows full-screen call alerts, To-Do reminders, and Dropbuy price drop alerts.",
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
                stepLabel = "Step 2 • Timing",
                title = "Alarms & Reminders",
                description = "Schedules your reminder calls at the exact minute, even while the phone rests.",
                granted = status.exactAlarms,
                buttonLabel = "Allow Exact Alarms",
                containerColor = RemindoColors.CardOliveBg,
                onActionClick = {
                    runCatching { context.startActivity(viewModel.getExactAlarmIntent()) }
                }
            )

            PermissionEditorialCard(
                stepLabel = "Step 3 • Phone Access",
                title = "Phone Status",
                description = "Required by Android Telecom to manage ReminDO's incoming call session cleanly.",
                granted = status.phoneState,
                buttonLabel = "Allow Phone Access",
                containerColor = RemindoColors.CardRedBg,
                onActionClick = {
                    phoneStateLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                }
            )

            PermissionEditorialCard(
                stepLabel = "Step 4 • Calling Account",
                title = "Enable ReminDO Calling Account",
                description = "Turn on 'ReminDO' inside Android Calling Accounts so scheduled reminders ring like calls.",
                granted = status.callingAccount,
                buttonLabel = "Open Calling Accounts",
                containerColor = RemindoColors.CardDarkBg,
                onActionClick = {
                    runCatching { context.startActivity(viewModel.getCallingAccountsIntent()) }
                }
            )

            if (status.allGranted) {
                Button(
                    onClick = onAllPermissionsGranted,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RemindoColors.CalendarTeal,
                        contentColor = Color(0xFF0E1D1B)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Enter ReminDO", fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(
                    onClick = { viewModel.refreshPermissions() },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Check Permission Status", color = RemindoColors.PaperTan)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

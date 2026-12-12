package com.pixel.callreminderprototype.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.pixel.callreminderprototype.app.navigation.RemindoAppHost
import com.pixel.callreminderprototype.app.navigation.RemindoRoutes
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.RemindoTheme
import com.pixel.callreminderprototype.core.platform.PermissionChecker
import com.pixel.callreminderprototype.core.platform.SoundEffectsManager
import com.pixel.callreminderprototype.core.platform.TtsSpeaker
import com.pixel.callreminderprototype.domain.repository.AccountRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var accountRepository: AccountRepository
    @Inject lateinit var permissionChecker: PermissionChecker
    @Inject lateinit var soundEffectsManager: SoundEffectsManager
    @Inject lateinit var ttsSpeaker: TtsSpeaker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ttsSpeaker.warmUp()

        setContent {
            RemindoTheme {
                var resolvedStartRoute by remember { mutableStateOf<String?>(null) }
                var allPermsGranted by remember { mutableStateOf(permissionChecker.getStatus().allGranted) }

                LaunchedEffect(Unit) {
                    val account = accountRepository.getAccount()
                    val status = permissionChecker.getStatus()
                    allPermsGranted = status.allGranted
                    resolvedStartRoute = when {
                        account == null -> RemindoRoutes.ACCOUNT_ONBOARDING
                        !status.allGranted -> RemindoRoutes.PERMISSIONS_ONBOARDING
                        else -> RemindoRoutes.HOME
                    }
                }

                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    allPermsGranted = permissionChecker.getStatus().allGranted
                }

                val start = resolvedStartRoute
                if (start == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(RemindoColors.OnboardingNavy),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RemindoColors.PaperTan)
                    }
                } else {
                    RemindoAppHost(
                        startDestination = start,
                        allPermissionsGranted = allPermsGranted,
                        onPlayNavTone = { soundEffectsManager.playNavTabTone() }
                    )
                }
            }
        }
    }
}

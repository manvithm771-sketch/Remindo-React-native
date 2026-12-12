package com.pixel.callreminderprototype.feature.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.platform.PermissionChecker
import com.pixel.callreminderprototype.core.platform.SoundEffectsManager
import com.pixel.callreminderprototype.domain.model.InstallIdentityInfo
import com.pixel.callreminderprototype.domain.model.RequiredPermissionStatus
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.repository.AccountRepository
import com.pixel.callreminderprototype.domain.repository.SettingsRepository
import com.pixel.callreminderprototype.domain.usecase.RemindoValidation
import com.pixel.callreminderprototype.domain.usecase.ValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

data class SettingsUiState(
    val account: UserAccount? = null,
    val profileImagePath: String? = null,
    val installIdentity: InstallIdentityInfo? = null,
    val permissionStatus: RequiredPermissionStatus = RequiredPermissionStatus()
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val accountRepository: AccountRepository,
    private val settingsRepository: SettingsRepository,
    private val permissionChecker: PermissionChecker,
    private val soundEffectsManager: SoundEffectsManager
) : ViewModel() {

    private val _installIdentity = MutableStateFlow<InstallIdentityInfo?>(null)
    private val _permissionStatus = MutableStateFlow(permissionChecker.getStatus())
    private val _profileError = MutableStateFlow<String?>(null)
    val profileError: StateFlow<String?> = _profileError.asStateFlow()

    val uiState: StateFlow<SettingsUiState> = combine(
        accountRepository.observeAccount(),
        settingsRepository.observeProfileImagePath(),
        _installIdentity,
        _permissionStatus
    ) { account, avatarPath, identity, permStatus ->
        SettingsUiState(
            account = account,
            profileImagePath = avatarPath,
            installIdentity = identity,
            permissionStatus = permStatus
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState()
    )

    init {
        viewModelScope.launch {
            _installIdentity.value = settingsRepository.getOrCreateInstallIdentity()
        }
    }

    fun refreshPermissions() {
        permissionChecker.ensureCallingAccountRegistered()
        _permissionStatus.value = permissionChecker.getStatus()
    }

    fun getExactAlarmIntent() = permissionChecker.buildExactAlarmSettingsIntent()

    fun getCallingAccountsIntent() = permissionChecker.buildCallingAccountsSettingsIntent()

    fun clearProfileError() {
        _profileError.value = null
    }

    fun saveProfile(firstName: String, email: String, onSuccess: () -> Unit) {
        val result = RemindoValidation.validateProfileEdit(firstName = firstName, email = email)
        if (result is ValidationResult.Invalid) {
            _profileError.value = result.message
            return
        }
        viewModelScope.launch {
            accountRepository.updateProfile(firstName.trim(), email.trim().lowercase())
            soundEffectsManager.vibrateAddSuccess()
            _profileError.value = null
            onSuccess()
        }
    }

    fun saveProfilePhoto(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val destFile = File(context.filesDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        destFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    destFile.absolutePath
                }.getOrNull()
            }
            if (!savedPath.isNullOrBlank()) {
                settingsRepository.saveProfileImagePath(savedPath)
                soundEffectsManager.vibrateTap()
            }
        }
    }
}

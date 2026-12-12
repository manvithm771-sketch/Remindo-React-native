package com.pixel.callreminderprototype.feature.onboarding

import androidx.lifecycle.ViewModel
import com.pixel.callreminderprototype.core.platform.PermissionChecker
import com.pixel.callreminderprototype.domain.model.RequiredPermissionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class PermissionsOnboardingViewModel @Inject constructor(
    private val permissionChecker: PermissionChecker
) : ViewModel() {

    private val _status = MutableStateFlow(permissionChecker.getStatus())
    val status: StateFlow<RequiredPermissionStatus> = _status.asStateFlow()

    fun refreshPermissions() {
        permissionChecker.ensureCallingAccountRegistered()
        _status.value = permissionChecker.getStatus()
    }

    fun getExactAlarmIntent() = permissionChecker.buildExactAlarmSettingsIntent()

    fun getCallingAccountsIntent() = permissionChecker.buildCallingAccountsSettingsIntent()
}

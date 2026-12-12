package com.pixel.callreminderprototype.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.platform.LocationDistrictDetector
import com.pixel.callreminderprototype.core.platform.SoundEffectsManager
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.domain.repository.AccountRepository
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.domain.usecase.RemindoValidation
import com.pixel.callreminderprototype.domain.usecase.ValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingAccountUiState(
    val firstName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val city: String = "",
    val isDetectingCity: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val errorField: String? = null,
    val cityStatusMessage: String? = null
)

@HiltViewModel
class OnboardingAccountViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val weatherRepository: WeatherRepository,
    private val locationDistrictDetector: LocationDistrictDetector,
    private val soundEffectsManager: SoundEffectsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingAccountUiState())
    val uiState: StateFlow<OnboardingAccountUiState> = _uiState.asStateFlow()

    fun updateFirstName(value: String) {
        _uiState.update { it.copy(firstName = value, errorMessage = null, errorField = null) }
    }

    fun updatePhoneNumber(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(phoneNumber = digitsOnly, errorMessage = null, errorField = null) }
    }

    fun updateEmail(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null, errorField = null) }
    }

    fun updateCity(value: String) {
        _uiState.update { it.copy(city = value, errorMessage = null, errorField = null, cityStatusMessage = null) }
    }

    fun hasLocationPermission(): Boolean = locationDistrictDetector.hasLocationPermission()

    fun detectDistrictFromLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetectingCity = true, cityStatusMessage = null, errorMessage = null) }
            locationDistrictDetector.detectDistrict()
                .onSuccess { district ->
                    soundEffectsManager.vibrateTap()
                    _uiState.update {
                        it.copy(
                            city = district,
                            isDetectingCity = false,
                            cityStatusMessage = "Detected: $district"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isDetectingCity = false,
                            cityStatusMessage = err.message ?: "Could not detect district automatically."
                        )
                    }
                }
        }
    }

    fun submitAccount(onAccountCreated: () -> Unit) {
        val current = _uiState.value
        val result = RemindoValidation.validateAccount(
            firstName = current.firstName,
            phoneNumber = current.phoneNumber,
            email = current.email,
            city = current.city
        )
        if (result is ValidationResult.Invalid) {
            _uiState.update { it.copy(errorMessage = result.message, errorField = result.field) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, errorField = null) }
            val trimmedCity = current.city.trim()
            val account = UserAccount(
                firstName = current.firstName.trim(),
                phoneNumber = current.phoneNumber.trim(),
                email = current.email.trim().lowercase(),
                city = trimmedCity,
                createdAt = System.currentTimeMillis()
            )
            accountRepository.saveAccount(account)

            val existingWeather = weatherRepository.getWeatherSettings()
            weatherRepository.saveWeatherSettings(
                WeatherSettings(
                    city = trimmedCity,
                    language = existingWeather.language.ifBlank { "en" },
                    enabled = existingWeather.enabled
                )
            )
            accountRepository.submitRegistrationCopyInBackground(account)
            soundEffectsManager.vibrateAddSuccess()

            _uiState.update { it.copy(isSubmitting = false) }
            onAccountCreated()
        }
    }
}

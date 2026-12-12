package com.pixel.callreminderprototype.feature.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.platform.AlarmScheduler
import com.pixel.callreminderprototype.core.platform.LocationDistrictDetector
import com.pixel.callreminderprototype.core.platform.SoundEffectsManager
import com.pixel.callreminderprototype.core.platform.TtsSpeaker
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.DetailedWeather
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.domain.repository.AccountRepository
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.domain.usecase.RemindoValidation
import com.pixel.callreminderprototype.domain.usecase.ValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class WeatherUiState(
    val city: String = "",
    val detailedWeather: DetailedWeather? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val weatherAutomations: List<AutomationItem> = emptyList(),
    val firstName: String = ""
)

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val automationRepository: AutomationRepository,
    accountRepository: AccountRepository,
    private val locationDistrictDetector: LocationDistrictDetector,
    private val alarmScheduler: AlarmScheduler,
    private val soundEffectsManager: SoundEffectsManager,
    private val ttsSpeaker: TtsSpeaker
) : ViewModel() {

    private val _detailedWeather = MutableStateFlow<DetailedWeather?>(null)
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<WeatherUiState> = combine(
        weatherRepository.observeWeatherSettings(),
        automationRepository.observeAutomations(),
        accountRepository.observeAccount(),
        _detailedWeather,
        combine(_isLoading, _error) { loading, err -> loading to err }
    ) { settings, automations, account, weather, (loading, err) ->
        val resolvedCity = settings.city.ifBlank { account?.city.orEmpty() }
        WeatherUiState(
            city = resolvedCity,
            detailedWeather = weather,
            isLoading = loading,
            errorMessage = err,
            weatherAutomations = automations.filter { it.type == AutomationType.WEATHER },
            firstName = account?.firstName.orEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = WeatherUiState()
    )

    init {
        refreshWeather()
    }

    fun hasLocationPermission(): Boolean = locationDistrictDetector.hasLocationPermission()

    fun refreshWeather() {
        viewModelScope.launch {
            val city = uiState.value.city.ifBlank { weatherRepository.getWeatherSettings().city }
            if (city.isBlank()) return@launch
            _isLoading.value = true
            _error.value = null
            weatherRepository.fetchDetailedWeather(city)
                .onSuccess { _detailedWeather.value = it }
                .onFailure { _error.value = it.message ?: "Unable to fetch weather forecast." }
            _isLoading.value = false
        }
    }

    fun updateCity(newCity: String) {
        val trimmed = newCity.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val existing = weatherRepository.getWeatherSettings()
            weatherRepository.saveWeatherSettings(
                WeatherSettings(
                    city = trimmed,
                    language = existing.language.ifBlank { "en" },
                    enabled = existing.enabled
                )
            )
            refreshWeather()
        }
    }

    fun autoDetectDistrict() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            locationDistrictDetector.detectDistrict()
                .onSuccess { district ->
                    soundEffectsManager.vibrateTap()
                    updateCity(district)
                }
                .onFailure { err ->
                    _isLoading.value = false
                    _error.value = err.message ?: "Location lookup failed."
                }
        }
    }

    fun playWheelTick() {
        soundEffectsManager.playWheelTick()
    }

    fun speakWeatherNow(report: String) {
        ttsSpeaker.speak(report)
        soundEffectsManager.vibrateTap()
    }

    fun saveWeatherAutomation(
        city: String,
        hour24: Int,
        minute: Int,
        days: List<Int>,
        onSaved: () -> Unit
    ) {
        val validation = RemindoValidation.validateWeatherAutomation(
            city = city,
            hour = hour24,
            minute = minute
        )
        if (validation is ValidationResult.Invalid) {
            _error.value = validation.message
            return
        }

        viewModelScope.launch {
            val trimmedCity = city.trim()
            val item = AutomationItem(
                id = UUID.randomUUID().toString(),
                startAt = System.currentTimeMillis(),
                type = AutomationType.WEATHER,
                category = AutomationCategory.AUTO,
                title = "Weather • $trimmedCity",
                subtitle = "Daily spoken weather briefing",
                city = trimmedCity,
                hour = hour24,
                minute = minute,
                days = days.distinct().sorted(),
                language = "en",
                enabled = true
            )
            automationRepository.saveAutomation(item)
            weatherRepository.saveWeatherSettings(WeatherSettings(city = trimmedCity, language = "en", enabled = true))
            alarmScheduler.scheduleAutomation(item)
            ttsSpeaker.warmUp()
            soundEffectsManager.vibrateAddSuccess()
            _error.value = null
            onSaved()
        }
    }

    fun toggleWeatherAutomation(item: AutomationItem) {
        viewModelScope.launch {
            val next = !item.enabled
            automationRepository.setAutomationEnabled(item.id, next)
            if (next) {
                alarmScheduler.scheduleAutomation(item.copy(enabled = true))
            } else {
                alarmScheduler.cancelAutomation(item.id)
            }
            soundEffectsManager.vibrateTap()
        }
    }

    fun deleteWeatherAutomation(id: String) {
        viewModelScope.launch {
            alarmScheduler.cancelAutomation(id)
            automationRepository.deleteAutomation(id)
            soundEffectsManager.vibrateTap()
        }
    }
}

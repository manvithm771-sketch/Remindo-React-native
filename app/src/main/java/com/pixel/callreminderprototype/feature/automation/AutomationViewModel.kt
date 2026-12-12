package com.pixel.callreminderprototype.feature.automation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.platform.AlarmScheduler
import com.pixel.callreminderprototype.core.platform.SoundEffectsManager
import com.pixel.callreminderprototype.core.platform.TtsSpeaker
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.WeatherSnapshot
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.DropbuyRepository
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.domain.usecase.RemindoValidation
import com.pixel.callreminderprototype.domain.usecase.ValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class AutomationUiState(
    val tabletsCount: Int = 0,
    val autoCount: Int = 0,
    val hydrationCount: Int = 0,
    val weatherCount: Int = 0,
    val dropbuyCount: Int = 0,
    val weatherCity: String = "",
    val weatherSnapshot: WeatherSnapshot? = null,
    val allItems: List<AutomationItem> = emptyList()
)

@HiltViewModel
class AutomationViewModel @Inject constructor(
    private val automationRepository: AutomationRepository,
    private val weatherRepository: WeatherRepository,
    dropbuyRepository: DropbuyRepository,
    private val alarmScheduler: AlarmScheduler,
    private val soundEffectsManager: SoundEffectsManager,
    private val ttsSpeaker: TtsSpeaker
) : ViewModel() {

    private val _weatherSnapshot = MutableStateFlow<WeatherSnapshot?>(null)

    val uiState: StateFlow<AutomationUiState> = combine(
        automationRepository.observeAutomations(),
        weatherRepository.observeWeatherSettings(),
        dropbuyRepository.observeProducts(),
        _weatherSnapshot
    ) { items, weatherSettings, products, snapshot ->
        val reminderAutomations = items.filter { it.type == AutomationType.REMINDER }
        AutomationUiState(
            tabletsCount = reminderAutomations.count { it.category == AutomationCategory.TABLETS },
            autoCount = reminderAutomations.count { it.category == AutomationCategory.AUTO },
            hydrationCount = reminderAutomations.count { it.category == AutomationCategory.HYDRATION },
            weatherCount = items.count { it.type == AutomationType.WEATHER },
            dropbuyCount = products.size,
            weatherCity = weatherSettings.city,
            weatherSnapshot = snapshot,
            allItems = items
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AutomationUiState()
    )

    private val _editorError = MutableStateFlow<String?>(null)
    val editorError: StateFlow<String?> = _editorError.asStateFlow()

    init {
        refreshWeatherSummary()
    }

    fun refreshWeatherSummary() {
        viewModelScope.launch {
            val city = weatherRepository.getWeatherSettings().city.trim()
            if (city.isNotEmpty()) {
                weatherRepository.fetchWeatherSnapshot(city).onSuccess { snap ->
                    _weatherSnapshot.value = snap
                }
            }
        }
    }

    fun clearEditorError() {
        _editorError.value = null
    }

    fun playWheelTick() {
        soundEffectsManager.playWheelTick()
    }

    fun toggleEnabled(item: AutomationItem) {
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

    fun deleteAutomation(id: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            alarmScheduler.cancelAutomation(id)
            automationRepository.deleteAutomation(id)
            soundEffectsManager.vibrateTap()
            onDeleted()
        }
    }

    fun saveAutomationItem(
        existingId: String?,
        category: AutomationCategory,
        title: String,
        noteOrQuantity: String,
        hour24: Int,
        minute: Int,
        days: List<Int>,
        mealTiming: String,
        onSaved: () -> Unit
    ) {
        val resolvedTitle = if (category == AutomationCategory.HYDRATION) noteOrQuantity else title
        val resolvedNote = if (category == AutomationCategory.HYDRATION) noteOrQuantity else noteOrQuantity
        val validation = RemindoValidation.validateAutomationItem(
            category = category,
            title = resolvedTitle,
            note = resolvedNote,
            hour = hour24,
            minute = minute,
            mealTiming = mealTiming
        )
        if (validation is ValidationResult.Invalid) {
            _editorError.value = validation.message
            return
        }

        viewModelScope.launch {
            val existing = existingId?.let { automationRepository.getAutomationById(it) }
            val item = AutomationItem(
                id = existing?.id ?: UUID.randomUUID().toString(),
                startAt = existing?.startAt ?: System.currentTimeMillis(),
                type = AutomationType.REMINDER,
                category = category,
                title = resolvedTitle.trim(),
                subtitle = resolvedNote.trim(),
                mealTiming = if (category == AutomationCategory.TABLETS) mealTiming.trim() else "",
                city = "",
                hour = hour24,
                minute = minute,
                days = days.distinct().sorted(),
                language = existing?.language ?: "en",
                enabled = true
            )
            automationRepository.saveAutomation(item)
            alarmScheduler.scheduleAutomation(item)
            ttsSpeaker.warmUp()
            soundEffectsManager.vibrateAddSuccess()
            _editorError.value = null
            onSaved()
        }
    }
}

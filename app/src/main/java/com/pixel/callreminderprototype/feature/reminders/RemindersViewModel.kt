package com.pixel.callreminderprototype.feature.reminders

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.platform.AlarmScheduler
import com.pixel.callreminderprototype.core.platform.IncomingCallActivity
import com.pixel.callreminderprototype.core.platform.SoundEffectsManager
import com.pixel.callreminderprototype.core.platform.TtsSpeaker
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.repository.AccountRepository
import com.pixel.callreminderprototype.domain.repository.ReminderRepository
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
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject

data class RemindersUiState(
    val firstName: String = "",
    val allReminders: List<ReminderItem> = emptyList(),
    val homeReminders: List<ReminderItem> = emptyList(),
    val activeCount: Int = 0
)

@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository,
    accountRepository: AccountRepository,
    private val alarmScheduler: AlarmScheduler,
    private val soundEffectsManager: SoundEffectsManager,
    private val ttsSpeaker: TtsSpeaker
) : ViewModel() {

    val uiState: StateFlow<RemindersUiState> = combine(
        reminderRepository.observeReminders(),
        accountRepository.observeAccount()
    ) { reminders: List<ReminderItem>, account: UserAccount? ->
        val sorted = reminders.sortedBy { it.timeMillis }
        val home = sorted.filter { !it.hiddenFromHome }
        RemindersUiState(
            firstName = account?.firstName.orEmpty(),
            allReminders = sorted,
            homeReminders = home,
            activeCount = sorted.count { it.enabled }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = RemindersUiState()
    )

    private val _editorError = MutableStateFlow<String?>(null)
    val editorError: StateFlow<String?> = _editorError.asStateFlow()

    fun clearEditorError() {
        _editorError.value = null
    }

    fun playWheelTick() {
        soundEffectsManager.playWheelTick()
    }

    fun saveReminder(
        existingId: String?,
        title: String,
        description: String,
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        hour24: Int,
        minute: Int,
        repeatMode: RepeatMode,
        onSaved: () -> Unit
    ) {
        val scheduledCal = Calendar.getInstance().apply {
            set(year, monthZeroBased, dayOfMonth, hour24, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val scheduledMillis = scheduledCal.timeInMillis

        val validation = RemindoValidation.validateReminder(
            title = title,
            description = description,
            scheduledMillis = scheduledMillis
        )
        if (validation is ValidationResult.Invalid) {
            _editorError.value = validation.message
            return
        }

        viewModelScope.launch {
            val existing = existingId?.let { reminderRepository.getReminderById(it) }
            val item = ReminderItem(
                id = existing?.id ?: UUID.randomUUID().toString(),
                title = title.trim(),
                timeMillis = scheduledMillis,
                startAt = existing?.startAt ?: scheduledMillis,
                language = existing?.language ?: "en",
                repeat = repeatMode,
                enabled = true,
                description = description.trim(),
                completedOccurrenceAt = null,
                hiddenFromHome = false
            )
            reminderRepository.saveReminder(item)
            alarmScheduler.scheduleReminder(item)
            ttsSpeaker.warmUp()
            soundEffectsManager.vibrateAddSuccess()
            _editorError.value = null
            onSaved()
        }
    }

    fun toggleEnabled(item: ReminderItem) {
        viewModelScope.launch {
            val nextEnabled = !item.enabled
            reminderRepository.setReminderEnabled(item.id, nextEnabled)
            if (nextEnabled) {
                alarmScheduler.scheduleReminder(item.copy(enabled = true))
            } else {
                alarmScheduler.cancelReminder(item.id)
            }
            soundEffectsManager.vibrateTap()
        }
    }

    fun deleteReminder(id: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            alarmScheduler.cancelReminder(id)
            reminderRepository.deleteReminder(id)
            soundEffectsManager.vibrateTap()
            onDeleted()
        }
    }

    fun previewCall(context: Context, item: ReminderItem, firstName: String) {
        val intent = Intent(context, IncomingCallActivity::class.java).apply {
            putExtra(IncomingCallActivity.EXTRA_ID, item.id)
            putExtra(IncomingCallActivity.EXTRA_TITLE, item.title)
            putExtra(IncomingCallActivity.EXTRA_SPOKEN_MESSAGE, item.description.ifBlank { item.title })
            putExtra(IncomingCallActivity.EXTRA_FIRST_NAME, firstName)
            putExtra(IncomingCallActivity.EXTRA_OCCURRENCE_TIME, item.timeMillis)
        }
        context.startActivity(intent)
    }
}

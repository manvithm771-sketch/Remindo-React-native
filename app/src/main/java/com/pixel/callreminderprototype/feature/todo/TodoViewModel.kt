package com.pixel.callreminderprototype.feature.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.platform.AlarmScheduler
import com.pixel.callreminderprototype.core.platform.SoundEffectsManager
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.domain.model.MotivationQuote
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.repository.TodoRepository
import com.pixel.callreminderprototype.domain.usecase.RemindoValidation
import com.pixel.callreminderprototype.domain.usecase.ValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class TodoUiState(
    val todos: List<TodoItem> = emptyList(),
    val pendingTodos: List<TodoItem> = emptyList(),
    val completedTodos: List<TodoItem> = emptyList(),
    val missedTodos: List<TodoItem> = emptyList()
)

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val todoRepository: TodoRepository,
    private val alarmScheduler: AlarmScheduler,
    private val soundEffectsManager: SoundEffectsManager
) : ViewModel() {

    val uiState: StateFlow<TodoUiState> = todoRepository.observeTodos()
        .map { list ->
            val sorted = list.sortedByDescending { it.createdAt }
            TodoUiState(
                todos = sorted,
                pendingTodos = sorted.filter { !it.completed && !it.missed },
                completedTodos = sorted.filter { it.completed },
                missedTodos = sorted.filter { it.missed && !it.completed }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = TodoUiState()
        )

    private val _quoteIndex = MutableStateFlow(MotivationQuotes.pickNextQuoteIndex())
    val quoteIndex: StateFlow<Int> = _quoteIndex.asStateFlow()

    private val _editorError = MutableStateFlow<String?>(null)
    val editorError: StateFlow<String?> = _editorError.asStateFlow()

    fun currentQuote(index: Int): MotivationQuote = MotivationQuotes.quotes[index.coerceIn(0, MotivationQuotes.quotes.lastIndex)]

    fun nextQuote() {
        _quoteIndex.value = MotivationQuotes.pickNextQuoteIndex(_quoteIndex.value)
        soundEffectsManager.vibrateTap()
    }

    fun clearEditorError() {
        _editorError.value = null
    }

    fun playWheelTick() {
        soundEffectsManager.playWheelTick()
    }

    fun addTodo(
        title: String,
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        hasTime: Boolean,
        hour24: Int,
        minute: Int,
        onSaved: () -> Unit
    ) {
        val validation = RemindoValidation.validateTodo(title = title, hasDate = true)
        if (validation is ValidationResult.Invalid) {
            _editorError.value = validation.message
            return
        }

        val cal = Calendar.getInstance().apply {
            set(year, monthZeroBased, dayOfMonth, if (hasTime) hour24 else 12, if (hasTime) minute else 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dueAtMillis = cal.timeInMillis

        if (hasTime && dueAtMillis < RemindoValidation.nextMinuteMillis()) {
            _editorError.value = "Choose a time in the next minute or later."
            return
        }

        viewModelScope.launch {
            val saved = todoRepository.addTodo(
                title = title.trim(),
                dueAt = dueAtMillis,
                hasTime = hasTime
            )
            if (saved.hasTime) {
                alarmScheduler.scheduleTodo(saved)
            }
            soundEffectsManager.vibrateAddSuccess()
            _editorError.value = null
            onSaved()
        }
    }

    fun isFutureTask(item: TodoItem): Boolean {
        val due = item.dueAt ?: return false
        return DateTimeUtils.startOfDayMillis(due) > DateTimeUtils.startOfDayMillis()
    }

    fun markCompleted(item: TodoItem) {
        if (isFutureTask(item)) return
        viewModelScope.launch {
            alarmScheduler.cancelTodo(item.id)
            todoRepository.markCompleted(item.id)
            soundEffectsManager.vibrateAddSuccess()
        }
    }

    fun markMissed(item: TodoItem) {
        if (isFutureTask(item)) return
        viewModelScope.launch {
            alarmScheduler.cancelTodo(item.id)
            todoRepository.markMissed(item.id)
            soundEffectsManager.vibrateTap()
        }
    }

    fun deleteTodo(id: String) {
        viewModelScope.launch {
            alarmScheduler.cancelTodo(id)
            todoRepository.deleteTodo(id)
            soundEffectsManager.vibrateTap()
        }
    }
}

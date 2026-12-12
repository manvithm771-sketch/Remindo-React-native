package com.pixel.callreminderprototype.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.domain.repository.TodoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class CalendarUiState(
    val remindersByDateKey: Map<String, List<ReminderItem>> = emptyMap(),
    val todosByDateKey: Map<String, List<TodoItem>> = emptyMap()
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    reminderRepository: ReminderRepository,
    todoRepository: TodoRepository
) : ViewModel() {

    val uiState: StateFlow<CalendarUiState> = combine(
        reminderRepository.observeReminders(),
        todoRepository.observeTodos()
    ) { reminders, todos ->
        CalendarUiState(
            remindersByDateKey = reminders.groupBy { DateTimeUtils.dateKey(it.timeMillis) },
            todosByDateKey = todos.groupBy { DateTimeUtils.dateKey(it.dueAt ?: it.createdAt) }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CalendarUiState()
    )
}

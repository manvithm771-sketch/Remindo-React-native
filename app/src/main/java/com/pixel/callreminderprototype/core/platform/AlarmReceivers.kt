package com.pixel.callreminderprototype.core.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telecom.TelecomManager
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.repository.AccountRepository
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.domain.repository.TodoRepository
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.domain.usecase.OccurrenceCalculator
import com.pixel.callreminderprototype.domain.usecase.SpokenMessageBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

private fun dispatchCall(
    context: Context,
    permissionChecker: PermissionChecker,
    notificationHelper: NotificationHelper,
    id: String,
    title: String,
    spokenMessage: String,
    firstName: String,
    occurrenceTimeMillis: Long
) {
    val extras = Bundle().apply {
        putString(IncomingCallActivity.EXTRA_ID, id)
        putString(IncomingCallActivity.EXTRA_TITLE, title)
        putString(IncomingCallActivity.EXTRA_SPOKEN_MESSAGE, spokenMessage)
        putString(IncomingCallActivity.EXTRA_FIRST_NAME, firstName)
        putLong(IncomingCallActivity.EXTRA_OCCURRENCE_TIME, occurrenceTimeMillis)
    }

    var placedViaTelecom = false
    if (permissionChecker.isCallingAccountEnabled()) {
        try {
            val telecom = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            telecom?.addNewIncomingCall(permissionChecker.getPhoneAccountHandle(), extras)
            placedViaTelecom = true
        } catch (_: Exception) {
            placedViaTelecom = false
        }
    }

    if (!placedViaTelecom) {
        notificationHelper.showIncomingCallNotification(
            id = id,
            title = title,
            spokenMessage = spokenMessage,
            firstName = firstName,
            occurrenceTimeMillis = occurrenceTimeMillis
        )
        try {
            val activityIntent = Intent(context, IncomingCallActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtras(extras)
            }
            context.startActivity(activityIntent)
        } catch (_: Exception) {
            // Android 10+ background activity launch restrictions fall back to the high-priority call notification above.
        }
    }
}

@AndroidEntryPoint
class ReminderAlarmReceiver : BroadcastReceiver() {
    @Inject lateinit var reminderRepository: ReminderRepository
    @Inject lateinit var accountRepository: AccountRepository
    @Inject lateinit var alarmScheduler: AlarmScheduler
    @Inject lateinit var permissionChecker: PermissionChecker
    @Inject lateinit var notificationHelper: NotificationHelper

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(AlarmScheduler.EXTRA_ITEM_ID) ?: return
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val reminder = reminderRepository.getReminderById(id) ?: return@launch
                if (!reminder.enabled) return@launch
                val account = accountRepository.getAccount()
                val firstName = account?.firstName.orEmpty()
                val occurrenceTime = reminder.timeMillis
                val spoken = reminder.description.ifBlank { reminder.title }

                dispatchCall(
                    context = context,
                    permissionChecker = permissionChecker,
                    notificationHelper = notificationHelper,
                    id = reminder.id,
                    title = reminder.title,
                    spokenMessage = spoken,
                    firstName = firstName,
                    occurrenceTimeMillis = occurrenceTime
                )

                if (reminder.repeat == RepeatMode.NONE) {
                    reminderRepository.markOccurrenceCompleted(reminder.id, occurrenceTime)
                } else {
                    val nextMillis = OccurrenceCalculator.advanceOccurrence(
                        reminder.timeMillis,
                        reminder.repeat,
                        System.currentTimeMillis() + 1_000L
                    )
                    reminderRepository.advanceRecurringOccurrence(reminder.id, nextMillis)
                    alarmScheduler.scheduleReminder(reminder.copy(timeMillis = nextMillis))
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

@AndroidEntryPoint
class AutomationAlarmReceiver : BroadcastReceiver() {
    @Inject lateinit var automationRepository: AutomationRepository
    @Inject lateinit var accountRepository: AccountRepository
    @Inject lateinit var alarmScheduler: AlarmScheduler
    @Inject lateinit var permissionChecker: PermissionChecker
    @Inject lateinit var notificationHelper: NotificationHelper

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(AlarmScheduler.EXTRA_ITEM_ID) ?: return
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val item = automationRepository.getAutomationById(id) ?: return@launch
                if (!item.enabled) return@launch
                val firstName = accountRepository.getAccount()?.firstName.orEmpty()
                val spoken = SpokenMessageBuilder.buildAutomationSpokenMessage(item)

                dispatchCall(
                    context = context,
                    permissionChecker = permissionChecker,
                    notificationHelper = notificationHelper,
                    id = item.id,
                    title = item.title,
                    spokenMessage = spoken,
                    firstName = firstName,
                    occurrenceTimeMillis = System.currentTimeMillis()
                )

                alarmScheduler.scheduleAutomation(item)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

@AndroidEntryPoint
class WeatherAlarmReceiver : BroadcastReceiver() {
    @Inject lateinit var automationRepository: AutomationRepository
    @Inject lateinit var accountRepository: AccountRepository
    @Inject lateinit var weatherRepository: WeatherRepository
    @Inject lateinit var alarmScheduler: AlarmScheduler
    @Inject lateinit var permissionChecker: PermissionChecker
    @Inject lateinit var notificationHelper: NotificationHelper

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(AlarmScheduler.EXTRA_ITEM_ID) ?: return
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val item = automationRepository.getAutomationById(id) ?: return@launch
                if (!item.enabled) return@launch
                val account = accountRepository.getAccount()
                val firstName = account?.firstName.orEmpty()
                val settingsCity = weatherRepository.getWeatherSettings().city
                val city = item.city.ifBlank { settingsCity }.ifBlank { account?.city.orEmpty() }

                val report = if (city.isNotBlank()) {
                    weatherRepository.buildWeatherReport(city, firstName).getOrElse {
                        "Weather report for $city is currently unavailable. Please check your connection."
                    }
                } else {
                    "Weather city is not set yet. Open ReminDO Weather Report to set your district."
                }

                dispatchCall(
                    context = context,
                    permissionChecker = permissionChecker,
                    notificationHelper = notificationHelper,
                    id = item.id,
                    title = if (city.isNotBlank()) "Weather • $city" else "Daily Weather Report",
                    spokenMessage = report,
                    firstName = firstName,
                    occurrenceTimeMillis = System.currentTimeMillis()
                )

                alarmScheduler.scheduleAutomation(item)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

@AndroidEntryPoint
class TodoAlarmReceiver : BroadcastReceiver() {
    @Inject lateinit var todoRepository: TodoRepository
    @Inject lateinit var notificationHelper: NotificationHelper

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(AlarmScheduler.EXTRA_ITEM_ID) ?: return
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val item = todoRepository.getAllTodos().firstOrNull { it.id == id } ?: return@launch
                if (!item.completed && !item.missed) {
                    notificationHelper.showTodoNotification(item.id, item.title)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

@AndroidEntryPoint
class BootCompletedReceiver : BroadcastReceiver() {
    @Inject lateinit var reminderRepository: ReminderRepository
    @Inject lateinit var automationRepository: AutomationRepository
    @Inject lateinit var todoRepository: TodoRepository
    @Inject lateinit var alarmScheduler: AlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                reminderRepository.getAllReminders()
                    .filter { it.enabled }
                    .forEach { alarmScheduler.scheduleReminder(it) }

                automationRepository.getAllAutomations()
                    .filter { it.enabled }
                    .forEach { alarmScheduler.scheduleAutomation(it) }

                todoRepository.getAllTodos()
                    .filter { it.hasTime && !it.completed && !it.missed }
                    .forEach { alarmScheduler.scheduleTodo(it) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

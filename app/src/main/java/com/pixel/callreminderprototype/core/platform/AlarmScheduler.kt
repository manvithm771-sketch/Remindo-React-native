package com.pixel.callreminderprototype.core.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.usecase.OccurrenceCalculator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val alarmManager: AlarmManager?
        get() = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun scheduleReminder(item: ReminderItem) {
        cancelReminder(item.id)
        if (!item.enabled) return
        if (item.repeat == RepeatMode.NONE && item.completedOccurrenceAt != null) return

        val now = System.currentTimeMillis()
        val triggerAt = if (item.repeat == RepeatMode.NONE) {
            if (item.timeMillis < now - 60_000L) return
            maxOf(item.timeMillis, now + 500L)
        } else {
            OccurrenceCalculator.advanceOccurrence(item.timeMillis, item.repeat, now)
        }

        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ITEM_ID, item.id)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCodeFor("rem", item.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrFallback(triggerAt, pi)
    }

    fun cancelReminder(id: String) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCodeFor("rem", id),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager?.cancel(pi)
            pi.cancel()
        }
    }

    fun scheduleAutomation(item: AutomationItem) {
        cancelAutomation(item.id)
        if (!item.enabled) return
        val triggerAt = OccurrenceCalculator.nextDailyTriggerMillis(item.hour, item.minute, item.days)
        val receiverClass = if (item.type == AutomationType.WEATHER) {
            WeatherAlarmReceiver::class.java
        } else {
            AutomationAlarmReceiver::class.java
        }
        val intent = Intent(context, receiverClass).apply {
            putExtra(EXTRA_ITEM_ID, item.id)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCodeFor("auto", item.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrFallback(triggerAt, pi)
    }

    fun cancelAutomation(id: String) {
        for (cls in listOf(AutomationAlarmReceiver::class.java, WeatherAlarmReceiver::class.java)) {
            val intent = Intent(context, cls)
            val pi = PendingIntent.getBroadcast(
                context,
                requestCodeFor("auto", id),
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                alarmManager?.cancel(pi)
                pi.cancel()
            }
        }
    }

    fun scheduleTodo(item: TodoItem) {
        cancelTodo(item.id)
        val dueAt = item.dueAt ?: return
        if (!item.hasTime || item.completed || item.missed) return
        if (dueAt <= System.currentTimeMillis()) return

        val intent = Intent(context, TodoAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ITEM_ID, item.id)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCodeFor("todo", item.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrFallback(dueAt, pi)
    }

    fun cancelTodo(id: String) {
        val intent = Intent(context, TodoAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCodeFor("todo", id),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager?.cancel(pi)
            pi.cancel()
        }
    }

    private fun scheduleExactOrFallback(triggerAtMillis: Long, pendingIntent: PendingIntent) {
        val manager = alarmManager ?: return
        try {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()
            if (canExact) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (_: SecurityException) {
            try {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } catch (_: Exception) {
                // Scheduling denied at OS level
            }
        }
    }

    private fun requestCodeFor(prefix: String, id: String): Int = ("$prefix:$id").hashCode()

    companion object {
        const val EXTRA_ITEM_ID = "extra_item_id"
    }
}

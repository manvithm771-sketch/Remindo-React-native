package com.pixel.callreminderprototype.core.platform

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.pixel.callreminderprototype.R
import com.pixel.callreminderprototype.app.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun ensureChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val callChannel = NotificationChannel(
            CHANNEL_CALL_REMINDERS,
            "Reminder Calls",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Incoming full-screen reminder calls and spoken alerts"
            enableVibration(true)
            setBypassDnd(true)
        }

        val todoChannel = NotificationChannel(
            CHANNEL_TODO_ALERTS,
            "To-Do Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Scheduled notifications for To-Do items"
            enableVibration(true)
        }

        val dropbuyChannel = NotificationChannel(
            CHANNEL_DROPBUY_ALERTS,
            "Dropbuy Price Drops",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts when tracked products reach your target price"
            enableVibration(true)
        }

        manager.createNotificationChannels(listOf(callChannel, todoChannel, dropbuyChannel))
    }

    fun showIncomingCallNotification(
        id: String,
        title: String,
        spokenMessage: String,
        firstName: String,
        occurrenceTimeMillis: Long
    ) {
        ensureChannels()
        if (!canPostNotifications()) return

        val fullScreenIntent = Intent(context, IncomingCallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(IncomingCallActivity.EXTRA_ID, id)
            putExtra(IncomingCallActivity.EXTRA_TITLE, title)
            putExtra(IncomingCallActivity.EXTRA_SPOKEN_MESSAGE, spokenMessage)
            putExtra(IncomingCallActivity.EXTRA_FIRST_NAME, firstName)
            putExtra(IncomingCallActivity.EXTRA_OCCURRENCE_TIME, occurrenceTimeMillis)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            id.hashCode(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_CALL_REMINDERS)
            .setSmallIcon(R.drawable.remindo_app_icon)
            .setContentTitle("Incoming Reminder Call")
            .setContentText(title)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setAutoCancel(true)
            .setOngoing(true)
            .setFullScreenIntent(pendingIntent, true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(id.hashCode(), notification)
    }

    fun showTodoNotification(id: String, title: String) {
        ensureChannels()
        if (!canPostNotifications()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_TODO_ALERTS)
            .setSmallIcon(R.drawable.remindo_app_icon)
            .setContentTitle("To-Do Reminder")
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(("todo_$id").hashCode(), notification)
    }

    fun showDropbuyTargetNotification(productId: String, title: String, currentPrice: String, currencySymbol: String) {
        ensureChannels()
        if (!canPostNotifications()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            productId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_DROPBUY_ALERTS)
            .setSmallIcon(R.drawable.remindo_app_icon)
            .setContentTitle("Dropbuy Target Reached!")
            .setContentText("$title dropped to $currencySymbol$currentPrice")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(("dropbuy_$productId").hashCode(), notification)
    }

    fun cancelCallNotification(id: String) {
        NotificationManagerCompat.from(context).cancel(id.hashCode())
    }

    private fun canPostNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    companion object {
        const val CHANNEL_CALL_REMINDERS = "remindo_call_reminders"
        const val CHANNEL_TODO_ALERTS = "remindo_todo_alerts"
        const val CHANNEL_DROPBUY_ALERTS = "remindo_dropbuy_alerts"
    }
}

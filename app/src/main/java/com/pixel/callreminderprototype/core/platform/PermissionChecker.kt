package com.pixel.callreminderprototype.core.platform

import android.Manifest
import android.app.AlarmManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import androidx.core.content.ContextCompat
import com.pixel.callreminderprototype.domain.model.RequiredPermissionStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionChecker @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun getPhoneAccountHandle(): PhoneAccountHandle {
        val component = ComponentName(context, ReminderConnectionService::class.java)
        return PhoneAccountHandle(component, ACCOUNT_ID)
    }

    fun ensureCallingAccountRegistered() {
        try {
            val telecom = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager ?: return
            val handle = getPhoneAccountHandle()
            val account = PhoneAccount.builder(handle, "ReminDO")
                .setCapabilities(PhoneAccount.CAPABILITY_CALL_PROVIDER)
                .setAddress(Uri.fromParts("tel", "ReminDO", null))
                .setShortDescription("ReminDO Scheduled Reminder Calls")
                .build()
            telecom.registerPhoneAccount(account)
        } catch (_: Exception) {
            // Some restricted device profiles limit Telecom registration.
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun hasExactAlarmPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            alarmManager?.canScheduleExactAlarms() == true
        } else {
            true
        }
    }

    fun hasPhoneStatePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isCallingAccountEnabled(): Boolean {
        if (!hasPhoneStatePermission()) return false
        return try {
            val telecom = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager ?: return false
            // Android exposes enabled call-provider accounts through this list.
            // Do not re-register the account while checking: registration is
            // performed at app startup and before opening Calling Accounts.
            telecom.callCapablePhoneAccounts.contains(getPhoneAccountHandle())
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    fun getStatus(): RequiredPermissionStatus {
        return RequiredPermissionStatus(
            notifications = hasNotificationPermission(),
            exactAlarms = hasExactAlarmPermission(),
            phoneState = hasPhoneStatePermission(),
            callingAccount = isCallingAccountEnabled()
        )
    }

    fun buildExactAlarmSettingsIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    fun buildCallingAccountsSettingsIntent(): Intent {
        ensureCallingAccountRegistered()
        return Intent(TelecomManager.ACTION_CHANGE_PHONE_ACCOUNTS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    companion object {
        private const val ACCOUNT_ID = "remindo_call_account"
    }
}

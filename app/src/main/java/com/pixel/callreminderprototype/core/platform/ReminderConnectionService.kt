package com.pixel.callreminderprototype.core.platform

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telecom.Connection
import android.telecom.ConnectionRequest
import android.telecom.ConnectionService
import android.telecom.DisconnectCause
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ReminderConnectionService : ConnectionService() {

    @Inject
    lateinit var ttsSpeaker: TtsSpeaker

    @Inject
    lateinit var notificationHelper: NotificationHelper

    override fun onCreateIncomingConnection(
        connectionManagerPhoneAccount: PhoneAccountHandle?,
        request: ConnectionRequest?
    ): Connection {
        val extras = request?.extras ?: Bundle()
        val id = extras.getString(IncomingCallActivity.EXTRA_ID).orEmpty()
        val title = extras.getString(IncomingCallActivity.EXTRA_TITLE).orEmpty().ifBlank { "ReminDO" }
        val spokenMessage = extras.getString(IncomingCallActivity.EXTRA_SPOKEN_MESSAGE).orEmpty().ifBlank { title }
        val firstName = extras.getString(IncomingCallActivity.EXTRA_FIRST_NAME).orEmpty()
        val occurrenceTime = extras.getLong(IncomingCallActivity.EXTRA_OCCURRENCE_TIME, System.currentTimeMillis())

        val connection = object : Connection() {
            override fun onShowIncomingCallUi() {
                launchCallUi(id, title, spokenMessage, firstName, occurrenceTime, autoAnswer = false)
            }

            override fun onAnswer() {
                setActive()
                launchCallUi(id, title, spokenMessage, firstName, occurrenceTime, autoAnswer = true)
            }

            override fun onReject() {
                ttsSpeaker.stop()
                if (id.isNotBlank()) notificationHelper.cancelCallNotification(id)
                setDisconnected(DisconnectCause(DisconnectCause.REJECTED))
                destroy()
            }

            override fun onDisconnect() {
                ttsSpeaker.stop()
                if (id.isNotBlank()) notificationHelper.cancelCallNotification(id)
                setDisconnected(DisconnectCause(DisconnectCause.LOCAL))
                destroy()
            }

            override fun onAbort() {
                ttsSpeaker.stop()
                setDisconnected(DisconnectCause(DisconnectCause.CANCELED))
                destroy()
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            connection.connectionProperties = Connection.PROPERTY_SELF_MANAGED
        }
        connection.setAddress(Uri.fromParts("tel", "ReminDO", null), TelecomManager.PRESENTATION_ALLOWED)
        connection.setCallerDisplayName(title, TelecomManager.PRESENTATION_ALLOWED)
        connection.setInitializing()
        connection.setRinging()

        activeConnection = connection
        return connection
    }

    override fun onCreateIncomingConnectionFailed(
        connectionManagerPhoneAccount: PhoneAccountHandle?,
        request: ConnectionRequest?
    ) {
        val extras = request?.extras ?: Bundle()
        val id = extras.getString(IncomingCallActivity.EXTRA_ID).orEmpty()
        val title = extras.getString(IncomingCallActivity.EXTRA_TITLE).orEmpty().ifBlank { "ReminDO" }
        val spokenMessage = extras.getString(IncomingCallActivity.EXTRA_SPOKEN_MESSAGE).orEmpty().ifBlank { title }
        val firstName = extras.getString(IncomingCallActivity.EXTRA_FIRST_NAME).orEmpty()
        val occurrenceTime = extras.getLong(IncomingCallActivity.EXTRA_OCCURRENCE_TIME, System.currentTimeMillis())
        notificationHelper.showIncomingCallNotification(id, title, spokenMessage, firstName, occurrenceTime)
    }

    private fun launchCallUi(
        id: String,
        title: String,
        spokenMessage: String,
        firstName: String,
        occurrenceTime: Long,
        autoAnswer: Boolean
    ) {
        val intent = Intent(this, IncomingCallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(IncomingCallActivity.EXTRA_ID, id)
            putExtra(IncomingCallActivity.EXTRA_TITLE, title)
            putExtra(IncomingCallActivity.EXTRA_SPOKEN_MESSAGE, spokenMessage)
            putExtra(IncomingCallActivity.EXTRA_FIRST_NAME, firstName)
            putExtra(IncomingCallActivity.EXTRA_OCCURRENCE_TIME, occurrenceTime)
            putExtra(IncomingCallActivity.EXTRA_AUTO_ANSWER, autoAnswer)
        }
        startActivity(intent)
    }

    companion object {
        @Volatile
        private var activeConnection: Connection? = null

        fun endActiveConnection() {
            try {
                activeConnection?.setDisconnected(DisconnectCause(DisconnectCause.LOCAL))
                activeConnection?.destroy()
            } catch (_: Exception) {
                // Ignore cleanup failure
            } finally {
                activeConnection = null
            }
        }
    }
}

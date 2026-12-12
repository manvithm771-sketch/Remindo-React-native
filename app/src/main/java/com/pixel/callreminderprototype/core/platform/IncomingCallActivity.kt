package com.pixel.callreminderprototype.core.platform

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.RemindoTheme
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.domain.usecase.SpokenMessageBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import javax.inject.Inject

@AndroidEntryPoint
class IncomingCallActivity : ComponentActivity() {

    @Inject
    lateinit var ttsSpeaker: TtsSpeaker

    @Inject
    lateinit var soundEffectsManager: SoundEffectsManager

    @Inject
    lateinit var notificationHelper: NotificationHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            km?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        val callId = intent.getStringExtra(EXTRA_ID).orEmpty()
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Scheduled Reminder" }
        val spokenMessage = intent.getStringExtra(EXTRA_SPOKEN_MESSAGE).orEmpty().ifBlank { title }
        val firstName = intent.getStringExtra(EXTRA_FIRST_NAME).orEmpty()
        val occurrenceTime = intent.getLongExtra(EXTRA_OCCURRENCE_TIME, System.currentTimeMillis())
        val autoAnswer = intent.getBooleanExtra(EXTRA_AUTO_ANSWER, false)

        if (callId.isNotBlank()) {
            notificationHelper.cancelCallNotification(callId)
        }
        ttsSpeaker.warmUp()

        setContent {
            RemindoTheme(darkTheme = true) {
                IncomingCallScreen(
                    title = title,
                    spokenMessage = spokenMessage,
                    firstName = firstName,
                    occurrenceTime = occurrenceTime,
                    initialAnswered = autoAnswer,
                    onStartRingtone = { soundEffectsManager.startIncomingCallRingtone() },
                    onStopRingtone = { soundEffectsManager.stopIncomingCallRingtone() },
                    onSpeak = { onDone ->
                        val fullText = SpokenMessageBuilder.buildAnnouncementText(
                            title = title,
                            customSpokenMessage = spokenMessage,
                            firstName = firstName
                        )
                        ttsSpeaker.speak(
                            text = fullText,
                            callbacks = object : TtsSpeaker.SpeechCallbacks {
                                override fun onStart() = Unit
                                override fun onDone() = onDone()
                                override fun onError() = onDone()
                            }
                        )
                    },
                    onDismissCall = {
                        soundEffectsManager.stopIncomingCallRingtone()
                        ttsSpeaker.stop()
                        ReminderConnectionService.endActiveConnection()
                        finish()
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        soundEffectsManager.stopIncomingCallRingtone()
        ttsSpeaker.stop()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_ID = "extra_call_id"
        const val EXTRA_TITLE = "extra_call_title"
        const val EXTRA_SPOKEN_MESSAGE = "extra_call_spoken_message"
        const val EXTRA_FIRST_NAME = "extra_call_first_name"
        const val EXTRA_OCCURRENCE_TIME = "extra_call_occurrence_time"
        const val EXTRA_AUTO_ANSWER = "extra_call_auto_answer"
    }
}

@Composable
private fun IncomingCallScreen(
    title: String,
    spokenMessage: String,
    firstName: String,
    occurrenceTime: Long,
    initialAnswered: Boolean,
    onStartRingtone: () -> Unit,
    onStopRingtone: () -> Unit,
    onSpeak: (onComplete: () -> Unit) -> Unit,
    onDismissCall: () -> Unit
) {
    var answered by remember { mutableStateOf(initialAnswered) }
    var speakingDone by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        if (!initialAnswered) {
            onStartRingtone()
        }
        onDispose {
            onStopRingtone()
        }
    }

    LaunchedEffect(answered) {
        if (answered) {
            onStopRingtone()
            onSpeak { speakingDone = true }
            while (true) {
                delay(1_000L)
                elapsedSeconds++
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0B141A),
                        Color(0xFF102A24),
                        Color(0xFF0A0C0E)
                    )
                )
            )
            .padding(horizontal = 24.dp, vertical = 48.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = RemindoColors.CalendarTeal.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (answered) {
                            val mm = elapsedSeconds / 60
                            val ss = elapsedSeconds % 60
                            "REMINDO CALL • %02d:%02d".format(mm, ss)
                        } else {
                            "INCOMING REMINDER CALL"
                        },
                        color = RemindoColors.CalendarTeal,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(RemindoColors.ActionOrange.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (answered) Icons.Rounded.VolumeUp else Icons.Rounded.Call,
                        contentDescription = null,
                        tint = RemindoColors.PaperTan,
                        modifier = Modifier.size(46.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                val greetingLabel = if (firstName.isNotBlank()) "Reminder for $firstName" else "ReminDO Assistant"
                Text(
                    text = "$greetingLabel • ${DateTimeUtils.formatTime12(occurrenceTime)}",
                    color = Color(0xFFB7C4C0),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = spokenMessage,
                        color = RemindoColors.PaperTan,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }

            if (!answered) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Button(
                            onClick = onDismissCall,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.DeleteRed),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CallEnd,
                                contentDescription = "Decline call",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Decline", color = Color(0xFFD0D5D4), style = MaterialTheme.typography.bodyMedium)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Button(
                            onClick = { answered = true },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.StatusCompleted),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "Answer call",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Answer", color = Color(0xFFD0D5D4), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    Text(
                        text = if (speakingDone) "Message delivered" else "Speaking reminder...",
                        color = RemindoColors.CalendarTeal,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onDismissCall,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.DeleteRed),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = "End call",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("End Call", color = Color(0xFFD0D5D4), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

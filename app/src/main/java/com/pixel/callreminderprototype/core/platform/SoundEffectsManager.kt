package com.pixel.callreminderprototype.core.platform

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SoundEffectsManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var ringtonePlayer: MediaPlayer? = null

    fun vibrateTap() {
        vibrate(18L, 80)
    }

    fun vibrateAddSuccess() {
        vibrate(45L, 180)
    }

    fun playWheelTick() {
        try {
            val tone = ToneGenerator(AudioManager.STREAM_SYSTEM, 28)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP, 18)
            tone.release()
        } catch (_: Exception) {
            // Audio hardware may be unavailable in headless tests.
        }
    }

    fun playNavTabTone() {
        try {
            val tone = ToneGenerator(AudioManager.STREAM_SYSTEM, 25)
            tone.startTone(ToneGenerator.TONE_PROP_ACK, 24)
            tone.release()
        } catch (_: Exception) {
            // Ignore in headless environments.
        }
    }

    fun startIncomingCallRingtone() {
        stopIncomingCallRingtone()
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: return
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, uri)
                isLooping = true
                prepare()
                start()
            }
            ringtonePlayer = player
        } catch (_: Exception) {
            stopIncomingCallRingtone()
        }
    }

    fun stopIncomingCallRingtone() {
        try {
            ringtonePlayer?.let { player ->
                if (player.isPlaying) player.stop()
                player.release()
            }
        } catch (_: Exception) {
            // Ignore cleanup issues
        } finally {
            ringtonePlayer = null
        }
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
        } catch (_: Exception) {
            // Ignore if vibration permission/hardware unavailable
        }
    }
}

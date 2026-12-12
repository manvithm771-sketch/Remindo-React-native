package com.pixel.callreminderprototype.core.platform

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TtsSpeaker @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var pendingText: String? = null
    private var pendingCallbacks: SpeechCallbacks? = null

    interface SpeechCallbacks {
        fun onStart()
        fun onDone()
        fun onError()
    }

    fun warmUp() {
        if (tts != null) return
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val indianEnglish = Locale("en", "IN")
                val res = engine.setLanguage(indianEnglish)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.US)
                }
                engine.setSpeechRate(0.95f)
                engine.setPitch(1.0f)
                isReady = true
                val queuedText = pendingText
                val queuedCallbacks = pendingCallbacks
                if (queuedText != null) {
                    pendingText = null
                    pendingCallbacks = null
                    speakInternal(queuedText, queuedCallbacks)
                }
            } else {
                isReady = false
                pendingCallbacks?.onError()
                pendingText = null
                pendingCallbacks = null
            }
        }
    }

    fun speak(text: String, callbacks: SpeechCallbacks? = null) {
        if (tts == null || !isReady) {
            pendingText = text
            pendingCallbacks = callbacks
            warmUp()
            return
        }
        speakInternal(text, callbacks)
    }

    private fun speakInternal(text: String, callbacks: SpeechCallbacks?) {
        val engine = tts ?: run {
            callbacks?.onError()
            return
        }
        val utteranceId = "remindo_${System.currentTimeMillis()}"
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {
                if (id == utteranceId) callbacks?.onStart()
            }

            override fun onDone(id: String?) {
                if (id == utteranceId) callbacks?.onDone()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {
                if (id == utteranceId) callbacks?.onError()
            }

            override fun onError(id: String?, errorCode: Int) {
                if (id == utteranceId) callbacks?.onError()
            }
        })
        val params = Bundle()
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    fun stop() {
        pendingText = null
        pendingCallbacks = null
        try {
            tts?.stop()
        } catch (_: Exception) {
            // Ignore
        }
    }
}

package com.example.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

class PanchangAudioSpeaker(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    var isSpeakingAudio by mutableStateOf(false)
        private set

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = (status == TextToSpeech.SUCCESS)
        }.apply {
            setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    isSpeakingAudio = true
                }

                override fun onDone(utteranceId: String?) {
                    isSpeakingAudio = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    isSpeakingAudio = false
                }
            })
        }
    }

    fun toggleSpeak(text: String, languageCode: String) {
        val engine = tts ?: return
        if (isSpeakingAudio) {
            engine.stop()
            isSpeakingAudio = false
            return
        }
        if (!isReady || text.isBlank()) return

        val targetLocale = Locale.forLanguageTag("$languageCode-IN")
        val langResult = engine.setLanguage(targetLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.language = Locale.forLanguageTag("en-IN")
        }
        isSpeakingAudio = true
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "panchang_briefing_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
        isSpeakingAudio = false
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isSpeakingAudio = false
    }
}

@Composable
fun rememberPanchangAudioSpeaker(): PanchangAudioSpeaker {
    val context = LocalContext.current
    val speaker = remember(context) { PanchangAudioSpeaker(context) }
    DisposableEffect(speaker) {
        onDispose {
            speaker.shutdown()
        }
    }
    return speaker
}

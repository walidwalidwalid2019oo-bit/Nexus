package com.nexus.app

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Replaceable speech-output contract for PICKEL.
 *
 * The UI depends on this interface rather than directly on Android TTS,
 * so a future remote voice provider can be added without redesigning the orb.
 */
interface PickelVoiceOutput {
    fun speak(text: String)
    fun stop()
    fun shutdown()
}

/** Local, offline-capable fallback using the device's installed TTS engine. */
class AndroidPickelVoiceOutput(
    context: Context,
    private val onReady: (Boolean) -> Unit
) : PickelVoiceOutput {
    private val lock = Any()
    private var ready = false
    private var released = false
    private var engine: TextToSpeech? = null

    init {
        engine = TextToSpeech(context.applicationContext) { status ->
            synchronized(lock) {
                if (!released) {
                    val initialized = status == TextToSpeech.SUCCESS
                    val languageStatus = if (initialized) {
                        engine?.setLanguage(Locale.US) ?: TextToSpeech.ERROR
                    } else {
                        TextToSpeech.ERROR
                    }
                    ready = initialized && SpeechLanguageSupport.isAvailable(languageStatus)
                    if (ready) {
                        engine?.setPitch(0.80f)
                        engine?.setSpeechRate(0.90f)
                    }
                    if (!released) onReady(ready)
                }
            }
        }
    }

    override fun speak(text: String) {
        if (text.isBlank()) return
        val current = synchronized(lock) {
            if (ready && !released) engine else null
        } ?: return
        current.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), "pickel_reply")
    }

    override fun stop() {
        val current = synchronized(lock) {
            if (released) null else engine
        }
        current?.stop()
    }

    override fun shutdown() {
        val current = synchronized(lock) {
            released = true
            ready = false
            engine.also { engine = null }
        }
        current?.stop()
        current?.shutdown()
    }
}

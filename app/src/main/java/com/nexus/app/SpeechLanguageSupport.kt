package com.nexus.app

/**
 * Android TextToSpeech.setLanguage returns a non-negative availability level
 * when the requested language is usable, and a negative error when it is not.
 * Kept pure so the readiness decision can be covered by JVM unit tests.
 */
internal object SpeechLanguageSupport {
    fun isAvailable(languageStatus: Int): Boolean = languageStatus >= 0
}

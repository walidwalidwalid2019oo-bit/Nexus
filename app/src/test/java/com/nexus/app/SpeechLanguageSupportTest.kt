package com.nexus.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechLanguageSupportTest {
    @Test
    fun acceptsEveryAvailableLanguageLevel() {
        assertTrue(SpeechLanguageSupport.isAvailable(0))
        assertTrue(SpeechLanguageSupport.isAvailable(1))
        assertTrue(SpeechLanguageSupport.isAvailable(2))
    }

    @Test
    fun rejectsMissingDataAndUnsupportedLanguage() {
        assertFalse(SpeechLanguageSupport.isAvailable(-1))
        assertFalse(SpeechLanguageSupport.isAvailable(-2))
    }
}

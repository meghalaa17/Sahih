package com.sahih.ai

import com.google.mlkit.nl.languageid.LanguageIdentification
import com.sahih.engine.LanguageDetector
import com.sahih.engine.LocalRiskEngine
import com.sahih.engine.TextLanguage
import kotlinx.coroutines.tasks.await

/**
 * FR04.4: on-device language identification with ML Kit.
 * ML Kit often reports Malay text as Indonesian ("id"), so both count as Malay.
 * Falls back to the keyword guess when ML Kit is undecided.
 */
class MlKitLanguageDetector : LanguageDetector {
    private val client = LanguageIdentification.getClient()

    override suspend fun detect(text: String): TextLanguage {
        if (text.isBlank()) return TextLanguage.UNKNOWN
        val langs = runCatching { client.identifyPossibleLanguages(text).await() }.getOrNull()
            ?: return LocalRiskEngine.guessLanguage(text)
        val malay = langs.filter { it.languageTag in setOf("ms", "id") }.sumOf { it.confidence.toDouble() }
        val english = langs.filter { it.languageTag == "en" }.sumOf { it.confidence.toDouble() }
        return when {
            malay >= 0.2 && english >= 0.2 -> TextLanguage.MIXED
            malay > english && malay > 0.0 -> TextLanguage.MALAY
            english > 0.0 -> TextLanguage.ENGLISH
            else -> LocalRiskEngine.guessLanguage(text)
        }
    }
}

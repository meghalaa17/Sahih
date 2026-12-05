package com.sahih.ai

import com.sahih.engine.Lang
import com.sahih.engine.RiskResult
import com.sahih.engine.TextMasker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * FR04.11-12 / NFR12: one interface for the "Explain more" provider, so Claude can be
 * swapped for Gemini (or anything else) without touching the screens.
 * The explainer receives the result; it never changes the risk level.
 */
interface LlmExplainer {
    /** True when this is the offline placeholder, not a real AI service. */
    val isDemo: Boolean
    suspend fun explain(maskedText: String, result: RiskResult, lang: Lang): String
}

object Explainers {
    /** SR09: everything sent out is masked first. */
    fun maskFor(result: RiskResult, contactNames: List<String>): String =
        TextMasker.mask(result.checkedText, contactNames)

    fun create(apiKey: String, model: String): LlmExplainer =
        if (apiKey.isBlank()) DemoExplainer() else ClaudeLlmExplainer(apiKey, model)
}

/** Claude via the official Anthropic Java SDK (see ClaudeClient.java). */
class ClaudeLlmExplainer(private val apiKey: String, private val model: String) : LlmExplainer {
    override val isDemo = false
    private val client by lazy { ClaudeClient(apiKey, model) }

    override suspend fun explain(maskedText: String, result: RiskResult, lang: Lang): String =
        withContext(Dispatchers.IO) {
            val reasons = result.reasons.take(5).joinToString("\n") { "- " + it.text.en }
            val language = if (lang == Lang.MS) "Bahasa Malaysia" else "English"
            val user = """
                Message (personal details replaced with placeholders):
                ""${'"'}
                $maskedText
                ""${'"'}

                Sahih's result: ${result.level.label.en}
                Reasons found by Sahih:
                $reasons
            """.trimIndent()
            client.explain(SYSTEM_PROMPT.replace("{LANGUAGE}", language), user)
        }

    companion object {
        val SYSTEM_PROMPT = """
            You explain scam-check results to older Malaysians in simple {LANGUAGE}.
            Sahih has already decided the risk level. Do not change it, argue with it, or say the message is safe.
            In at most 5 short sentences: say what kind of scam this may be (if any), why the signs matter, and 2 or 3 safe next steps
            (for example: do not transfer money, never share an OTP, hang up and call family, call the bank or NSRC 997).
            Use plain words, no lists, no markdown. Placeholders like [PHONE] or [NAME] hide personal details; do not guess them.
        """.trimIndent()
    }
}

/**
 * Offline placeholder used when no LLM key is configured. Builds a plain explanation
 * from the rule reasons so the "Explain more" flow can be demonstrated.
 */
class DemoExplainer : LlmExplainer {
    override val isDemo = true
    override suspend fun explain(maskedText: String, result: RiskResult, lang: Lang): String {
        val top = result.reasons.take(3).joinToString(" ") { it.text.get(lang) }
        val steps = if (lang == Lang.MS)
            "Langkah selamat: jangan pindahkan wang, jangan beri OTP, dan tanya keluarga atau hubungi bank anda dahulu. Jika sudah tertipu, telefon bank dan NSRC 997 segera."
        else
            "Safe next steps: do not transfer money, never share an OTP, and ask your family or call your bank first. If you have already lost money, call your bank and NSRC 997 straight away."
        val head = if (lang == Lang.MS) "Keputusan: ${result.level.label.ms}." else "Result: ${result.level.label.en}."
        return listOf(head, top, steps).filter { it.isNotBlank() }.joinToString(" ")
    }
}
